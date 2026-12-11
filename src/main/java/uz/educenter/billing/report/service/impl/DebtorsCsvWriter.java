package uz.educenter.billing.report.service.impl;

import org.springframework.stereotype.Component;
import uz.educenter.billing.report.dto.DebtorRow;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Debtors list as a CSV file that Excel opens directly: UTF-8 with a BOM (so Excel reads the letters right)
 * and {@code ;} between columns.
 */
@Component
public class DebtorsCsvWriter {

    static final char SEPARATOR = ';';
    private static final String BOM = "﻿";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final List<String> HEADERS = List.of("O'quvchi", "Guruh", "Davr", "Hisob", "To'langan", "Qarz",
            "To'lov muddati", "Kechikish (kun)");

    public byte[] write(List<DebtorRow> rows) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Writer writer = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            writer.write(BOM);
            writeLine(writer, HEADERS);
            for (DebtorRow row : rows) {
                writeLine(writer, List.of(
                        row.fullName() == null ? row.studentId().toString() : row.fullName(),
                        row.groupName() == null ? "" : row.groupName(),
                        row.period(),
                        row.amount().toPlainString(),
                        row.paid().toPlainString(),
                        row.debt().toPlainString(),
                        DATE.format(row.dueDate()),
                        String.valueOf(row.overdueDays())));
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return out.toByteArray();
    }

    private static void writeLine(Writer writer, List<String> values) throws IOException {
        writer.write(String.join(String.valueOf(SEPARATOR), values.stream().map(DebtorsCsvWriter::escape).toList()));
        writer.write("\r\n");
    }

    /** Quotes a value that contains the separator, a quote or a line break (RFC 4180). */
    static String escape(String value) {
        if (value.indexOf(SEPARATOR) < 0 && value.indexOf('"') < 0 && value.indexOf('\n') < 0
                && value.indexOf('\r') < 0) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}

package uz.educenter.billing.report;

import org.junit.jupiter.api.Test;
import uz.educenter.billing.report.dto.DebtorRow;
import uz.educenter.billing.report.service.impl.DebtorsCsvWriter;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DebtorsCsvWriterTest {

    private final DebtorsCsvWriter writer = new DebtorsCsvWriter();

    @Test
    void write_startsWithBomAndHeaderAndFormatsRow() {
        DebtorRow row = new DebtorRow(UUID.randomUUID(), "Ali Valiyev", UUID.randomUUID(), "Java G-1", "2026-12",
                new BigDecimal("600000.00"), new BigDecimal("100000.00"), new BigDecimal("500000.00"),
                LocalDate.of(2026, 12, 10), 1);

        String[] lines = new String(writer.write(List.of(row)), StandardCharsets.UTF_8).split("\r\n");

        assertThat(lines[0]).startsWith("﻿O'quvchi;Guruh;Davr");
        assertThat(lines[1]).isEqualTo("Ali Valiyev;Java G-1;2026-12;600000.00;100000.00;500000.00;10.12.2026;1");
    }

    @Test
    void write_quotesValuesWithSeparatorOrQuote() {
        DebtorRow row = new DebtorRow(UUID.randomUUID(), "O\"g'il; kichik", UUID.randomUUID(), null, "2026-12",
                BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ONE, LocalDate.of(2026, 12, 1), 0);

        String body = new String(writer.write(List.of(row)), StandardCharsets.UTF_8);

        assertThat(body).contains("\"O\"\"g'il; kichik\";;2026-12");
    }
}

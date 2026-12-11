package uz.educenter.billing.report.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.educenter.billing.config.BillingProperties;
import uz.educenter.billing.payment.dto.PaymentResponse;
import uz.educenter.common.config.TemplateRenderer;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Payment receipt as a printable HTML page (FreeMarker template {@code billing/receipt.ftlh}).
 * The browser prints it or saves it as PDF.
 */
@Component
@RequiredArgsConstructor
public class ReceiptHtmlRenderer {

    static final String TEMPLATE = "billing/receipt.ftlh";
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final TemplateRenderer templates;
    private final BillingProperties properties;

    public byte[] render(PaymentResponse payment) {
        Map<String, Object> model = new HashMap<>();
        model.put("id", payment.id().toString());
        model.put("student", payment.studentName() == null ? "-" : payment.studentName());
        model.put("paidAt", DATE_TIME.format(payment.paidAt().atZone(properties.zone())));
        model.put("method", payment.method().name());
        model.put("amount", money(payment.amount()));
        model.put("allocations", payment.allocations().stream()
                .map(a -> Map.of("period", a.period(), "amount", money(a.amount())))
                .toList());
        model.put("credit", payment.unallocated().signum() > 0 ? money(payment.unallocated()) : "");
        model.put("note", payment.note() == null ? "" : payment.note());
        return templates.render(TEMPLATE, model).getBytes(StandardCharsets.UTF_8);
    }

    static String money(BigDecimal value) {
        DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));
        return format.format(value).replace(',', ' ');
    }

}

package uz.educenter.notification.delivery;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.educenter.common.config.TemplateRenderer;
import uz.educenter.notification.config.NotificationProperties;

import java.util.Map;

/**
 * Renders the HTML body of a notification email from the FreeMarker template {@code mail/notification.ftlh}.
 */
@Component
@RequiredArgsConstructor
public class MailRenderer {

    static final String TEMPLATE = "mail/notification.ftlh";

    private final TemplateRenderer templates;
    private final NotificationProperties properties;

    public String render(String recipientName, String title, String body) {
        return templates.render(TEMPLATE, Map.of(
                "name", recipientName == null ? "" : recipientName,
                "title", title,
                "body", body,
                "appUrl", properties.email().appUrl()));
    }
}

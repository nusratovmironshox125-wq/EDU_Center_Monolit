package uz.educenter.common.config;

import freemarker.template.Configuration;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

/**
 * Renders a FreeMarker template ({@code src/main/resources/freemarker}, configured by Spring Boot through
 * {@code spring.freemarker.*}) with a model into a string.
 */
@Component
@RequiredArgsConstructor
public class TemplateRenderer {

    private final Configuration templates;

    public String render(String template, Map<String, ?> model) {
        try (StringWriter out = new StringWriter()) {
            templates.getTemplate(template).process(model, out);
            return out.toString();
        } catch (IOException | TemplateException ex) {
            throw new IllegalStateException("Cannot render template " + template, ex);
        }
    }
}

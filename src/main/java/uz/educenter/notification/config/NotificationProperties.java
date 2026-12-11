package uz.educenter.notification.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.ZoneId;

/**
 * @param zone     time zone used in message texts
 * @param executor thread pool of the senders (@Async)
 * @param email    sender address and the link printed in emails
 */
@Validated
@ConfigurationProperties(prefix = "educenter.notification")
public record NotificationProperties(
        @NotNull ZoneId zone,
        @Valid @NotNull Executor executor,
        @Valid @NotNull Email email
) {

    public record Executor(int coreSize, int maxSize, int queueCapacity) {
    }

    /**
     * @param from   sender address
     * @param appUrl address of the web app, shown as a link at the end of every email
     */
    public record Email(@NotBlank String from, @NotBlank String appUrl) {
    }
}

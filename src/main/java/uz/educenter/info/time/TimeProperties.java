package uz.educenter.info.time;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.ZoneId;

/**
 * Settings of the site clock ({@code educenter.info.time.*}).
 *
 * @param zone         time zone shown on the site (Asia/Tashkent)
 * @param sourceUrl    external time server; {@code {zone}} is replaced with the zone id
 * @param syncInterval how long one answer of the time server is trusted before asking again
 * @param timeout      connect and read timeout of the request to the time server
 */
@Validated
@ConfigurationProperties(prefix = "educenter.info.time")
public record TimeProperties(@NotNull ZoneId zone, @NotBlank String sourceUrl, @NotNull Duration syncInterval,
                            @NotNull Duration timeout) {
}

package uz.educenter.info.weather;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Settings of the weather widget ({@code educenter.info.weather.*}).
 *
 * @param city      city name shown on the site
 * @param latitude  latitude of the city
 * @param longitude longitude of the city
 * @param sourceUrl weather server; {@code {lat}} and {@code {lon}} are replaced
 * @param cacheTtl  how long one answer is kept in the cache
 * @param timeout   connect and read timeout of the request
 */
@Validated
@ConfigurationProperties(prefix = "educenter.info.weather")
public record WeatherProperties(@NotBlank String city, double latitude, double longitude, @NotBlank String sourceUrl,
                                @NotNull Duration cacheTtl, @NotNull Duration timeout) {
}

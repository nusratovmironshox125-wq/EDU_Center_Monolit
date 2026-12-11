package uz.educenter.info.weather.source;

import java.math.BigDecimal;
import java.time.Instant;

/** One measurement from a weather server, independent of that server's JSON format. */
public record WeatherReading(BigDecimal temperature, Integer humidity, BigDecimal windSpeed, int code,
                             Instant observedAt) {
}

package uz.educenter.info.weather.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Current weather for the site header.
 *
 * @param city         city name
 * @param available    false when the weather server could not be reached and nothing is known yet
 * @param temperature  air temperature, °C
 * @param humidity     relative humidity, %
 * @param windSpeed    wind speed, km/h
 * @param code         WMO weather code
 * @param description  the code in Uzbek, e.g. "Bulutli"
 * @param icon         an emoji for the code
 * @param observedAt   when the weather server measured it
 * @param source       the weather server's name
 */
public record WeatherResponse(String city, boolean available, BigDecimal temperature, Integer humidity,
                              BigDecimal windSpeed, Integer code, String description, String icon,
                              Instant observedAt, String source) {

    public static WeatherResponse unavailable(String city, String source) {
        return new WeatherResponse(city, false, null, null, null, null, "Ma'lumot yo'q", "❔", null, source);
    }
}

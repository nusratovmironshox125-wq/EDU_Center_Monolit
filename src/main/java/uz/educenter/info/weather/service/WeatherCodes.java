package uz.educenter.info.weather.service;

import java.util.Map;

/**
 * WMO weather codes (used by Open-Meteo) in Uzbek, with an emoji. Pure Java, no Spring.
 */
public final class WeatherCodes {

    public record Label(String description, String icon) {
    }

    private static final Label UNKNOWN = new Label("Noma'lum", "🌡️");

    private static final Map<Integer, Label> LABELS = Map.ofEntries(
            Map.entry(0, new Label("Ochiq osmon", "☀️")),
            Map.entry(1, new Label("Asosan ochiq", "🌤️")),
            Map.entry(2, new Label("Qisman bulutli", "⛅")),
            Map.entry(3, new Label("Bulutli", "☁️")),
            Map.entry(45, new Label("Tuman", "🌫️")),
            Map.entry(48, new Label("Qirovli tuman", "🌫️")),
            Map.entry(51, new Label("Yengil shivalama", "🌦️")),
            Map.entry(53, new Label("Shivalama", "🌦️")),
            Map.entry(55, new Label("Kuchli shivalama", "🌧️")),
            Map.entry(56, new Label("Muzlovchi shivalama", "🌧️")),
            Map.entry(57, new Label("Muzlovchi shivalama", "🌧️")),
            Map.entry(61, new Label("Yengil yomg'ir", "🌦️")),
            Map.entry(63, new Label("Yomg'ir", "🌧️")),
            Map.entry(65, new Label("Kuchli yomg'ir", "🌧️")),
            Map.entry(66, new Label("Muzlovchi yomg'ir", "🌧️")),
            Map.entry(67, new Label("Muzlovchi yomg'ir", "🌧️")),
            Map.entry(71, new Label("Yengil qor", "🌨️")),
            Map.entry(73, new Label("Qor", "🌨️")),
            Map.entry(75, new Label("Kuchli qor", "❄️")),
            Map.entry(77, new Label("Qor donalari", "🌨️")),
            Map.entry(80, new Label("Yengil jala", "🌦️")),
            Map.entry(81, new Label("Jala", "🌧️")),
            Map.entry(82, new Label("Kuchli jala", "⛈️")),
            Map.entry(85, new Label("Qor yog'ishi", "🌨️")),
            Map.entry(86, new Label("Kuchli qor yog'ishi", "❄️")),
            Map.entry(95, new Label("Momaqaldiroq", "⛈️")),
            Map.entry(96, new Label("Do'lli momaqaldiroq", "⛈️")),
            Map.entry(99, new Label("Kuchli do'lli momaqaldiroq", "⛈️")));

    private WeatherCodes() {
    }

    public static Label of(int code) {
        return LABELS.getOrDefault(code, UNKNOWN);
    }
}

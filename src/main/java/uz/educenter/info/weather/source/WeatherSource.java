package uz.educenter.info.weather.source;

/**
 * An external weather server (DIP: the service does not know which one).
 */
public interface WeatherSource {

    /** Current weather at the point. Throws {@link WeatherSourceException} when the server cannot answer. */
    WeatherReading current(double latitude, double longitude);

    /** Short name shown to the user, e.g. {@code open-meteo.com}. */
    String name();
}

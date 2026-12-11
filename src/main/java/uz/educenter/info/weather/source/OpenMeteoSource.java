package uz.educenter.info.weather.source;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import uz.educenter.info.weather.WeatherProperties;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Reads the current weather from <a href="https://open-meteo.com">Open-Meteo</a> (free, no API key) with
 * Spring's {@link RestClient}. Times are asked in GMT, so {@code current.time} is UTC.
 */
@Component
public class OpenMeteoSource implements WeatherSource {

    private final RestClient client;
    private final WeatherProperties properties;

    @Autowired
    public OpenMeteoSource(RestClient.Builder builder, WeatherProperties properties) {
        this(builder.requestFactory(timeouts(properties.timeout())).build(), properties);
    }

    private static SimpleClientHttpRequestFactory timeouts(Duration timeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return factory;
    }

    /** For tests: a client bound to a mock server. */
    OpenMeteoSource(RestClient client, WeatherProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    @Override
    public WeatherReading current(double latitude, double longitude) {
        URI uri = URI.create(properties.sourceUrl()
                .replace("{lat}", String.valueOf(latitude))
                .replace("{lon}", String.valueOf(longitude)));
        try {
            OpenMeteoResponse body = client.get().uri(uri).retrieve().body(OpenMeteoResponse.class);
            if (body == null || body.current() == null || body.current().weatherCode() == null) {
                throw new WeatherSourceException("Empty answer from " + name(), null);
            }
            Current now = body.current();
            return new WeatherReading(now.temperature(), now.humidity(), now.windSpeed(), now.weatherCode(),
                    now.time() == null ? null : now.time().toInstant(ZoneOffset.UTC));
        } catch (RestClientException ex) {
            throw new WeatherSourceException("Weather server " + name() + " did not answer", ex);
        }
    }

    @Override
    public String name() {
        return "open-meteo.com";
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenMeteoResponse(Current current) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Current(LocalDateTime time,
                   @JsonProperty("temperature_2m") BigDecimal temperature,
                   @JsonProperty("relative_humidity_2m") Integer humidity,
                   @JsonProperty("wind_speed_10m") BigDecimal windSpeed,
                   @JsonProperty("weather_code") Integer weatherCode) {
    }
}

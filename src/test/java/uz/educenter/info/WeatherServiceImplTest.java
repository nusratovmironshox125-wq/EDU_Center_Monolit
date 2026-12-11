package uz.educenter.info;

import org.junit.jupiter.api.Test;
import uz.educenter.info.weather.WeatherProperties;
import uz.educenter.info.weather.dto.WeatherResponse;
import uz.educenter.info.weather.service.impl.WeatherServiceImpl;
import uz.educenter.info.weather.source.WeatherReading;
import uz.educenter.info.weather.source.WeatherSource;
import uz.educenter.info.weather.source.WeatherSourceException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class WeatherServiceImplTest {

    private final WeatherProperties properties = new WeatherProperties("Toshkent", 41.3, 69.24, "http://x",
            Duration.ofMinutes(10), Duration.ofSeconds(1));

    @Test
    void current_translatesWeatherCode() {
        FakeSource source = new FakeSource();
        source.reading = new WeatherReading(new BigDecimal("3.4"), 80, new BigDecimal("5.0"), 3,
                Instant.parse("2026-12-11T12:00:00Z"));

        WeatherResponse weather = new WeatherServiceImpl(source, properties).current();

        assertThat(weather.available()).isTrue();
        assertThat(weather.city()).isEqualTo("Toshkent");
        assertThat(weather.temperature()).isEqualByComparingTo("3.4");
        assertThat(weather.description()).isEqualTo("Bulutli");
        assertThat(weather.icon()).isEqualTo("☁️");
    }

    @Test
    void current_serverDown_keepsLastKnownWeather() {
        FakeSource source = new FakeSource();
        source.reading = new WeatherReading(new BigDecimal("10"), 50, BigDecimal.ONE, 0, null);
        WeatherServiceImpl service = new WeatherServiceImpl(source, properties);
        service.current();

        source.reading = null;
        WeatherResponse weather = service.current();

        assertThat(weather.available()).isTrue();
        assertThat(weather.description()).isEqualTo("Ochiq osmon");
    }

    @Test
    void current_serverDownFromStart_isUnavailable() {
        WeatherResponse weather = new WeatherServiceImpl(new FakeSource(), properties).current();

        assertThat(weather.available()).isFalse();
        assertThat(weather.temperature()).isNull();
    }

    private static final class FakeSource implements WeatherSource {
        private WeatherReading reading;

        @Override
        public WeatherReading current(double latitude, double longitude) {
            if (reading == null) {
                throw new WeatherSourceException("down", null);
            }
            return reading;
        }

        @Override
        public String name() {
            return "fake";
        }
    }
}

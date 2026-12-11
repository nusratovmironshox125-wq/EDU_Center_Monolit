package uz.educenter.info.weather.source;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import uz.educenter.info.weather.WeatherProperties;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenMeteoSourceTest {

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final OpenMeteoSource source = new OpenMeteoSource(builder.build(), new WeatherProperties("Toshkent",
            41.3, 69.24, "https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}",
            Duration.ofMinutes(10), Duration.ofSeconds(1)));

    @Test
    void current_readsOpenMeteoJson() {
        server.expect(requestTo("https://api.open-meteo.com/v1/forecast?latitude=41.3&longitude=69.24"))
                .andRespond(withSuccess("""
                        {"latitude":41.3,"current":{"time":"2026-12-11T12:15","interval":900,
                         "temperature_2m":3.2,"relative_humidity_2m":81,"wind_speed_10m":7.6,"weather_code":61}}""",
                        MediaType.APPLICATION_JSON));

        WeatherReading reading = source.current(41.3, 69.24);

        assertThat(reading.temperature()).isEqualByComparingTo("3.2");
        assertThat(reading.humidity()).isEqualTo(81);
        assertThat(reading.windSpeed()).isEqualByComparingTo("7.6");
        assertThat(reading.code()).isEqualTo(61);
        assertThat(reading.observedAt()).isEqualTo(Instant.parse("2026-12-11T12:15:00Z"));
    }
}

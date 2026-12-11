package uz.educenter.info.time.source;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import uz.educenter.info.time.TimeProperties;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TimeApiIoSourceTest {

    private static final ZoneId TASHKENT = ZoneId.of("Asia/Tashkent");
    private static final String URL = "https://timeapi.io/api/time/current/zone?timeZone={zone}";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final TimeApiIoSource source = new TimeApiIoSource(builder.build(),
            new TimeProperties(TASHKENT, URL, Duration.ofMinutes(10), Duration.ofSeconds(1)));

    @Test
    void now_readsTashkentLocalTime() {
        server.expect(requestTo("https://timeapi.io/api/time/current/zone?timeZone=Asia/Tashkent"))
                .andRespond(withSuccess("""
                        {"year":2026,"dateTime":"2026-12-11T17:18:48.1234567","timeZone":"Asia/Tashkent"}""",
                        MediaType.APPLICATION_JSON));

        assertThat(source.now(TASHKENT)).isEqualTo(Instant.parse("2026-12-11T12:18:48.1234567Z"));
        assertThat(source.name()).isEqualTo("timeapi.io");
    }

    @Test
    void now_serverError_throwsTimeSourceException() {
        server.expect(requestTo("https://timeapi.io/api/time/current/zone?timeZone=Asia/Tashkent"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> source.now(TASHKENT)).isInstanceOf(TimeSourceException.class);
    }
}

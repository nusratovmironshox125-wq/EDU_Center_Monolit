package uz.educenter.info.time.source;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import uz.educenter.info.time.TimeProperties;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Reads the time from <a href="https://timeapi.io">timeapi.io</a> with Spring's {@link RestClient}:
 * {@code GET /api/time/current/zone?timeZone=Asia/Tashkent} answers the local date-time of the zone.
 */
@Component
public class TimeApiIoSource implements ExternalTimeSource {

    private final RestClient client;
    private final TimeProperties properties;

    @Autowired
    public TimeApiIoSource(RestClient.Builder builder, TimeProperties properties) {
        this(builder.requestFactory(timeouts(properties.timeout())).build(), properties);
    }

    private static SimpleClientHttpRequestFactory timeouts(Duration timeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return factory;
    }

    /** For tests: a client bound to a mock server. */
    TimeApiIoSource(RestClient client, TimeProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    @Override
    public Instant now(ZoneId zone) {
        URI uri = URI.create(properties.sourceUrl().replace("{zone}", zone.getId()));
        try {
            TimeApiResponse body = client.get().uri(uri).retrieve().body(TimeApiResponse.class);
            if (body == null || body.dateTime() == null) {
                throw new TimeSourceException("Empty answer from " + name(), null);
            }
            return body.dateTime().atZone(zone).toInstant();
        } catch (RestClientException ex) {
            throw new TimeSourceException("Time server " + name() + " did not answer", ex);
        }
    }

    @Override
    public String name() {
        return URI.create(properties.sourceUrl().replace("{zone}", "UTC")).getHost();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record TimeApiResponse(LocalDateTime dateTime, String timeZone) {
    }
}

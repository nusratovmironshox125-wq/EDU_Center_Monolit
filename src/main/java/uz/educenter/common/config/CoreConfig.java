package uz.educenter.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import uz.educenter.common.api.ResponseFactory;
import uz.educenter.common.messaging.EventEnvelopeReader;

import java.time.Clock;

/**
 * Beans every module needs: a {@link Clock} (tests replace it with a fixed one) and the response factory.
 */
@Configuration(proxyBeanMethods = false)
public class CoreConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public ResponseFactory responseFactory(Clock clock) {
        return new ResponseFactory(clock);
    }

    @Bean
    public EventEnvelopeReader eventEnvelopeReader(ObjectMapper objectMapper) {
        return new EventEnvelopeReader(objectMapper);
    }
}

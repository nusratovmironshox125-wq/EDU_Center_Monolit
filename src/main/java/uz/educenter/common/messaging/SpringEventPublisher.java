package uz.educenter.common.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Publishes domain events inside the application with Spring's {@link ApplicationEventPublisher}.
 * Subscribers run in the same process, after the transaction commits, so nothing has to be delivered
 * over the network.
 */
@Component
@RequiredArgsConstructor
public class SpringEventPublisher implements EventPublisher {

    static final String PRODUCER = "edu-center";

    private final ApplicationEventPublisher applicationEvents;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Override
    public void publish(OutboundEvent event) {
        EventEnvelope envelope = new EventEnvelope(UUID.randomUUID(), event.eventType(), event.version(),
                Instant.now(clock), PRODUCER, event.aggregateId(), objectMapper.valueToTree(event.payload()));
        applicationEvents.publishEvent(new PublishedEvent(event.topic(), envelope));
    }
}

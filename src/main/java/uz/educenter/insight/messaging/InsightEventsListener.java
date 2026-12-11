package uz.educenter.insight.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.educenter.common.messaging.EventEnvelope;
import uz.educenter.common.messaging.EventSubscriber;
import uz.educenter.common.messaging.Topics;

import java.util.Set;

/**
 * Receives the topics insight-service builds its aggregates from. Users, groups and enrollments come through
 * the common replica subscribers.
 */
@Component
@RequiredArgsConstructor
public class InsightEventsListener implements EventSubscriber {

    private final InsightEventHandler handler;

    @Override
    public Set<String> topics() {
        return Set.of(Topics.ATTENDANCE, Topics.LEARNING, Topics.BILLING, Topics.VIDEO);
    }

    @Override
    public void handle(EventEnvelope envelope) {
        handler.handle(envelope);
    }
}

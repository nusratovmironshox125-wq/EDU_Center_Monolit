package uz.educenter.common.messaging;

import java.util.Set;

/**
 * Handles the events of some topics in a receiving module. {@link EventDispatcher} calls it after the
 * publishing transaction has committed, in a new transaction of its own (Open/Closed: a new reaction is a new
 * subscriber, the publisher does not change).
 */
public interface EventSubscriber {

    Set<String> topics();

    void handle(EventEnvelope envelope);
}

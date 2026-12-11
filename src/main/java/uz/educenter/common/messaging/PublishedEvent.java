package uz.educenter.common.messaging;

/**
 * Spring application event that carries a domain event of one module to the other modules.
 *
 * @param topic    see {@link Topics}
 * @param envelope the event itself
 */
public record PublishedEvent(String topic, EventEnvelope envelope) {
}

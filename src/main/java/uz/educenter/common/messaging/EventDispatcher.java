package uz.educenter.common.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Hands every {@link PublishedEvent} to the subscribers of its topic once the publishing transaction has
 * committed. Each subscriber runs in its own new transaction, so a failing reaction (for example a notification)
 * never rolls back the business change or the other reactions; the failure is logged.
 */
@Slf4j
@Component
public class EventDispatcher {

    private final ObjectProvider<EventSubscriber> subscribers;
    private final TransactionTemplate newTransaction;

    public EventDispatcher(ObjectProvider<EventSubscriber> subscribers, PlatformTransactionManager transactions) {
        this.subscribers = subscribers;
        this.newTransaction = new TransactionTemplate(transactions);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void dispatch(PublishedEvent event) {
        EventEnvelope envelope = event.envelope();
        subscribers.orderedStream()
                .filter(subscriber -> subscriber.topics().contains(event.topic()))
                .forEach(subscriber -> {
                    try {
                        newTransaction.executeWithoutResult(status -> subscriber.handle(envelope));
                    } catch (RuntimeException ex) {
                        log.error("Subscriber {} failed on event {} ({})", subscriber.getClass().getSimpleName(),
                                envelope.eventId(), envelope.eventType(), ex);
                    }
                });
    }
}

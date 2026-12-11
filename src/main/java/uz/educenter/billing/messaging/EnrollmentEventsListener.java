package uz.educenter.billing.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.educenter.billing.cycle.BillingCycleService;
import uz.educenter.common.groupdirectory.GroupDirectory;
import uz.educenter.common.messaging.EventEnvelope;
import uz.educenter.common.messaging.EventEnvelopeReader;
import uz.educenter.common.messaging.EventSubscriber;
import uz.educenter.common.messaging.Topics;

import java.util.Set;
import java.util.UUID;

/**
 * Billing reacts to enrollment events of the academic module (charge on joining, freeze on freezing).
 */
@Component
@RequiredArgsConstructor
public class EnrollmentEventsListener implements EventSubscriber {

    static final String ENROLLMENT_CREATED = "enrollment.created";

    private final EventEnvelopeReader reader;
    private final GroupDirectory groups;
    private final BillingCycleService cycle;

    @Override
    public Set<String> topics() {
        return Set.of(Topics.ENROLLMENT);
    }

    @Override
    public void handle(EventEnvelope envelope) {
        EnrollmentPayload payload = reader.payload(envelope, EnrollmentPayload.class);
        groups.findEnrollment(payload.groupId(), payload.studentId()).ifPresent(enrollment ->
                cycle.onEnrollmentChanged(enrollment, ENROLLMENT_CREATED.equals(envelope.eventType()),
                        payload.previousStatus()));
    }

    /** The part of the academic enrollment payload billing needs. */
    public record EnrollmentPayload(UUID enrollmentId, UUID groupId, UUID studentId, String status,
                                    String previousStatus) {
    }
}

package uz.educenter.notification.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import uz.educenter.common.messaging.EventEnvelope;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.JwtTokenService;
import uz.educenter.common.security.Role;
import uz.educenter.common.test.TestData;
import uz.educenter.notification.messaging.NotificationEventRouter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Creates users and groups in the database, builds the events the other modules publish and hands them to the
 * notification router the way {@code EventDispatcher} does (in a new transaction).
 */
public class NotificationFixtures {

    private final ObjectMapper objectMapper;
    private final JwtTokenService tokens;
    private final TestData testData;
    private final NotificationEventRouter router;
    private final TransactionTemplate transaction;

    public NotificationFixtures(ObjectMapper objectMapper, JwtTokenService tokens, TestData testData,
                                NotificationEventRouter router, PlatformTransactionManager transactions) {
        this.objectMapper = objectMapper;
        this.tokens = tokens;
        this.testData = testData;
        this.router = router;
        this.transaction = new TransactionTemplate(transactions);
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public UUID user(Role role) {
        return user(role, null);
    }

    public UUID user(Role role, String email) {
        return testData.user(role, email);
    }

    public void link(UUID parentId, UUID studentId) {
        testData.linkParent(parentId, studentId);
    }

    public UUID group(UUID teacherId) {
        UUID groupId = testData.group(teacherId);
        testData.renameGroup(groupId, "IELTS-1");
        return groupId;
    }

    public void enroll(UUID groupId, UUID studentId) {
        testData.enrollSilently(groupId, studentId, "ACTIVE", LocalDate.of(2026, 9, 1));
    }

    public EventEnvelope attendance(UUID groupId, UUID studentId, String status, String previousStatus) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("attendanceId", UUID.randomUUID());
        payload.put("lessonId", UUID.randomUUID());
        payload.put("groupId", groupId);
        payload.put("studentId", studentId);
        payload.put("lessonDate", LocalDate.of(2026, 10, 12).toString());
        payload.put("status", status);
        payload.put("previousStatus", previousStatus);
        return envelope("attendance.marked", studentId, payload);
    }

    public EventEnvelope assignmentCreated(UUID groupId) {
        UUID id = UUID.randomUUID();
        return envelope("assignment.created", id, Map.of("assignmentId", id, "groupId", groupId,
                "title", "Essay", "type", "TEXT", "component", "ASSIGNMENT",
                "deadline", "2026-10-15T14:00:00Z", "maxScore", 20));
    }

    public EventEnvelope paymentReceived(UUID studentId, String amount) {
        UUID id = UUID.randomUUID();
        return envelope("payment.received", id, Map.of("paymentId", id, "studentId", studentId,
                "amount", new BigDecimal(amount), "paidAt", "2026-10-12T05:00:00Z"));
    }

    public EventEnvelope paymentStatus(UUID groupId, UUID studentId, String status, String previousStatus) {
        UUID chargeId = UUID.randomUUID();
        Map<String, Object> payload = new HashMap<>();
        payload.put("chargeId", chargeId);
        payload.put("studentId", studentId);
        payload.put("groupId", groupId);
        payload.put("period", "2026-10");
        payload.put("status", status);
        payload.put("previousStatus", previousStatus);
        payload.put("amount", new BigDecimal("500000.00"));
        payload.put("debt", new BigDecimal("500000.00"));
        payload.put("overdueDays", 3);
        payload.put("dueDate", "2026-10-10");
        return envelope("payment-status.changed", chargeId, payload);
    }

    public EventEnvelope riskChanged(UUID groupId, UUID studentId, String level) {
        return envelope("risk.level-changed", studentId, Map.of("studentId", studentId, "groupId", groupId,
                "level", level, "previousLevel", "YELLOW", "score", 75,
                "reasons", List.of(Map.of("code", "CONSECUTIVE_ABSENCES", "points", 40, "detail", "3"))));
    }

    /** Hands the event to the router in a transaction of its own, as the dispatcher does. */
    public void deliver(EventEnvelope envelope) {
        transaction.executeWithoutResult(status -> router.route(envelope));
    }

    public String bearer(UUID userId, Role role) {
        return "Bearer " + tokens.issueAccessToken(new AuthenticatedUser(userId, role, Set.of()));
    }

    public EventEnvelope envelope(String type, UUID aggregateId, Map<String, Object> payload) {
        return new EventEnvelope(UUID.randomUUID(), type, 1, Instant.now(), "test", aggregateId,
                objectMapper.valueToTree(payload));
    }
}

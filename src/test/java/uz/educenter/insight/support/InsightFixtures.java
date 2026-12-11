package uz.educenter.insight.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import uz.educenter.common.messaging.EventEnvelope;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.JwtTokenService;
import uz.educenter.common.security.Role;
import uz.educenter.common.test.TestData;
import uz.educenter.insight.messaging.InsightEventHandler;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Creates users, groups and enrollments in the database, builds the events the other modules publish and hands
 * them to the insight handler the way {@code EventDispatcher} does (in a new transaction).
 */
public class InsightFixtures {

    private final ObjectMapper objectMapper;
    private final JwtTokenService tokens;
    private final TestData testData;
    private final InsightEventHandler handler;
    private final TransactionTemplate transaction;

    public InsightFixtures(ObjectMapper objectMapper, JwtTokenService tokens, TestData testData,
                           InsightEventHandler handler, PlatformTransactionManager transactions) {
        this.objectMapper = objectMapper;
        this.tokens = tokens;
        this.testData = testData;
        this.handler = handler;
        this.transaction = new TransactionTemplate(transactions);
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public UUID user(Role role) {
        return testData.user(role);
    }

    public void link(UUID parentId, UUID studentId) {
        testData.linkParent(parentId, studentId);
    }

    public UUID group(UUID teacherId) {
        return testData.group(teacherId);
    }

    public void enroll(UUID groupId, UUID studentId, LocalDate joinedAt) {
        // billing is left out: the tests send the payment facts themselves
        testData.enrollSilently(groupId, studentId, "ACTIVE", joinedAt);
    }

    public EventEnvelope attendance(UUID groupId, UUID studentId, LocalDate lessonDate, String status,
                                    Instant at) {
        UUID lessonId = UUID.nameUUIDFromBytes((groupId + "/" + lessonDate).getBytes());
        UUID attendanceId = UUID.nameUUIDFromBytes((lessonId + "/" + studentId).getBytes());
        return envelope(InsightEventHandler.ATTENDANCE_MARKED, attendanceId, at, Map.of("attendanceId", attendanceId,
                "lessonId", lessonId, "groupId", groupId, "studentId", studentId, "lessonDate",
                lessonDate.toString(), "status", status));
    }

    public EventEnvelope grade(UUID groupId, UUID studentId, UUID gradeId, String sourceType, UUID sourceId,
                               int percent, Instant at) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("gradeId", gradeId);
        payload.put("studentId", studentId);
        payload.put("groupId", groupId);
        payload.put("component", "ASSIGNMENT");
        payload.put("sourceType", sourceType);
        payload.put("sourceId", sourceId);
        payload.put("title", "Task");
        payload.put("valuePercent", percent);
        return envelope(InsightEventHandler.GRADE_ASSIGNED, gradeId, at, payload);
    }

    public EventEnvelope assignment(UUID groupId, UUID assignmentId, Instant deadline) {
        return envelope(InsightEventHandler.ASSIGNMENT_CREATED, assignmentId, Instant.now(), Map.of(
                "assignmentId", assignmentId, "groupId", groupId, "title", "Essay", "type", "TEXT",
                "component", "ASSIGNMENT", "deadline", deadline.toString(), "maxScore", 20));
    }

    public EventEnvelope submission(UUID groupId, UUID assignmentId, UUID studentId, Instant at) {
        UUID id = UUID.randomUUID();
        return envelope(InsightEventHandler.SUBMISSION_CREATED, id, at, Map.of("submissionId", id,
                "assignmentId", assignmentId, "groupId", groupId, "studentId", studentId, "version", 1,
                "submittedAt", at.toString(), "late", false));
    }

    public EventEnvelope paymentStatus(UUID groupId, UUID studentId, String period, String status, String debt,
                                       int overdueDays, Instant at) {
        UUID chargeId = UUID.nameUUIDFromBytes((groupId + "/" + studentId + "/" + period).getBytes());
        return envelope(InsightEventHandler.PAYMENT_STATUS_CHANGED, chargeId, at, Map.ofEntries(
                Map.entry("chargeId", chargeId), Map.entry("studentId", studentId), Map.entry("groupId", groupId),
                Map.entry("enrollmentId", UUID.randomUUID()), Map.entry("period", period),
                Map.entry("status", status), Map.entry("amount", new BigDecimal("500000.00")),
                Map.entry("debt", new BigDecimal(debt)), Map.entry("overdueDays", overdueDays),
                Map.entry("dueDate", period + "-10")));
    }

    public EventEnvelope videoWatched(UUID groupId, UUID studentId, UUID videoId, Instant at) {
        return envelope(InsightEventHandler.VIDEO_WATCHED, UUID.randomUUID(), at, Map.of("videoId", videoId,
                "groupId", groupId, "studentId", studentId, "watchedAt", at.toString(), "positionSec", 30,
                "maxWatchedPercent", 10));
    }

    public EventEnvelope videoCompleted(UUID groupId, UUID studentId, UUID videoId, Instant at) {
        return envelope(InsightEventHandler.VIDEO_COMPLETED, UUID.randomUUID(), at, Map.of("videoId", videoId,
                "groupId", groupId, "studentId", studentId, "completedAt", at.toString()));
    }

    /** Hands the event to the insight handler in a transaction of its own, as the dispatcher does. */
    public void deliver(EventEnvelope envelope) {
        transaction.executeWithoutResult(status -> handler.handle(envelope));
    }

    public String bearer(UUID userId, Role role) {
        return bearer(userId, role, Set.of());
    }

    public String bearer(UUID userId, Role role, Set<UUID> children) {
        return "Bearer " + tokens.issueAccessToken(new AuthenticatedUser(userId, role, children));
    }

    public EventEnvelope envelope(String type, UUID aggregateId, Instant at, Map<String, Object> payload) {
        return new EventEnvelope(UUID.randomUUID(), type, 1, at, "test", aggregateId,
                objectMapper.valueToTree(payload));
    }
}

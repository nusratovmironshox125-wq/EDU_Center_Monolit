package uz.educenter.common.test;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;
import uz.educenter.academic.messaging.AcademicEventPublisher;
import uz.educenter.common.messaging.EventPublisher;
import uz.educenter.common.messaging.OutboundEvent;
import uz.educenter.common.messaging.Topics;
import uz.educenter.common.security.Role;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Writes the rows other modules depend on (users, groups, enrollments) straight into the database, so a module's
 * integration test does not have to drive the auth and academic APIs first. An enrollment change is also
 * published as the academic module does it, so billing reacts the same way.
 */
@TestComponent
public class TestData {

    public static final UUID POINTS_100_SCHEME = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static final String PRICE = "600000.00";
    /** BCrypt of "password" — never used for a real login in these tests. */
    private static final String PASSWORD_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5BWX4Z3KlxL5zYp6r2fD9JpXgG6Ki";

    private final JdbcTemplate jdbc;
    private final EventPublisher events;

    public TestData(JdbcTemplate jdbc, EventPublisher events) {
        this.jdbc = jdbc;
        this.events = events;
    }

    public UUID user(Role role) {
        return user(role, null);
    }

    public UUID user(Role role, String email) {
        UUID id = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());
        jdbc.update("""
                        INSERT INTO users (id, full_name, phone, email, password_hash, role, active, created_at, updated_at)
                        VALUES (?, ?, ?, ?, ?, ?, TRUE, ?, ?)""",
                id, role.name().toLowerCase() + " " + id.toString().substring(0, 8), randomPhone(), email,
                PASSWORD_HASH, role.name(), now, now);
        return id;
    }

    public void linkParent(UUID parentId, UUID studentId) {
        jdbc.update("INSERT INTO parent_student (parent_id, student_id, created_at) VALUES (?, ?, ?)",
                parentId, studentId, Timestamp.from(Instant.now()));
    }

    public void deactivate(UUID userId) {
        jdbc.update("UPDATE users SET active = FALSE WHERE id = ?", userId);
    }

    /** An ACTIVE group on a 100-point course (assignment 50%, exam 50%) priced {@value #PRICE}. */
    public UUID group(UUID teacherId) {
        return group(teacherId, POINTS_100_SCHEME, "{\"ASSIGNMENT\": 50, \"EXAM\": 50}", new BigDecimal(PRICE));
    }

    public UUID group(UUID teacherId, UUID schemeId, String weightsJson, BigDecimal monthlyPrice) {
        Timestamp now = Timestamp.from(Instant.now());
        UUID subjectId = UUID.randomUUID();
        jdbc.update("INSERT INTO subjects (id, name, created_at, updated_at) VALUES (?, ?, ?, ?)",
                subjectId, "Subject " + subjectId, now, now);
        UUID courseId = UUID.randomUUID();
        jdbc.update("""
                        INSERT INTO courses (id, subject_id, name, grading_scheme_id, weights, monthly_price,
                                             created_at, updated_at)
                        VALUES (?, ?, ?, ?, ?::jsonb, ?, ?, ?)""",
                courseId, subjectId, "Math", schemeId, weightsJson, monthlyPrice, now, now);
        UUID groupId = UUID.randomUUID();
        jdbc.update("""
                        INSERT INTO groups (id, course_id, teacher_id, name, room, capacity, enrolled_count, status,
                                            created_at, updated_at)
                        VALUES (?, ?, ?, ?, NULL, 30, 0, 'ACTIVE', ?, ?)""",
                groupId, courseId, teacherId, "G-" + groupId.toString().substring(0, 4), now, now);
        return groupId;
    }

    public void renameGroup(UUID groupId, String name) {
        jdbc.update("UPDATE groups SET name = ? WHERE id = ?", name, groupId);
    }

    public void closeGroup(UUID groupId) {
        jdbc.update("UPDATE groups SET status = 'CLOSED' WHERE id = ?", groupId);
    }

    public UUID enroll(UUID groupId, UUID studentId) {
        return enroll(groupId, studentId, "ACTIVE", LocalDate.now());
    }

    /** Creates or changes the enrollment and publishes the event the academic module would; returns its id. */
    public UUID enroll(UUID groupId, UUID studentId, String status, LocalDate joinedAt) {
        return enroll(groupId, studentId, status, joinedAt, true);
    }

    /**
     * Creates or changes the enrollment without telling the other modules (billing creates no charge), for tests
     * that feed those facts themselves.
     */
    public UUID enrollSilently(UUID groupId, UUID studentId, String status, LocalDate joinedAt) {
        return enroll(groupId, studentId, status, joinedAt, false);
    }

    private UUID enroll(UUID groupId, UUID studentId, String status, LocalDate joinedAt, boolean publish) {
        Timestamp now = Timestamp.from(Instant.now());
        var existing = jdbc.query("SELECT id, status FROM enrollments WHERE group_id = ? AND student_id = ?",
                (rs, n) -> Map.entry(rs.getObject("id", UUID.class), rs.getString("status")), groupId, studentId);
        UUID id;
        String previous;
        if (existing.isEmpty()) {
            id = UUID.randomUUID();
            previous = null;
            jdbc.update("""
                            INSERT INTO enrollments (id, group_id, student_id, status, joined_at, created_at, updated_at)
                            VALUES (?, ?, ?, ?, ?, ?, ?)""",
                    id, groupId, studentId, status, Date.valueOf(joinedAt), now, now);
        } else {
            id = existing.getFirst().getKey();
            previous = existing.getFirst().getValue();
            jdbc.update("UPDATE enrollments SET status = ?, joined_at = ?, updated_at = ? WHERE id = ?",
                    status, Date.valueOf(joinedAt), now, id);
        }
        if (!publish) {
            return id;
        }
        var payload = new AcademicEventPublisher.EnrollmentPayload(id, groupId, studentId, status, previous, joinedAt,
                null, new BigDecimal(PRICE));
        events.publish(new OutboundEvent(Topics.ENROLLMENT, studentId.toString(),
                previous == null ? AcademicEventPublisher.ENROLLMENT_CREATED
                        : AcademicEventPublisher.ENROLLMENT_STATUS_CHANGED, 1, id, payload));
        return id;
    }

    private static String randomPhone() {
        return "+99890" + ThreadLocalRandom.current().nextInt(1_000_000, 10_000_000);
    }
}

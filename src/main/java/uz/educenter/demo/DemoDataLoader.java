package uz.educenter.demo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import uz.educenter.academic.course.dto.CourseRequest;
import uz.educenter.academic.course.entity.GradeComponent;
import uz.educenter.academic.course.service.CourseService;
import uz.educenter.academic.enrollment.dto.EnrollRequest;
import uz.educenter.academic.enrollment.service.EnrollmentService;
import uz.educenter.academic.group.dto.GroupRequest;
import uz.educenter.academic.group.dto.ScheduleRequest;
import uz.educenter.academic.group.dto.ScheduleSlot;
import uz.educenter.academic.group.entity.GroupStatus;
import uz.educenter.academic.group.service.GroupService;
import uz.educenter.academic.subject.dto.SubjectRequest;
import uz.educenter.academic.subject.service.SubjectService;
import uz.educenter.auth.parent.service.ParentLinkService;
import uz.educenter.auth.user.dto.UserCreateRequest;
import uz.educenter.auth.user.service.UserService;
import uz.educenter.common.security.Role;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Fills an empty database with demo data in the dev profile: teachers, students with parents, subjects,
 * courses and groups with a schedule and enrolled students. Enrollments publish events, so billing creates
 * the first monthly charges by itself.
 * <p>
 * Uses only the public services of the modules (no direct SQL), so every business rule still applies.
 * Runs after {@code DevAdminSeeder}; does nothing when a subject already exists.
 */
@Slf4j
@Component
@Profile("dev")
@Order(100)
@ConditionalOnProperty(prefix = "educenter.demo", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class DemoDataLoader implements ApplicationRunner {

    private static final long SEED = 2024L;
    private static final UUID POINTS_100 = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID FIVE_SCALE = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private final DemoProperties properties;
    private final UserService userService;
    private final ParentLinkService parentLinkService;
    private final SubjectService subjectService;
    private final CourseService courseService;
    private final GroupService groupService;
    private final EnrollmentService enrollmentService;

    private final Faker faker = new Faker(new Random(SEED));
    private int phoneCounter = 100;

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(properties.password())) {
            log.warn("Demo data is enabled but DEMO_PASSWORD is empty; demo data not loaded");
            return;
        }
        if (!subjectService.search(null, Pageable.ofSize(1)).isEmpty()) {
            log.info("Database already has data; demo data skipped");
            return;
        }

        List<UUID> teachers = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            teachers.add(user(Role.TEACHER, "teacher" + i + "@demo.uz"));
        }
        List<UUID> students = new ArrayList<>();
        for (int i = 1; i <= 18; i++) {
            UUID student = user(Role.STUDENT, "student" + i + "@demo.uz");
            students.add(student);
            if (i <= 6) {
                UUID parent = user(Role.PARENT, "parent" + i + "@demo.uz");
                parentLinkService.link(parent, student);
            }
        }

        Map<String, BigDecimal> prices = Map.of(
                "Ingliz tili", new BigDecimal("450000.00"),
                "Matematika", new BigDecimal("400000.00"),
                "Dasturlash (Java)", new BigDecimal("600000.00"));
        List<UUID> groups = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, BigDecimal> entry : prices.entrySet()) {
            UUID subject = subjectService.create(new SubjectRequest(entry.getKey(), faker.lorem().sentence())).id();
            UUID scheme = index % 2 == 0 ? POINTS_100 : FIVE_SCALE;
            UUID course = courseService.create(new CourseRequest(subject, entry.getKey() + " — boshlang'ich", scheme,
                    Map.of(GradeComponent.ASSIGNMENT, new BigDecimal("40"),
                            GradeComponent.QUIZ, new BigDecimal("20"),
                            GradeComponent.EXAM, new BigDecimal("40")),
                    entry.getValue())).id();
            UUID group = groupService.create(new GroupRequest(course, teachers.get(index),
                    entry.getKey() + " G-" + (index + 1), "Xona " + (101 + index), 12, GroupStatus.ACTIVE)).id();
            groupService.replaceSchedule(group, new ScheduleRequest(List.of(
                    new ScheduleSlot(DayOfWeek.MONDAY, LocalTime.of(14 + index, 0), LocalTime.of(15 + index, 30)),
                    new ScheduleSlot(DayOfWeek.WEDNESDAY, LocalTime.of(14 + index, 0), LocalTime.of(15 + index, 30)),
                    new ScheduleSlot(DayOfWeek.FRIDAY, LocalTime.of(14 + index, 0), LocalTime.of(15 + index, 30)))));
            groups.add(group);
            index++;
        }

        LocalDate joined = LocalDate.now().withDayOfMonth(1);
        for (int i = 0; i < students.size(); i++) {
            enrollmentService.enroll(groups.get(i % groups.size()), new EnrollRequest(students.get(i), joined));
        }
        log.info("Demo data loaded: {} teachers, {} students, {} groups", teachers.size(), students.size(),
                groups.size());
    }

    private UUID user(Role role, String email) {
        String phone = "+99890" + String.format("%07d", phoneCounter++);
        return userService.create(new UserCreateRequest(faker.name().fullName(), phone, email,
                properties.password(), role)).id();
    }
}

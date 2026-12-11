package uz.educenter.academic.policy;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import uz.educenter.academic.enrollment.repository.EnrollmentRepository;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.CurrentUserProvider;

import java.util.UUID;

/**
 * BR-14 for student data: admin; the student; the student's parent; a teacher of one of the student's groups.
 */
@Component
@RequiredArgsConstructor
public class StudentAccessPolicy {

    private final CurrentUserProvider currentUser;
    private final EnrollmentRepository enrollments;

    public void assertCanView(UUID studentId) {
        AuthenticatedUser user = currentUser.current();
        boolean allowed = switch (user.role()) {
            case ADMIN -> true;
            case STUDENT -> user.id().equals(studentId);
            case PARENT -> user.children().contains(studentId);
            case TEACHER -> enrollments.existsByStudentIdAndGroupTeacherId(studentId, user.id());
        };
        if (!allowed) {
            throw new AccessDeniedException("Not your student");
        }
    }
}

package uz.educenter.academic.policy;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import uz.educenter.academic.group.repository.GroupRepository;
import uz.educenter.common.exception.ResourceNotFoundException;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.CurrentUserProvider;
import uz.educenter.common.security.Role;

import java.util.UUID;

/**
 * BR-14 for groups: admins see every group, a teacher only the groups they teach.
 */
@Component
@RequiredArgsConstructor
public class GroupAccessPolicy {

    private final CurrentUserProvider currentUser;
    private final GroupRepository groups;

    /**
     * Admin, or the teacher of this group.
     */
    public void assertCanAccess(UUID groupId) {
        AuthenticatedUser user = currentUser.current();
        if (user.hasRole(Role.ADMIN)) {
            return;
        }
        UUID teacherId = groups.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", groupId))
                .getTeacherId();
        if (!(user.hasRole(Role.TEACHER) && user.id().equals(teacherId))) {
            throw new AccessDeniedException("Not your group");
        }
    }

    /**
     * Teachers always search only their own groups, whatever filter they send.
     */
    public UUID restrictTeacherFilter(UUID requestedTeacherId) {
        AuthenticatedUser user = currentUser.current();
        return user.hasRole(Role.TEACHER) ? user.id() : requestedTeacherId;
    }
}

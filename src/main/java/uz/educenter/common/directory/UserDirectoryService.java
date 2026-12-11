package uz.educenter.common.directory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.educenter.common.exception.BusinessException;
import uz.educenter.common.security.Role;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Answers user lookups of the other modules straight from the {@code users} and {@code parent_student} tables
 * (no copy of the data is kept).
 */
@Service
@RequiredArgsConstructor
public class UserDirectoryService implements UserDirectory {

    private final UserProfileRepository profiles;
    private final ParentChildRepository parentChildren;

    @Override
    @Transactional(readOnly = true)
    public UserProfile requireActive(UUID userId, Role role) {
        UserProfile profile = profiles.findById(userId)
                .orElseThrow(() -> new BusinessException("Unknown user " + userId));
        if (!profile.isActive() || profile.getRole() != role) {
            throw new BusinessException("User " + userId + " is not an active " + role);
        }
        return profile;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, UserProfile> findAll(Collection<UUID> userIds) {
        return profiles.findByIdIn(userIds).stream()
                .collect(Collectors.toMap(UserProfile::getId, Function.identity()));
    }

    @Override
    @Transactional(readOnly = true)
    public Collection<UUID> parentsOf(UUID studentId) {
        return parentChildren.findParentIds(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Collection<UUID> activeIdsWithRole(Role role) {
        return profiles.findActiveIdsByRole(role);
    }
}

package uz.educenter.insight.dashboard.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import uz.educenter.common.groupdirectory.GroupAccessGuard;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.CurrentUserProvider;
import uz.educenter.common.security.Role;
import uz.educenter.insight.dashboard.dto.AdminDashboard;
import uz.educenter.insight.dashboard.dto.TeacherDashboard;
import uz.educenter.insight.dashboard.service.DashboardService;
import uz.educenter.insight.stats.dto.StudentStats;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardCache cache;
    private final CurrentUserProvider currentUser;
    private final GroupAccessGuard access;

    @Override
    public AdminDashboard admin() {
        return cache.admin();
    }

    @Override
    public TeacherDashboard teacher() {
        return cache.teacher(currentUser.current().id());
    }

    @Override
    public StudentStats student() {
        return cache.student(currentUser.current().id());
    }

    @Override
    public StudentStats parent(UUID studentId) {
        AuthenticatedUser user = access.assertCanViewStudent(studentId);
        if (!user.hasRole(Role.PARENT)) {
            throw new AccessDeniedException("Parents only");
        }
        return cache.parent(studentId);
    }
}

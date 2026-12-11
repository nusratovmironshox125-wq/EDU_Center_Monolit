package uz.educenter.insight.dashboard.service;

import uz.educenter.insight.dashboard.dto.AdminDashboard;
import uz.educenter.insight.dashboard.dto.TeacherDashboard;
import uz.educenter.insight.stats.dto.StudentStats;

import java.util.UUID;

public interface DashboardService {

    AdminDashboard admin();

    TeacherDashboard teacher();

    StudentStats student();

    /** Linked parent only. */
    StudentStats parent(UUID studentId);
}

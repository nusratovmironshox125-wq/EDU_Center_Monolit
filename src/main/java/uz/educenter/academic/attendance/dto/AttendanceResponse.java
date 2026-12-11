package uz.educenter.academic.attendance.dto;

import uz.educenter.academic.attendance.entity.AttendanceStatus;

import java.util.UUID;

public record AttendanceResponse(UUID studentId, String fullName, AttendanceStatus status) {
}

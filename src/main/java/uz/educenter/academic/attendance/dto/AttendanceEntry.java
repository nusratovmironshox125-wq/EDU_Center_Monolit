package uz.educenter.academic.attendance.dto;

import jakarta.validation.constraints.NotNull;
import uz.educenter.academic.attendance.entity.AttendanceStatus;

import java.util.UUID;

public record AttendanceEntry(@NotNull UUID studentId, @NotNull AttendanceStatus status) {
}

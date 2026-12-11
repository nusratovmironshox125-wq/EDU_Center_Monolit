package uz.educenter.academic.attendance.dto;

import uz.educenter.academic.attendance.entity.AttendanceStatus;

import java.time.LocalDate;
import java.util.UUID;

public record StudentAttendanceRecord(UUID lessonId, UUID groupId, LocalDate lessonDate, String topic,
                                      AttendanceStatus status) {
}

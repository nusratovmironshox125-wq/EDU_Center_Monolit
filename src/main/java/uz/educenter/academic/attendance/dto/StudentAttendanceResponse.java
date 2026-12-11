package uz.educenter.academic.attendance.dto;

import uz.educenter.academic.attendance.domain.AttendanceRateCalculator.AttendanceSummary;

import java.util.List;
import java.util.UUID;

public record StudentAttendanceResponse(UUID studentId, AttendanceSummary summary,
                                        List<StudentAttendanceRecord> records) {
}

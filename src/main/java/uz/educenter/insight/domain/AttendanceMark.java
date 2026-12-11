package uz.educenter.insight.domain;

import java.time.LocalDate;

public record AttendanceMark(LocalDate lessonDate, AttendanceStatus status) {
}

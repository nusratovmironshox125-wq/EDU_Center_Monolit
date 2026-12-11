package uz.educenter.academic.enrollment.dto;

import jakarta.validation.constraints.NotNull;
import uz.educenter.academic.enrollment.entity.EnrollmentStatus;

public record EnrollmentStatusRequest(@NotNull EnrollmentStatus status) {
}

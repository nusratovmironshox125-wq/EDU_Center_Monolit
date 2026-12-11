package uz.educenter.learning.assignment.dto;

import uz.educenter.learning.assignment.entity.AssignmentType;
import uz.educenter.learning.grading.domain.GradeComponent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AssignmentResponse(
        UUID id,
        UUID groupId,
        String title,
        String description,
        AssignmentType type,
        Instant deadline,
        BigDecimal maxScore,
        GradeComponent component
) {
}

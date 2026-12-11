package uz.educenter.learning.grade.dto;

import uz.educenter.learning.grade.entity.GradeSourceType;
import uz.educenter.learning.grading.domain.GradeComponent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record GradeResponse(UUID id, UUID studentId, UUID groupId, GradeComponent component,
                            GradeSourceType sourceType, UUID sourceId, String title, BigDecimal valuePercent,
                            UUID gradedBy, Instant updatedAt) {
}

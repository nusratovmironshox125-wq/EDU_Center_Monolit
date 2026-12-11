package uz.educenter.learning.grade.dto;

import uz.educenter.learning.grade.entity.GradeSourceType;
import uz.educenter.learning.grading.domain.GradeComponent;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Internal command used by submissions, quizzes and manual grading.
 *
 * @param gradedBy the teacher, or {@code null} when the system grades (quiz auto-submit)
 */
public record GradeCommand(UUID studentId, UUID groupId, GradeComponent component, GradeSourceType sourceType,
                           UUID sourceId, String title, BigDecimal valuePercent, UUID gradedBy) {
}

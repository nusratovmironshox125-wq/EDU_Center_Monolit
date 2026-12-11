package uz.educenter.academic.course.dto;

import uz.educenter.academic.course.entity.GradeComponent;
import uz.educenter.academic.gradingscheme.entity.GradingSchemeCode;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CourseResponse(
        UUID id,
        UUID subjectId,
        String subjectName,
        String name,
        UUID gradingSchemeId,
        GradingSchemeCode gradingSchemeCode,
        Map<GradeComponent, BigDecimal> weights,
        BigDecimal monthlyPrice
) {
}

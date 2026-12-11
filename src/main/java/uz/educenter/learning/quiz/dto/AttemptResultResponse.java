package uz.educenter.learning.quiz.dto;

import uz.educenter.learning.quiz.entity.AttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AttemptResultResponse(UUID attemptId, UUID quizId, UUID studentId, AttemptStatus status,
                                    Instant startedAt, Instant finishedAt, int correctCount, int totalQuestions,
                                    BigDecimal scorePercent) {
}

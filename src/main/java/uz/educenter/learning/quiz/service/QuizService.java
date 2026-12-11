package uz.educenter.learning.quiz.service;

import uz.educenter.learning.quiz.dto.QuizRequest;
import uz.educenter.learning.quiz.dto.TeacherQuizResponse;
import uz.educenter.learning.quiz.entity.Quiz;

import java.util.UUID;

public interface QuizService {

    TeacherQuizResponse create(UUID assignmentId, QuizRequest request);

    /** Teacher view with answers for staff, student view without answers for everybody else. */
    Object view(UUID quizId);

    /** The quiz of a QUIZ assignment, seen the same way as {@link #view}. */
    Object viewByAssignment(UUID assignmentId);

    Quiz getRequired(UUID quizId);
}

package uz.educenter.academic.lesson.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.educenter.academic.lesson.dto.LessonRequest;
import uz.educenter.academic.lesson.dto.LessonResponse;
import uz.educenter.academic.lesson.entity.Lesson;

import java.time.LocalDate;
import java.util.UUID;

public interface LessonService {

    LessonResponse create(UUID groupId, LessonRequest request);

    LessonResponse update(UUID lessonId, LessonRequest request);

    Page<LessonResponse> list(UUID groupId, LocalDate from, LocalDate to, Pageable pageable);

    /**
     * Loads the lesson and checks that the current user may manage its group.
     */
    Lesson getAccessible(UUID lessonId);
}

package uz.educenter.academic.course.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.educenter.academic.course.dto.CourseRequest;
import uz.educenter.academic.course.dto.CourseResponse;
import uz.educenter.academic.course.entity.Course;

import java.util.UUID;

public interface CourseService {

    CourseResponse create(CourseRequest request);

    CourseResponse update(UUID id, CourseRequest request);

    void delete(UUID id);

    CourseResponse get(UUID id);

    Page<CourseResponse> search(UUID subjectId, String query, Pageable pageable);

    Course getRequired(UUID id);
}

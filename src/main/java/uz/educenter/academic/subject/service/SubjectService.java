package uz.educenter.academic.subject.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.educenter.academic.subject.dto.SubjectRequest;
import uz.educenter.academic.subject.dto.SubjectResponse;
import uz.educenter.academic.subject.entity.Subject;

import java.util.UUID;

public interface SubjectService {

    SubjectResponse create(SubjectRequest request);

    SubjectResponse update(UUID id, SubjectRequest request);

    void delete(UUID id);

    Page<SubjectResponse> search(String query, Pageable pageable);

    Subject getRequired(UUID id);
}

package uz.educenter.learning.assignment.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.educenter.common.exception.BusinessException;
import uz.educenter.common.exception.ConflictException;
import uz.educenter.common.exception.ResourceNotFoundException;
import uz.educenter.common.groupdirectory.GroupAccessGuard;
import uz.educenter.learning.assignment.dto.AssignmentRequest;
import uz.educenter.learning.assignment.dto.AssignmentResponse;
import uz.educenter.learning.assignment.entity.Assignment;
import uz.educenter.learning.assignment.entity.AssignmentType;
import uz.educenter.learning.assignment.repository.AssignmentRepository;
import uz.educenter.learning.assignment.service.AssignmentService;
import uz.educenter.learning.assignment.service.AssignmentUsage;
import uz.educenter.learning.grading.domain.GradeComponent;
import uz.educenter.learning.messaging.LearningEventPublisher;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository repository;
    private final GroupAccessGuard access;
    private final List<AssignmentUsage> usages;
    private final LearningEventPublisher events;

    @Override
    @Transactional
    public AssignmentResponse create(UUID groupId, AssignmentRequest request) {
        access.assertStaff(groupId);
        Assignment assignment = new Assignment();
        assignment.setGroupId(groupId);
        assignment.setType(request.type());
        apply(assignment, request);
        Assignment saved = repository.save(assignment);
        events.assignmentCreated(saved);
        return AssignmentService.toResponse(saved);
    }

    @Override
    @Transactional
    public AssignmentResponse update(UUID id, AssignmentRequest request) {
        Assignment assignment = getManaged(id);
        if (assignment.getType() != request.type()) {
            throw new BusinessException("Assignment type can not be changed");
        }
        apply(assignment, request);
        return AssignmentService.toResponse(assignment);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Assignment assignment = getManaged(id);
        if (usages.stream().anyMatch(usage -> usage.isUsed(id))) {
            throw new ConflictException("Assignment already has submissions or attempts");
        }
        repository.delete(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentResponse get(UUID id) {
        return AssignmentService.toResponse(getVisible(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssignmentResponse> list(UUID groupId, Pageable pageable) {
        access.assertViewer(groupId);
        return repository.findByGroupId(groupId, pageable).map(AssignmentService::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Assignment getVisible(UUID id) {
        Assignment assignment = getRequired(id);
        access.assertViewer(assignment.getGroupId());
        return assignment;
    }

    @Override
    @Transactional(readOnly = true)
    public Assignment getManaged(UUID id) {
        Assignment assignment = getRequired(id);
        access.assertStaff(assignment.getGroupId());
        return assignment;
    }

    @Override
    @Transactional(readOnly = true)
    public Assignment getRequired(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Assignment", id));
    }

    private static void apply(Assignment assignment, AssignmentRequest request) {
        assignment.setTitle(request.title().trim());
        assignment.setDescription(request.description());
        assignment.setDeadline(request.deadline());
        assignment.setMaxScore(request.maxScore());
        assignment.setComponent(componentFor(request));
    }

    private static GradeComponent componentFor(AssignmentRequest request) {
        if (request.type() == AssignmentType.QUIZ) {
            return GradeComponent.QUIZ;
        }
        if (request.component() == GradeComponent.QUIZ) {
            throw new BusinessException("Only QUIZ assignments count as the QUIZ component");
        }
        return request.component() == null ? GradeComponent.ASSIGNMENT : request.component();
    }
}

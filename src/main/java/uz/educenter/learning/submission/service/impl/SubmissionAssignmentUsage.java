package uz.educenter.learning.submission.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.educenter.learning.assignment.service.AssignmentUsage;
import uz.educenter.learning.submission.repository.SubmissionRepository;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class SubmissionAssignmentUsage implements AssignmentUsage {

    private final SubmissionRepository submissions;

    @Override
    public boolean isUsed(UUID assignmentId) {
        return submissions.existsByAssignmentId(assignmentId);
    }
}

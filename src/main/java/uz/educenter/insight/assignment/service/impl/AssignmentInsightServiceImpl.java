package uz.educenter.insight.assignment.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.educenter.insight.assignment.dto.AssignmentFact;
import uz.educenter.insight.assignment.dto.SubmissionFact;
import uz.educenter.insight.assignment.repository.AssignmentInsightRepository;
import uz.educenter.insight.assignment.service.AssignmentInsightService;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignmentInsightServiceImpl implements AssignmentInsightService {

    private final AssignmentInsightRepository repository;

    @Override
    @Transactional
    public void applyAssignment(AssignmentFact fact) {
        repository.upsertAssignment(fact);
    }

    @Override
    @Transactional
    public void applySubmission(SubmissionFact fact) {
        repository.addSubmission(fact);
    }

    @Override
    @Transactional(readOnly = true)
    public int overdueUnsubmitted(UUID studentId, UUID groupId, Instant since, Instant now, Set<UUID> graded) {
        return (int) repository.overdueWithoutSubmission(studentId, groupId, since, now).stream()
                .filter(id -> !graded.contains(id)).count();
    }
}

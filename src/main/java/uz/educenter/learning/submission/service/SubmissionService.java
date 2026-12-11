package uz.educenter.learning.submission.service;

import org.springframework.web.multipart.MultipartFile;
import uz.educenter.learning.submission.dto.GradeSubmissionRequest;
import uz.educenter.learning.submission.dto.StoredFile;
import uz.educenter.learning.submission.dto.SubmissionResponse;

import java.util.List;
import java.util.UUID;

public interface SubmissionService {

    SubmissionResponse submit(UUID assignmentId, MultipartFile file, String text, String link);

    /** Latest version of every student; optional filters on the late flag and on grading. */
    List<SubmissionResponse> list(UUID assignmentId, Boolean late, Boolean graded);

    /** Every version the current student sent for an assignment, oldest first. */
    List<SubmissionResponse> mine(UUID assignmentId);

    StoredFile file(UUID submissionId);

    SubmissionResponse grade(UUID submissionId, GradeSubmissionRequest request);
}

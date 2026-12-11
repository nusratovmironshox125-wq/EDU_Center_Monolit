package uz.educenter.academic.gradingscheme.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.educenter.academic.gradingscheme.dto.GradingSchemeRequest;
import uz.educenter.academic.gradingscheme.dto.GradingSchemeResponse;
import uz.educenter.academic.gradingscheme.entity.GradingScheme;

import java.util.UUID;

public interface GradingSchemeService {

    GradingSchemeResponse create(GradingSchemeRequest request);

    Page<GradingSchemeResponse> list(Pageable pageable);

    GradingScheme getRequired(UUID id);
}

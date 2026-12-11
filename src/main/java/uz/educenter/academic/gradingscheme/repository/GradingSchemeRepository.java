package uz.educenter.academic.gradingscheme.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.educenter.academic.gradingscheme.entity.GradingScheme;

import java.util.UUID;

public interface GradingSchemeRepository extends JpaRepository<GradingScheme, UUID> {

    boolean existsByNameIgnoreCase(String name);
}

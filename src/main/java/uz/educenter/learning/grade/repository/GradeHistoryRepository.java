package uz.educenter.learning.grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.educenter.learning.grade.entity.GradeHistory;

import java.util.List;
import java.util.UUID;

public interface GradeHistoryRepository extends JpaRepository<GradeHistory, UUID> {

    List<GradeHistory> findByGradeIdOrderByChangedAtAsc(UUID gradeId);
}

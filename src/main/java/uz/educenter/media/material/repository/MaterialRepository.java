package uz.educenter.media.material.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.educenter.media.material.entity.Material;

import java.util.List;
import java.util.UUID;

public interface MaterialRepository extends JpaRepository<Material, UUID> {

    List<Material> findByGroupIdOrderByCreatedAtDesc(UUID groupId);
}

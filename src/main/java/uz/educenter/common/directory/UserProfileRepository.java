package uz.educenter.common.directory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.educenter.common.security.Role;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {

    List<UserProfile> findByIdIn(Collection<UUID> ids);

    @Query("SELECT p.id FROM UserProfile p WHERE p.role = :role AND p.active = true")
    List<UUID> findActiveIdsByRole(@Param("role") Role role);
}

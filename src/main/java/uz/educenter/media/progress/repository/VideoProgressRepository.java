package uz.educenter.media.progress.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.educenter.media.progress.entity.VideoProgress;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoProgressRepository extends JpaRepository<VideoProgress, UUID> {

    Optional<VideoProgress> findByVideoIdAndStudentId(UUID videoId, UUID studentId);

    List<VideoProgress> findByVideoId(UUID videoId);
}

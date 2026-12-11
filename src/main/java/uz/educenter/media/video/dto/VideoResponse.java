package uz.educenter.media.video.dto;

import uz.educenter.media.video.entity.VideoSource;
import uz.educenter.media.video.entity.VideoStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * A video without its playable address; that comes from {@code GET /videos/{id}/stream-url}.
 */
public record VideoResponse(UUID id, UUID groupId, UUID lessonId, String title, VideoSource source,
                            String contentType, Long sizeBytes, Integer durationSec, VideoStatus status,
                            UUID uploadedBy, Instant createdAt) {
}

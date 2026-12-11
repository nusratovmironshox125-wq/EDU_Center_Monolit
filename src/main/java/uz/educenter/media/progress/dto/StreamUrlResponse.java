package uz.educenter.media.progress.dto;

import uz.educenter.media.video.entity.VideoSource;

import java.time.Instant;
import java.util.UUID;

/**
 * Address to play plus where to continue. {@code expiresAt} is null for YouTube/Vimeo links.
 */
public record StreamUrlResponse(UUID videoId, VideoSource source, String url, Instant expiresAt,
                                Integer durationSec, int resumePositionSec) {
}

package uz.educenter.media.progress.service;

import uz.educenter.media.progress.dto.ProgressRequest;
import uz.educenter.media.progress.dto.ProgressResponse;
import uz.educenter.media.progress.dto.StreamUrlResponse;
import uz.educenter.media.progress.dto.VideoAnalyticsResponse;

import java.util.UUID;

public interface ProgressService {

    /** Members of the group: where to play from (signed for 10 minutes) and where to continue. */
    StreamUrlResponse streamUrl(UUID videoId);

    /** Active student of the group: buffers a player report in Redis. */
    ProgressResponse record(UUID videoId, ProgressRequest request);

    /** Writes buffered reports to the database and publishes video events. Returns the entries written. */
    int flush();

    /** Staff of the group. */
    VideoAnalyticsResponse analytics(UUID videoId);
}

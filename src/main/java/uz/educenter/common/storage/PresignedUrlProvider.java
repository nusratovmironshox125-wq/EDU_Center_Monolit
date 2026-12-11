package uz.educenter.common.storage;

import java.time.Duration;

/**
 * Creates time-limited download links (used for video streaming).
 */
public interface PresignedUrlProvider {

    String presignedGetUrl(String key, Duration expiry);
}

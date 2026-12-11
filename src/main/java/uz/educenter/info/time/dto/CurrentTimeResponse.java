package uz.educenter.info.time.dto;

import java.time.Instant;
import java.time.OffsetDateTime;

/**
 * Current time for the site clock.
 *
 * @param zone       time zone id (Asia/Tashkent)
 * @param dateTime   current date-time in that zone with its offset, e.g. 2026-12-11T17:18:48+05:00
 * @param epochMillis the same moment in milliseconds, for a browser clock that keeps ticking
 * @param source     where the time came from: the time server's name, or {@code SYSTEM} when it was unreachable
 * @param syncedAt   when the time server was last asked successfully; {@code null} if never
 */
public record CurrentTimeResponse(String zone, OffsetDateTime dateTime, long epochMillis, String source,
                                  Instant syncedAt) {
}

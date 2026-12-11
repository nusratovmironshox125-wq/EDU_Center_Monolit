package uz.educenter.info.time.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uz.educenter.info.time.TimeProperties;
import uz.educenter.info.time.dto.CurrentTimeResponse;
import uz.educenter.info.time.service.TimeService;
import uz.educenter.info.time.source.ExternalTimeSource;
import uz.educenter.info.time.source.TimeSourceException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Asks the external time server at most once per {@code sync-interval} and remembers how far the server clock
 * is from this computer's clock (the offset). Between requests the time is "own clock + offset", so the server
 * is not called on every page. When the server is unreachable the last known offset is kept, or the computer's
 * own clock is used ({@code source = SYSTEM}).
 */
@Slf4j
@Service
public class TimeServiceImpl implements TimeService {

    static final String SYSTEM = "SYSTEM";

    private final ExternalTimeSource source;
    private final TimeProperties properties;
    private final Clock clock;

    private Sync last;
    private Instant lastAttempt;

    public TimeServiceImpl(ExternalTimeSource source, TimeProperties properties, Clock clock) {
        this.source = source;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public CurrentTimeResponse now() {
        Sync sync = currentSync();
        Instant now = clock.instant().plus(sync == null ? Duration.ZERO : sync.offset());
        return new CurrentTimeResponse(properties.zone().getId(), now.atZone(properties.zone()).toOffsetDateTime(),
                now.toEpochMilli(), sync == null ? SYSTEM : source.name(), sync == null ? null : sync.syncedAt());
    }

    private synchronized Sync currentSync() {
        Instant local = clock.instant();
        boolean due = lastAttempt == null || !local.isBefore(lastAttempt.plus(properties.syncInterval()));
        if (due) {
            lastAttempt = local;
            try {
                Instant external = source.now(properties.zone());
                last = new Sync(Duration.between(clock.instant(), external), external);
            } catch (TimeSourceException ex) {
                log.warn("{}; using {}", ex.getMessage(), last == null ? "the system clock" : "the last offset");
            }
        }
        return last;
    }

    private record Sync(Duration offset, Instant syncedAt) {
    }
}

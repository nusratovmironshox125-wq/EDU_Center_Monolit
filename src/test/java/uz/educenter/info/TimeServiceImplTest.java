package uz.educenter.info;

import org.junit.jupiter.api.Test;
import uz.educenter.info.time.TimeProperties;
import uz.educenter.info.time.dto.CurrentTimeResponse;
import uz.educenter.info.time.service.impl.TimeServiceImpl;
import uz.educenter.info.time.source.ExternalTimeSource;
import uz.educenter.info.time.source.TimeSourceException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class TimeServiceImplTest {

    private static final ZoneId TASHKENT = ZoneId.of("Asia/Tashkent");
    private static final Instant LOCAL = Instant.parse("2026-12-11T12:00:00Z");
    private final TimeProperties properties = new TimeProperties(TASHKENT, "http://x/{zone}", Duration.ofMinutes(10),
            Duration.ofSeconds(1));

    @Test
    void now_usesExternalTimeAndTashkentOffset() {
        FakeSource source = new FakeSource(LOCAL.plusSeconds(90));
        TimeServiceImpl service = new TimeServiceImpl(source, properties, Clock.fixed(LOCAL, ZoneOffset.UTC));

        CurrentTimeResponse now = service.now();

        assertThat(now.source()).isEqualTo("fake");
        assertThat(now.dateTime().getOffset()).isEqualTo(ZoneOffset.ofHours(5));
        assertThat(now.dateTime().toLocalTime().toString()).isEqualTo("17:01:30");
        assertThat(now.epochMillis()).isEqualTo(LOCAL.plusSeconds(90).toEpochMilli());
    }

    @Test
    void now_asksServerOncePerSyncInterval() {
        FakeSource source = new FakeSource(LOCAL);
        TimeServiceImpl service = new TimeServiceImpl(source, properties, Clock.fixed(LOCAL, ZoneOffset.UTC));

        service.now();
        service.now();

        assertThat(source.calls.get()).isEqualTo(1);
    }

    @Test
    void now_serverDown_fallsBackToSystemClock() {
        FakeSource source = new FakeSource(null);
        TimeServiceImpl service = new TimeServiceImpl(source, properties, Clock.fixed(LOCAL, ZoneOffset.UTC));

        CurrentTimeResponse now = service.now();

        assertThat(now.source()).isEqualTo("SYSTEM");
        assertThat(now.syncedAt()).isNull();
        assertThat(now.epochMillis()).isEqualTo(LOCAL.toEpochMilli());
    }

    private static final class FakeSource implements ExternalTimeSource {
        private final Instant answer;
        private final AtomicInteger calls = new AtomicInteger();

        FakeSource(Instant answer) {
            this.answer = answer;
        }

        @Override
        public Instant now(ZoneId zone) {
            calls.incrementAndGet();
            if (answer == null) {
                throw new TimeSourceException("down", null);
            }
            return answer;
        }

        @Override
        public String name() {
            return "fake";
        }
    }
}

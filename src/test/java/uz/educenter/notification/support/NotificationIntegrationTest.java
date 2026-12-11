package uz.educenter.notification.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import uz.educenter.common.security.JwtTokenService;
import uz.educenter.common.test.IntegrationTest;
import uz.educenter.common.test.TestData;
import uz.educenter.notification.messaging.NotificationEventRouter;
import uz.educenter.notification.notification.entity.Notification;
import uz.educenter.notification.notification.entity.NotificationChannel;
import uz.educenter.notification.notification.entity.NotificationStatus;
import uz.educenter.notification.notification.repository.NotificationRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.awaitility.Awaitility.await;

/**
 * PostgreSQL container, events handed to the router directly and a movable clock.
 */
@IntegrationTest
@AutoConfigureMockMvc
@Import(NotificationIntegrationTest.ClockConfig.class)
public abstract class NotificationIntegrationTest {

    protected static final Instant NOW = Instant.parse("2026-10-12T05:00:00Z");

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;
    @Autowired
    protected MutableClock clock;
    @Autowired
    protected NotificationRepository notifications;
    @Autowired
    private JwtTokenService tokens;
    @Autowired
    private TestData testData;
    @Autowired
    private NotificationEventRouter router;
    @Autowired
    private PlatformTransactionManager transactions;

    protected NotificationFixtures fx;

    @BeforeEach
    void setUpFixtures() {
        clock.set(NOW);
        fx = new NotificationFixtures(objectMapper, tokens, testData, router, transactions);
    }

    protected JsonNode data(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    protected List<Notification> of(UUID userId) {
        return notifications.findAll().stream().filter(n -> n.getUserId().equals(userId)).toList();
    }

    /** Waits until the asynchronous senders have recorded an outcome on every notification of the user. */
    protected List<Notification> awaitDelivered(UUID userId, int expected) {
        return awaitDelivered(userId, expected, Duration.ofSeconds(10));
    }

    protected List<Notification> awaitDelivered(UUID userId, int expected, Duration timeout) {
        await().atMost(timeout).until(() -> {
            List<Notification> mine = of(userId);
            return mine.size() == expected && mine.stream().noneMatch(n -> n.getStatus() == NotificationStatus.PENDING);
        });
        return of(userId);
    }

    protected static Notification on(List<Notification> list, NotificationChannel channel) {
        return list.stream().filter(n -> n.getChannel() == channel).findFirst()
                .orElseThrow(() -> new AssertionError("No " + channel + " notification in " + list));
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ClockConfig {

        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock(NOW);
        }
    }
}

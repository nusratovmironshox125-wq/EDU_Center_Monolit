package uz.educenter.insight.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import uz.educenter.common.security.JwtTokenService;
import uz.educenter.common.test.IntegrationTest;
import uz.educenter.common.test.TestData;
import org.springframework.transaction.PlatformTransactionManager;
import uz.educenter.insight.messaging.InsightEventHandler;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * PostgreSQL and Redis containers, events handed to the insight handler directly, the weekly scheduler off and a movable
 * clock. "Today" is Monday 2026-10-12, 10:00 in Tashkent.
 */
@IntegrationTest
@AutoConfigureMockMvc
@Import({RedisTestcontainersConfiguration.class, InsightIntegrationTest.ClockConfig.class})
@TestPropertySource(properties = "educenter.insight.risk-enabled=false")
public abstract class InsightIntegrationTest {

    protected static final ZoneId TASHKENT = ZoneId.of("Asia/Tashkent");
    protected static final LocalDate TODAY = LocalDate.of(2026, 10, 12);
    protected static final Instant NOW = Instant.parse("2026-10-12T05:00:00Z");

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;
    @Autowired
    protected MutableClock clock;
    @Autowired
    private JwtTokenService tokens;
    @Autowired
    private TestData testData;
    @Autowired
    private PlatformTransactionManager transactions;
    @Autowired
    private InsightEventHandler handler;

    protected InsightFixtures fx;

    @BeforeEach
    void setUpFixtures() {
        clock.set(NOW);
        fx = new InsightFixtures(objectMapper, tokens, testData, handler, transactions);
    }

    protected JsonNode data(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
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

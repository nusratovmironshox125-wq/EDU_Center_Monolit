package uz.educenter.billing.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.JwtTokenService;
import uz.educenter.common.security.Role;
import uz.educenter.common.test.IntegrationTest;
import uz.educenter.common.test.TestData;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Billing integration tests run on a movable clock. "Today" starts at 2026-09-05 12:00 in Tashkent.
 */
@IntegrationTest
@AutoConfigureMockMvc
@Import(BillingIntegrationTest.ClockConfig.class)
@TestPropertySource(properties = "educenter.billing.schedulers-enabled=false")
public abstract class BillingIntegrationTest {

    protected static final ZoneId TASHKENT = ZoneId.of("Asia/Tashkent");
    protected static final String PRICE = "600000.00";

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

    protected String admin;

    @BeforeEach
    void resetClock() {
        setToday(LocalDate.of(2026, 9, 5));
    }

    /** Moves the clock; tokens are checked against it, so the admin token is issued again. */
    protected void setToday(LocalDate date) {
        clock.set(LocalDateTime.of(date, java.time.LocalTime.NOON).atZone(TASHKENT).toInstant());
        admin = bearer(UUID.randomUUID(), Role.ADMIN);
    }

    protected UUID user(Role role) {
        return testData.user(role);
    }

    protected UUID group(UUID teacherId) {
        return testData.group(teacherId);
    }

    /** Changes the enrollment and publishes the event the academic module does; returns the enrollment id. */
    protected UUID enroll(UUID groupId, UUID studentId, String status, LocalDate joinedAt) {
        return testData.enroll(groupId, studentId, status, joinedAt);
    }

    protected String bearer(UUID userId, Role role) {
        return bearer(userId, role, Set.of());
    }

    protected String bearer(UUID userId, Role role, Set<UUID> children) {
        return "Bearer " + tokens.issueAccessToken(new AuthenticatedUser(userId, role, children));
    }

    protected MockHttpServletRequestBuilder pay(String key, UUID studentId, String amount) throws Exception {
        return pay(admin, key, studentId, amount);
    }

    protected MockHttpServletRequestBuilder pay(String bearer, String key, UUID studentId, String amount)
            throws Exception {
        MockHttpServletRequestBuilder request = post("/api/v1/payments").header(HttpHeaders.AUTHORIZATION, bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("studentId", studentId, "amount", amount,
                        "method", "CASH")));
        return key == null ? request : request.header("Idempotency-Key", key);
    }

    protected JsonNode data(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }


    @TestConfiguration(proxyBeanMethods = false)
    static class ClockConfig {

        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock(Instant.parse("2026-09-05T07:00:00Z"));
        }
    }
}

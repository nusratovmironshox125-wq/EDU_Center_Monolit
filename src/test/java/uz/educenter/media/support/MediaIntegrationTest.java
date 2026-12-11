package uz.educenter.media.support;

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
import org.springframework.mock.web.MockMultipartFile;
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
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * Base for media integration tests: PostgreSQL and Redis containers, in-memory file storage, a movable
 * clock (starts 2026-10-01 10:00 Tashkent) and the minute flush off, so tests call it themselves.
 */
@IntegrationTest
@AutoConfigureMockMvc
@Import({RedisTestcontainersConfiguration.class, MediaIntegrationTest.ClockConfig.class})
@TestPropertySource(properties = "educenter.media.progress-flush-enabled=false")
public abstract class MediaIntegrationTest {

    protected static final Instant START = Instant.parse("2026-10-01T05:00:00Z");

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

    @BeforeEach
    void resetClock() {
        clock.set(START);
    }

    protected UUID user(Role role) {
        return testData.user(role);
    }

    protected UUID group(UUID teacherId) {
        return testData.group(teacherId);
    }

    protected void enroll(UUID groupId, UUID studentId, String status) {
        testData.enroll(groupId, studentId, status, LocalDate.of(2026, 9, 1));
    }

    /** Token issued against the current test clock. */
    protected String bearer(UUID userId, Role role) {
        return bearer(userId, role, Set.of());
    }

    protected String bearer(UUID userId, Role role, Set<UUID> children) {
        return "Bearer " + tokens.issueAccessToken(new AuthenticatedUser(userId, role, children));
    }

    protected MockHttpServletRequestBuilder upload(String url, String bearer, MockMultipartFile file,
                                                   Map<String, String> params) {
        var request = multipart(url).file(file);
        params.forEach(request::param);
        return request.header(HttpHeaders.AUTHORIZATION, bearer);
    }

    protected MockHttpServletRequestBuilder postJson(String url, String bearer, Object body) throws Exception {
        return post(url).header(HttpHeaders.AUTHORIZATION, bearer).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body));
    }

    protected MockHttpServletRequestBuilder putJson(String url, String bearer, Object body) throws Exception {
        return put(url).header(HttpHeaders.AUTHORIZATION, bearer).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body));
    }

    protected JsonNode data(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    protected UUID id(MvcResult result) throws Exception {
        return UUID.fromString(data(result).get("id").asText());
    }


    @TestConfiguration(proxyBeanMethods = false)
    static class ClockConfig {

        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock(START);
        }
    }
}

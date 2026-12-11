package uz.educenter.learning.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.JwtTokenService;
import uz.educenter.common.security.Role;
import uz.educenter.common.test.TestData;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * Creates users, groups and enrollments in the database and builds requests.
 */
public final class LearningTestSupport {

    /** Seeded by V2: the 5-point scheme. */
    private static final UUID FIVE_SCALE_SCHEME = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtTokenService tokens;
    private final TestData testData;

    public LearningTestSupport(MockMvc mockMvc, ObjectMapper objectMapper, JwtTokenService tokens,
                               TestData testData) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.tokens = tokens;
        this.testData = testData;
    }

    public UUID user(Role role) {
        return testData.user(role);
    }

    /** A FIVE_SCALE group with weights ASSIGNMENT 40, EXAM 40, QUIZ 20. */
    public UUID group(UUID teacherId) {
        return testData.group(teacherId, FIVE_SCALE_SCHEME, "{\"ASSIGNMENT\": 40, \"EXAM\": 40, \"QUIZ\": 20}",
                new BigDecimal("500000.00"));
    }

    public void enroll(UUID groupId, UUID studentId, String status) {
        testData.enroll(groupId, studentId, status, LocalDate.of(2026, 9, 1));
    }

    public String bearer(UUID userId, Role role) {
        return bearer(userId, role, Set.of());
    }

    public String bearer(UUID userId, Role role, Set<UUID> children) {
        return "Bearer " + tokens.issueAccessToken(new AuthenticatedUser(userId, role, children));
    }

    public MockHttpServletRequestBuilder postJson(String url, String bearer, Object body) throws Exception {
        return post(url).header(HttpHeaders.AUTHORIZATION, bearer).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body));
    }

    public MockHttpServletRequestBuilder putJson(String url, String bearer, Object body) throws Exception {
        return put(url).header(HttpHeaders.AUTHORIZATION, bearer).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body));
    }

    public JsonNode data(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    public UUID id(MvcResult result) throws Exception {
        return UUID.fromString(data(result).get("id").asText());
    }

    public Map<String, Object> assignment(String type, Instant deadline) {
        return Map.of("title", type + " task", "description", "Do it", "type", type,
                "deadline", deadline.toString(), "maxScore", 20);
    }

    public MockMvc mockMvc() {
        return mockMvc;
    }
}

package uz.educenter.learning.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import uz.educenter.common.security.JwtTokenService;
import uz.educenter.common.test.IntegrationTest;
import uz.educenter.common.test.TestData;

/**
 * Base for learning integration tests. The quiz scheduler is off; tests call the service directly.
 */
@IntegrationTest
@AutoConfigureMockMvc
public abstract class LearningIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;
    @Autowired
    private JwtTokenService tokens;
    @Autowired
    private TestData testData;

    protected LearningTestSupport support;

    @BeforeEach
    void setUpSupport() {
        support = new LearningTestSupport(mockMvc, objectMapper, tokens, testData);
    }
}

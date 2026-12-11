package uz.educenter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import uz.educenter.common.test.IntegrationTest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The whole application starts on an empty database: every Flyway migration runs, Hibernate validates every
 * entity against the schema, and the OpenAPI groups the frontend uses exist.
 */
@IntegrationTest
@AutoConfigureMockMvc
class EduCenterApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoadsAndServesOpenApiGroups() throws Exception {
        for (String group : new String[]{"auth", "academic", "learning", "media", "billing", "insight",
                "notification", "info"}) {
            mockMvc.perform(get("/v3/api-docs/" + group)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths").isNotEmpty());
        }
    }

    @Test
    void apiNeedsAToken() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownEndpointIsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/no-such-endpoint").with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void timeAndWeatherArePublicAndFallBackWhenServersAreDown() throws Exception {
        mockMvc.perform(get("/api/v1/time")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.zone").value("Asia/Tashkent"))
                .andExpect(jsonPath("$.data.source").value("SYSTEM"));
        mockMvc.perform(get("/api/v1/weather")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.city").value("Toshkent"))
                .andExpect(jsonPath("$.data.available").value(false));
    }
}

package uz.educenter.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * One OpenAPI document with a JWT "Authorize" button, split into one group per module
 * ({@code /v3/api-docs/auth}, {@code /v3/api-docs/academic}, ...). The frontend generates its typed clients
 * from these groups ({@code npm run api:generate}).
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    public static final String BEARER_SCHEME = "bearerAuth";
    private static final String BASE_PACKAGE = "uz.educenter.";

    @Bean
    public OpenAPI eduCenterOpenApi() {
        return new OpenAPI()
                .info(new Info().title("EDU_Center API").version("v1")
                        .description("O'quv markazini boshqarish platformasi (monolit)"))
                .addServersItem(new Server().url("/"))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }

    @Bean
    public GroupedOpenApi authApi() {
        return group("auth");
    }

    @Bean
    public GroupedOpenApi academicApi() {
        return group("academic");
    }

    @Bean
    public GroupedOpenApi learningApi() {
        return group("learning");
    }

    @Bean
    public GroupedOpenApi mediaApi() {
        return group("media");
    }

    @Bean
    public GroupedOpenApi billingApi() {
        return group("billing");
    }

    @Bean
    public GroupedOpenApi insightApi() {
        return group("insight");
    }

    @Bean
    public GroupedOpenApi notificationApi() {
        return group("notification");
    }

    @Bean
    public GroupedOpenApi infoApi() {
        return group("info");
    }

    private static GroupedOpenApi group(String module) {
        return GroupedOpenApi.builder().group(module).packagesToScan(BASE_PACKAGE + module).build();
    }
}

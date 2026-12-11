package uz.educenter.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Security settings.
 *
 * @param publicPaths    extra Ant-style paths that need no token (for example {@code /api/v1/auth/login})
 * @param allowedOrigins browser origins allowed by CORS (the React dev server, if it is not proxied)
 */
@ConfigurationProperties(prefix = "educenter.security")
public record SecurityProperties(List<String> publicPaths, List<String> allowedOrigins) {

    public SecurityProperties {
        publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
        allowedOrigins = allowedOrigins == null ? List.of() : List.copyOf(allowedOrigins);
    }
}

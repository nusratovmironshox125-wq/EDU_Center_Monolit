package uz.educenter.common.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import uz.educenter.common.api.ResponseFactory;
import uz.educenter.common.exception.GlobalExceptionHandler;
import uz.educenter.common.web.CorrelationIdFilter;

/**
 * Servlet beans: correlation id filter (put into every log line) and the global exception handler.
 */
@Configuration(proxyBeanMethods = false)
public class WebConfig {

    @Bean
    public FilterRegistrationBean<CorrelationIdFilter> correlationIdFilter() {
        FilterRegistrationBean<CorrelationIdFilter> registration =
                new FilterRegistrationBean<>(new CorrelationIdFilter());
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    @Bean
    public GlobalExceptionHandler globalExceptionHandler(ResponseFactory responseFactory) {
        return new GlobalExceptionHandler(responseFactory);
    }
}

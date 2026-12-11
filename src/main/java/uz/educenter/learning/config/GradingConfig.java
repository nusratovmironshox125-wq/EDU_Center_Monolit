package uz.educenter.learning.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import uz.educenter.learning.grading.domain.CefrScheme;
import uz.educenter.learning.grading.domain.FinalGradeCalculator;
import uz.educenter.learning.grading.domain.FiveScaleScheme;
import uz.educenter.learning.grading.domain.GradingSchemeRegistry;
import uz.educenter.learning.grading.domain.PassFailScheme;
import uz.educenter.learning.grading.domain.Points100Scheme;

import java.util.List;

/**
 * Wires the Spring-free grading domain.
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
@EnableConfigurationProperties(LearningProperties.class)
public class GradingConfig {

    @Bean
    public GradingSchemeRegistry gradingSchemeRegistry() {
        return new GradingSchemeRegistry(List.of(new Points100Scheme(), new FiveScaleScheme(), new CefrScheme(),
                new PassFailScheme()));
    }

    @Bean
    public FinalGradeCalculator finalGradeCalculator() {
        return new FinalGradeCalculator();
    }
}

package uz.educenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * EDU_Center as one Spring Boot application. Each business module (auth, academic, learning, media, billing,
 * insight, notification) is a package; modules talk to each other through Spring events (ADR 0002).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class EduCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduCenterApplication.class, args);
    }
}

package uz.educenter.demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings of the demo data loader ({@code educenter.demo.*}).
 *
 * @param enabled  fill an empty database with demo data on start
 * @param password password of every demo user; nothing is loaded when it is empty
 */
@ConfigurationProperties(prefix = "educenter.demo")
public record DemoProperties(boolean enabled, String password) {
}

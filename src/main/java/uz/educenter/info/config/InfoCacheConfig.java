package uz.educenter.info.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import uz.educenter.info.weather.WeatherProperties;
import uz.educenter.info.weather.dto.WeatherResponse;

/**
 * Redis cache of the weather (one typed JSON entry, {@code cache-ttl}).
 */
@Configuration(proxyBeanMethods = false)
public class InfoCacheConfig {

    public static final String WEATHER = "weather";

    @Bean
    RedisCacheManagerBuilderCustomizer weatherCache(ObjectMapper objectMapper, WeatherProperties properties) {
        return builder -> builder.withCacheConfiguration(WEATHER, RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(properties.cacheTtl())
                .disableCachingNullValues()
                .prefixCacheNameWith("info:")
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                        new Jackson2JsonRedisSerializer<>(objectMapper, WeatherResponse.class))));
    }
}

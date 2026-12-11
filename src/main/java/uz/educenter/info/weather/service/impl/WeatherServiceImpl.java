package uz.educenter.info.weather.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import uz.educenter.info.config.InfoCacheConfig;
import uz.educenter.info.weather.WeatherProperties;
import uz.educenter.info.weather.dto.WeatherResponse;
import uz.educenter.info.weather.service.WeatherCodes;
import uz.educenter.info.weather.service.WeatherService;
import uz.educenter.info.weather.source.WeatherReading;
import uz.educenter.info.weather.source.WeatherSource;
import uz.educenter.info.weather.source.WeatherSourceException;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Current weather. A good answer is cached ({@code cache-ttl}, Redis or the test's simple cache), so the
 * weather server is asked at most once per period. When the server is unreachable the last known weather is
 * shown; before the first good answer the widget says "Ma'lumot yo'q".
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherServiceImpl implements WeatherService {

    private final WeatherSource source;
    private final WeatherProperties properties;
    private final AtomicReference<WeatherResponse> lastKnown = new AtomicReference<>();

    @Override
    @Cacheable(cacheNames = InfoCacheConfig.WEATHER, key = "'current'", unless = "!#result.available()")
    public WeatherResponse current() {
        try {
            WeatherReading reading = source.current(properties.latitude(), properties.longitude());
            WeatherCodes.Label label = WeatherCodes.of(reading.code());
            WeatherResponse response = new WeatherResponse(properties.city(), true, reading.temperature(),
                    reading.humidity(), reading.windSpeed(), reading.code(), label.description(), label.icon(),
                    reading.observedAt(), source.name());
            lastKnown.set(response);
            return response;
        } catch (WeatherSourceException ex) {
            WeatherResponse previous = lastKnown.get();
            log.warn("{}; showing {}", ex.getMessage(), previous == null ? "no data" : "the last known weather");
            return previous != null ? previous : WeatherResponse.unavailable(properties.city(), source.name());
        }
    }
}

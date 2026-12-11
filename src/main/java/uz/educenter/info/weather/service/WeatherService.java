package uz.educenter.info.weather.service;

import uz.educenter.info.weather.dto.WeatherResponse;

public interface WeatherService {

    /** Current weather of the configured city; cached, with the last known answer as a fallback. */
    WeatherResponse current();
}

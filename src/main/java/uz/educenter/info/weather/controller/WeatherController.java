package uz.educenter.info.weather.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.educenter.common.api.ApiResponse;
import uz.educenter.common.api.ResponseFactory;
import uz.educenter.info.weather.dto.WeatherResponse;
import uz.educenter.info.weather.service.WeatherService;

@RestController
@RequestMapping("/api/v1/weather")
@RequiredArgsConstructor
@Tag(name = "Weather", description = "Current weather for the site header")
public class WeatherController {

    private final WeatherService weatherService;
    private final ResponseFactory responses;

    @GetMapping
    @Operation(summary = "Current weather in Tashkent (Open-Meteo, cached)")
    public ApiResponse<WeatherResponse> current() {
        return responses.ok(weatherService.current());
    }
}

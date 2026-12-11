package uz.educenter.info.time.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.educenter.common.api.ApiResponse;
import uz.educenter.common.api.ResponseFactory;
import uz.educenter.info.time.dto.CurrentTimeResponse;
import uz.educenter.info.time.service.TimeService;

@RestController
@RequestMapping("/api/v1/time")
@RequiredArgsConstructor
@Tag(name = "Time", description = "Uzbekistan time for the site clock")
public class TimeController {

    private final TimeService timeService;
    private final ResponseFactory responses;

    @GetMapping
    @Operation(summary = "Current Uzbekistan time (from an external time server, the system clock as a fallback)")
    public ApiResponse<CurrentTimeResponse> now() {
        return responses.ok(timeService.now());
    }
}

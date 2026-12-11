package uz.educenter.academic.lesson.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uz.educenter.academic.lesson.dto.LessonRequest;
import uz.educenter.academic.lesson.dto.LessonResponse;
import uz.educenter.academic.lesson.service.LessonService;
import uz.educenter.common.api.PageResponse;
import uz.educenter.common.api.ResponseFactory;

import java.time.LocalDate;
import java.util.UUID;

@Tag(name = "Lessons")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessons;
    private final ResponseFactory responses;

    @Operation(summary = "Lessons of a group (filters: from, to)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "403", description = "Not your group")})
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @GetMapping("/groups/{groupId}/lessons")
    public uz.educenter.common.api.ApiResponse<PageResponse<LessonResponse>> list(
            @PathVariable UUID groupId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @ParameterObject @PageableDefault(sort = "lessonDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return responses.ok(PageResponse.from(lessons.list(groupId, from, to, pageable)));
    }

    @Operation(summary = "Add a lesson")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "403", description = "Not your group")})
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @PostMapping("/groups/{groupId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public uz.educenter.common.api.ApiResponse<LessonResponse> create(@PathVariable UUID groupId,
                                                                      @Valid @RequestBody LessonRequest request) {
        return responses.ok(lessons.create(groupId, request));
    }

    @Operation(summary = "Edit a lesson")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "403", description = "Not your group")})
    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/lessons/{id}")
    public uz.educenter.common.api.ApiResponse<LessonResponse> update(@PathVariable UUID id,
                                                                      @Valid @RequestBody LessonRequest request) {
        return responses.ok(lessons.update(id, request));
    }
}

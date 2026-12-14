package edu.sunbaby.sms.student.controller;

import edu.sunbaby.sms.student.dto.academic.AcademicLevelDto;
import edu.sunbaby.sms.student.dto.academic.CreateAcademicLevelRequest;
import edu.sunbaby.sms.student.dto.common.ApiResponse;
import edu.sunbaby.sms.student.service.AcademicLevelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/academic-levels")
public class AcademicLevelController {

    private final AcademicLevelService service;

    public AcademicLevelController(AcademicLevelService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<AcademicLevelDto>> listActive() {
        return ApiResponse.ok(service.listActive());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AcademicLevelDto> create(@Valid @RequestBody CreateAcademicLevelRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    @PutMapping("/{levelId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AcademicLevelDto> update(
            @PathVariable String levelId,
            @Valid @RequestBody CreateAcademicLevelRequest req) {
        return ApiResponse.ok(service.update(levelId, req));
    }
}

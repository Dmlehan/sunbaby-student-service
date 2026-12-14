package edu.sunbaby.sms.student.controller;

import edu.sunbaby.sms.student.dto.academic.ClassBatchDto;
import edu.sunbaby.sms.student.dto.academic.CreateBatchRequest;
import edu.sunbaby.sms.student.dto.common.ApiResponse;
import edu.sunbaby.sms.student.dto.student.StudentDto;
import edu.sunbaby.sms.student.entity.BatchStatus;
import edu.sunbaby.sms.student.service.ClassBatchService;
import edu.sunbaby.sms.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/batches")
public class ClassBatchController {

    private final ClassBatchService batchService;
    private final StudentService studentService;

    public ClassBatchController(ClassBatchService batchService, StudentService studentService) {
        this.batchService = batchService;
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<ClassBatchDto>> list(
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) String levelId,
            @RequestParam(required = false) String teacherUserId,
            @RequestParam(required = false) BatchStatus status) {
        return ApiResponse.ok(batchService.search(academicYear, levelId, teacherUserId, status));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ClassBatchDto> create(@Valid @RequestBody CreateBatchRequest req) {
        return ApiResponse.ok(batchService.create(req));
    }

    @PutMapping("/{batchId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ClassBatchDto> update(
            @PathVariable String batchId,
            @Valid @RequestBody CreateBatchRequest req) {
        return ApiResponse.ok(batchService.update(batchId, req));
    }

    @GetMapping("/{batchId}/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<StudentDto>> getStudents(@PathVariable String batchId) {
        return ApiResponse.ok(studentService.getBatchStudents(batchId));
    }
}

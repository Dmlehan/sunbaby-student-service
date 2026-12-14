package edu.sunbaby.sms.student.controller;

import edu.sunbaby.sms.student.dto.common.ApiResponse;
import edu.sunbaby.sms.student.dto.common.PageResponse;
import edu.sunbaby.sms.student.dto.student.*;
import edu.sunbaby.sms.student.entity.StudentStatus;
import edu.sunbaby.sms.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<PageResponse<StudentDto>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String batchId,
            @RequestParam(required = false) String levelId,
            @RequestParam(required = false) StudentStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(studentService.search(query, batchId, levelId, status, pageable));
    }

    @GetMapping("/{studentId}")
    @PreAuthorize("@studentAccessGuard.canAccessStudent(authentication, #studentId)")
    public ApiResponse<StudentDto> getById(@PathVariable String studentId) {
        return ApiResponse.ok(studentService.getById(studentId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StudentDto> register(@Valid @RequestBody CreateStudentRequest req) {
        return ApiResponse.ok(studentService.register(req));
    }

    @PutMapping("/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StudentDto> update(
            @PathVariable String studentId,
            @Valid @RequestBody UpdateStudentRequest req) {
        return ApiResponse.ok(studentService.update(studentId, req));
    }

    @PatchMapping("/{studentId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StudentDto> updateStatus(
            @PathVariable String studentId,
            @Valid @RequestBody UpdateStudentStatusRequest req) {
        return ApiResponse.ok(studentService.updateStatus(studentId, req.status()));
    }

    @PostMapping("/{studentId}/guardians")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StudentDto> addGuardian(
            @PathVariable String studentId,
            @Valid @RequestBody CreateGuardianRequest req) {
        return ApiResponse.ok(studentService.addGuardian(studentId, req));
    }
}

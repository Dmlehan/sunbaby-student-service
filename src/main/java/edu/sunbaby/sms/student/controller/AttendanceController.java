package edu.sunbaby.sms.student.controller;

import edu.sunbaby.sms.student.dto.attendance.AttendanceSessionDto;
import edu.sunbaby.sms.student.dto.attendance.MarkAttendanceRequest;
import edu.sunbaby.sms.student.dto.attendance.StudentAttendanceSummaryDto;
import edu.sunbaby.sms.student.dto.common.ApiResponse;
import edu.sunbaby.sms.student.security.UserPrincipal;
import edu.sunbaby.sms.student.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<AttendanceSessionDto> markSession(
            @Valid @RequestBody MarkAttendanceRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok(attendanceService.markSession(req, principal.userId()));
    }

    @PutMapping("/sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<AttendanceSessionDto> updateSession(
            @PathVariable String sessionId,
            @Valid @RequestBody MarkAttendanceRequest req) {
        return ApiResponse.ok(attendanceService.updateSession(sessionId, req));
    }

    @GetMapping("/batches/{batchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<AttendanceSessionDto>> getBatchAttendance(
            @PathVariable String batchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.ok(attendanceService.getBatchAttendance(batchId, from, to));
    }

    @GetMapping("/students/{studentId}/summary")
    @PreAuthorize("@studentAccessGuard.canAccessStudent(authentication, #studentId)")
    public ApiResponse<StudentAttendanceSummaryDto> getStudentSummary(
            @PathVariable String studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.ok(attendanceService.getStudentSummary(studentId, from, to));
    }
}

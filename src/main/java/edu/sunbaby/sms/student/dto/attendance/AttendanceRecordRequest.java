package edu.sunbaby.sms.student.dto.attendance;

import edu.sunbaby.sms.student.entity.AttendanceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AttendanceRecordRequest(
        @NotBlank String studentId,
        @NotNull AttendanceStatus status,
        @Size(max = 255) String remarks
) {}

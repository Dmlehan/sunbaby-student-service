package edu.sunbaby.sms.student.dto.attendance;

import edu.sunbaby.sms.student.entity.AttendanceStatus;
import java.time.Instant;

public record AttendanceRecordDto(
        String id,
        String studentId,
        String studentCode,
        String studentName,
        AttendanceStatus status,
        String remarks,
        Instant markedAt
) {}

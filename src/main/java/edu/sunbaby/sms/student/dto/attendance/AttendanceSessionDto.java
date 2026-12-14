package edu.sunbaby.sms.student.dto.attendance;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record AttendanceSessionDto(
        String id,
        String batchId,
        String batchCode,
        LocalDate sessionDate,
        String topic,
        String markedByUserId,
        Instant createdAt,
        List<AttendanceRecordDto> records
) {}

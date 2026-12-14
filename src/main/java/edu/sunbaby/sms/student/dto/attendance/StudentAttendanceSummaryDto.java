package edu.sunbaby.sms.student.dto.attendance;

import edu.sunbaby.sms.student.entity.AttendanceStatus;
import java.time.LocalDate;
import java.util.List;

public record StudentAttendanceSummaryDto(
        String studentId,
        String studentCode,
        String studentName,
        long totalSessions,
        long presentCount,
        long lateCount,
        long absentCount,
        long excusedCount,
        double attendancePercentage,
        List<SessionEntry> history
) {
    public record SessionEntry(
            String sessionId,
            LocalDate sessionDate,
            String topic,
            AttendanceStatus status,
            String remarks
    ) {}
}

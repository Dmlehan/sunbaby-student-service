package edu.sunbaby.sms.student.dto.academic;

import edu.sunbaby.sms.student.entity.BatchStatus;

public record ClassBatchDto(
        String id,
        String batchCode,
        String name,
        String scheduleSummary,
        int academicYear,
        int maxCapacity,
        BatchStatus status,
        String levelId,
        String levelCode,
        String levelName,
        String teacherUserId,
        String teacherName
) {}

package edu.sunbaby.sms.student.dto.internal;

import java.util.List;

public record InternalBatchRosterDto(
        String batchId,
        String batchCode,
        String batchName,
        String levelId,
        List<InternalStudentDto> students
) {}

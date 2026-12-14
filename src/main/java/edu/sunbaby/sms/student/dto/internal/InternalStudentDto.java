package edu.sunbaby.sms.student.dto.internal;

import edu.sunbaby.sms.student.entity.StudentStatus;

public record InternalStudentDto(
        String id,
        String studentCode,
        String fullName,
        String levelId,
        String levelCode,
        String batchId,
        String batchName,
        StudentStatus status
) {}

package edu.sunbaby.sms.student.dto.student;

import edu.sunbaby.sms.student.entity.StudentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStudentStatusRequest(@NotNull StudentStatus status) {}

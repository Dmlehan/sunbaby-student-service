package edu.sunbaby.sms.student.dto.academic;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBatchRequest(
        @NotBlank String levelId,
        String teacherUserId,
        @NotBlank @Size(max = 40) String batchCode,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 150) String scheduleSummary,
        @NotNull @Min(2020) Integer academicYear,
        @Min(1) Integer maxCapacity
) {}

package edu.sunbaby.sms.student.dto.student;

import edu.sunbaby.sms.student.entity.Gender;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateStudentRequest(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotNull Gender gender,
        String address,
        @NotBlank String currentLevelId,
        String currentBatchId,
        @NotNull LocalDate enrollmentDate,
        @Valid CreateGuardianRequest guardian
) {}

package edu.sunbaby.sms.student.dto.student;

import edu.sunbaby.sms.student.entity.Gender;
import edu.sunbaby.sms.student.entity.StudentStatus;
import java.time.LocalDate;
import java.util.List;

public record StudentDto(
        String id,
        String studentCode,
        String userId,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        String address,
        String profilePhotoGcsPath,
        String currentLevelId,
        String currentLevelCode,
        String currentLevelName,
        String currentBatchId,
        String currentBatchCode,
        String currentBatchName,
        LocalDate enrollmentDate,
        StudentStatus status,
        List<GuardianDto> guardians
) {}

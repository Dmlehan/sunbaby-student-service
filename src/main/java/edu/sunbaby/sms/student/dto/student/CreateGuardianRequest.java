package edu.sunbaby.sms.student.dto.student;

import edu.sunbaby.sms.student.entity.GuardianRelationship;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateGuardianRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotNull GuardianRelationship relationship,
        @NotBlank @Size(max = 30) String phone,
        @Email @Size(max = 150) String email,
        String address,
        boolean primaryContact,
        boolean createParentUserAccount,
        String initialParentPassword
) {}

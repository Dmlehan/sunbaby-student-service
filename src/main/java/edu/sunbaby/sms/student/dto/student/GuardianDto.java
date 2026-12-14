package edu.sunbaby.sms.student.dto.student;

import edu.sunbaby.sms.student.entity.GuardianRelationship;

public record GuardianDto(
        String id,
        String userId,
        String fullName,
        GuardianRelationship relationship,
        String phone,
        String email,
        String address,
        boolean primaryContact
) {}

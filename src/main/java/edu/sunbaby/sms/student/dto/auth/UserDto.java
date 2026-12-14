package edu.sunbaby.sms.student.dto.auth;

import edu.sunbaby.sms.student.entity.UserStatus;
import java.time.Instant;
import java.util.List;

public record UserDto(
        String id,
        String email,
        String fullName,
        String phone,
        UserStatus status,
        List<String> roles,
        Instant createdAt
) {}

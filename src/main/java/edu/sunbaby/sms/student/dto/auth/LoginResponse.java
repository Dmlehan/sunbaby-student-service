package edu.sunbaby.sms.student.dto.auth;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        AuthenticatedUserDto user
) {
    public record AuthenticatedUserDto(
            String id,
            String email,
            String fullName,
            List<String> roles,
            List<String> linkedStudentIds
    ) {}
}

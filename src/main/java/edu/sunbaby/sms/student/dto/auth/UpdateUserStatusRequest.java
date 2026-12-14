package edu.sunbaby.sms.student.dto.auth;

import edu.sunbaby.sms.student.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull UserStatus status) {}

package edu.sunbaby.sms.student.controller;

import edu.sunbaby.sms.student.dto.auth.ChangePasswordRequest;
import edu.sunbaby.sms.student.dto.auth.LoginRequest;
import edu.sunbaby.sms.student.dto.auth.LoginResponse;
import edu.sunbaby.sms.student.dto.auth.RefreshRequest;
import edu.sunbaby.sms.student.dto.common.ApiResponse;
import edu.sunbaby.sms.student.security.UserPrincipal;
import edu.sunbaby.sms.student.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        return ApiResponse.ok(authService.refresh(req));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody RefreshRequest req) {
        authService.logout(req);
        return ApiResponse.ok(null);
    }

    @GetMapping("/me")
    public ApiResponse<LoginResponse.AuthenticatedUserDto> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok(authService.me(principal.userId()));
    }

    @PutMapping("/change-password")
    public ApiResponse<Void> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest req) {
        authService.changePassword(principal.userId(), req);
        return ApiResponse.ok(null);
    }
}

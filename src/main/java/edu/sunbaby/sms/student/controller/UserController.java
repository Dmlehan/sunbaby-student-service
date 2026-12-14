package edu.sunbaby.sms.student.controller;

import edu.sunbaby.sms.student.dto.auth.CreateUserRequest;
import edu.sunbaby.sms.student.dto.auth.UpdateUserStatusRequest;
import edu.sunbaby.sms.student.dto.auth.UserDto;
import edu.sunbaby.sms.student.dto.common.ApiResponse;
import edu.sunbaby.sms.student.dto.common.PageResponse;
import edu.sunbaby.sms.student.entity.RoleName;
import edu.sunbaby.sms.student.entity.UserStatus;
import edu.sunbaby.sms.student.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResponse<UserDto>> list(
            @RequestParam(required = false) RoleName role,
            @RequestParam(required = false) UserStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(userService.searchUsers(role, status, pageable));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserDto> create(@Valid @RequestBody CreateUserRequest req) {
        return ApiResponse.ok(userService.createUser(req));
    }

    @PatchMapping("/{userId}/status")
    public ApiResponse<UserDto> updateStatus(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserStatusRequest req) {
        return ApiResponse.ok(userService.updateStatus(userId, req));
    }
}

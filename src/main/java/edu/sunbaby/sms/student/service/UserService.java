package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.dto.auth.CreateUserRequest;
import edu.sunbaby.sms.student.dto.auth.UpdateUserStatusRequest;
import edu.sunbaby.sms.student.dto.auth.UserDto;
import edu.sunbaby.sms.student.dto.common.PageResponse;
import edu.sunbaby.sms.student.entity.Role;
import edu.sunbaby.sms.student.entity.RoleName;
import edu.sunbaby.sms.student.entity.User;
import edu.sunbaby.sms.student.entity.UserStatus;
import edu.sunbaby.sms.student.exception.ApiException;
import edu.sunbaby.sms.student.repository.RoleRepository;
import edu.sunbaby.sms.student.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> searchUsers(RoleName role, UserStatus status, Pageable pageable) {
        Page<UserDto> page = userRepository.searchUsers(role, status, pageable).map(this::toDto);
        return PageResponse.from(page);
    }

    @Transactional
    public UserDto createUser(CreateUserRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "A user with this email already exists.");
        }
        Set<Role> roles = req.roles().stream()
                .map(rn -> roleRepository.findByName(rn)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "ROLE_NOT_FOUND", "Role not found: " + rn)))
                .collect(Collectors.toSet());

        User user = new User();
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName().trim());
        user.setPhone(req.phone());
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(roles);
        return toDto(userRepository.save(user));
    }

    @Transactional
    public UserDto updateStatus(String userId, UpdateUserStatusRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found."));
        user.setStatus(req.status());
        if (req.status() == UserStatus.ACTIVE) {
            user.setFailedAttempts(0);
            user.setLockedUntil(null);
        }
        return toDto(userRepository.save(user));
    }

    private UserDto toDto(User u) {
        return new UserDto(
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getPhone(),
                u.getStatus(),
                u.getRoles().stream().map(r -> r.getName().name()).sorted().toList(),
                u.getCreatedAt()
        );
    }
}

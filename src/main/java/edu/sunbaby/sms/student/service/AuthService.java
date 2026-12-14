package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.config.JwtProperties;
import edu.sunbaby.sms.student.dto.auth.ChangePasswordRequest;
import edu.sunbaby.sms.student.dto.auth.LoginRequest;
import edu.sunbaby.sms.student.dto.auth.LoginResponse;
import edu.sunbaby.sms.student.dto.auth.RefreshRequest;
import edu.sunbaby.sms.student.entity.RefreshToken;
import edu.sunbaby.sms.student.entity.User;
import edu.sunbaby.sms.student.entity.UserStatus;
import edu.sunbaby.sms.student.exception.ApiException;
import edu.sunbaby.sms.student.repository.RefreshTokenRepository;
import edu.sunbaby.sms.student.repository.StudentGuardianRepository;
import edu.sunbaby.sms.student.repository.StudentRepository;
import edu.sunbaby.sms.student.repository.UserRepository;
import edu.sunbaby.sms.student.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@Service
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_SECONDS = 15 * 60;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final StudentRepository studentRepository;
    private final StudentGuardianRepository studentGuardianRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            StudentRepository studentRepository,
            StudentGuardianRepository studentGuardianRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.studentRepository = studentRepository;
        this.studentGuardianRepository = studentGuardianRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password."));

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_INACTIVE", "Account is inactive.");
        }
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.LOCKED, "ACCOUNT_LOCKED", "Account is temporarily locked due to failed login attempts.");
        }

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setStatus(UserStatus.LOCKED);
                user.setLockedUntil(Instant.now().plusSeconds(LOCK_DURATION_SECONDS));
                userRepository.save(user);
                throw new ApiException(HttpStatus.LOCKED, "ACCOUNT_LOCKED", "Account locked for 15 minutes after 5 failed attempts.");
            }
            userRepository.save(user);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password.");
        }

        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        if (user.getStatus() == UserStatus.LOCKED) {
            user.setStatus(UserStatus.ACTIVE);
        }
        userRepository.save(user);

        return issueTokensForUser(user);
    }

    @Transactional
    public LoginResponse refresh(RefreshRequest req) {
        String hash = sha256Hex(req.refreshToken());
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Invalid refresh token."));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "EXPIRED_REFRESH_TOKEN", "Refresh token is revoked or expired.");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        return issueTokensForUser(existing.getUser());
    }

    @Transactional
    public void logout(RefreshRequest req) {
        String hash = sha256Hex(req.refreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Transactional(readOnly = true)
    public LoginResponse.AuthenticatedUserDto me(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found."));
        return toAuthUserDto(user, resolveLinkedStudentIds(user.getId()));
    }

    @Transactional
    public void changePassword(String userId, ChangePasswordRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found."));
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CURRENT_PASSWORD", "Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
    }

    private LoginResponse issueTokensForUser(User user) {
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .sorted()
                .toList();
        List<String> linkedStudentIds = resolveLinkedStudentIds(user.getId());

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), roles, linkedStudentIds);
        String rawRefresh = "rt_" + UUID.randomUUID();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(sha256Hex(rawRefresh));
        refreshToken.setExpiresAt(Instant.now().plusSeconds(jwtProperties.refreshTokenTtlSeconds()));
        refreshTokenRepository.save(refreshToken);

        return new LoginResponse(
                accessToken,
                rawRefresh,
                "Bearer",
                jwtProperties.accessTokenTtlSeconds(),
                toAuthUserDto(user, linkedStudentIds)
        );
    }

    private LoginResponse.AuthenticatedUserDto toAuthUserDto(User user, List<String> linkedStudentIds) {
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .sorted()
                .toList();
        return new LoginResponse.AuthenticatedUserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                roles,
                linkedStudentIds
        );
    }

    private List<String> resolveLinkedStudentIds(String userId) {
        Set<String> ids = new LinkedHashSet<>();
        studentRepository.findByUserId(userId).ifPresent(s -> ids.add(s.getId()));
        ids.addAll(studentGuardianRepository.findLinkedStudentIdsByGuardianUserId(userId));
        return List.copyOf(ids);
    }

    private String sha256Hex(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}

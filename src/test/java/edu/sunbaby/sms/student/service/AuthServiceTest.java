package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.config.JwtProperties;
import edu.sunbaby.sms.student.dto.auth.LoginRequest;
import edu.sunbaby.sms.student.dto.auth.LoginResponse;
import edu.sunbaby.sms.student.dto.auth.RefreshRequest;
import edu.sunbaby.sms.student.entity.*;
import edu.sunbaby.sms.student.exception.ApiException;
import edu.sunbaby.sms.student.repository.RefreshTokenRepository;
import edu.sunbaby.sms.student.repository.StudentGuardianRepository;
import edu.sunbaby.sms.student.repository.StudentRepository;
import edu.sunbaby.sms.student.repository.UserRepository;
import edu.sunbaby.sms.student.security.JwtService;
import edu.sunbaby.sms.student.security.RsaKeyProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private StudentGuardianRepository studentGuardianRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private AuthService authService;
    private User activeUser;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties("https://api.sunbaby.edu", 900, 604800, "k1", "", "");
        JwtService jwtService = new JwtService(new RsaKeyProvider(props), props);
        authService = new AuthService(
                userRepository, refreshTokenRepository, studentRepository,
                studentGuardianRepository, passwordEncoder, jwtService, props);

        Role parentRole = new Role();
        parentRole.setName(RoleName.ROLE_PARENT);

        activeUser = new User();
        activeUser.setId("u-1");
        activeUser.setEmail("parent@sunbaby.edu");
        activeUser.setFullName("Nimali Perera");
        activeUser.setPasswordHash(passwordEncoder.encode("Secret123!"));
        activeUser.setStatus(UserStatus.ACTIVE);
        activeUser.setRoles(Set.of(parentRole));
    }

    @Test
    void loginSuccessShouldIssueTokensAndLinkedStudentIds() {
        when(userRepository.findByEmailIgnoreCase("parent@sunbaby.edu")).thenReturn(Optional.of(activeUser));
        when(studentRepository.findByUserId("u-1")).thenReturn(Optional.empty());
        when(studentGuardianRepository.findLinkedStudentIdsByGuardianUserId("u-1")).thenReturn(List.of("st-1"));
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LoginResponse res = authService.login(new LoginRequest("parent@sunbaby.edu", "Secret123!"));

        assertThat(res.accessToken()).isNotBlank();
        assertThat(res.refreshToken()).startsWith("rt_");
        assertThat(res.user().linkedStudentIds()).containsExactly("st-1");
        verify(userRepository).save(activeUser);
    }

    @Test
    void shouldLockAccountOnFifthFailedAttempt() {
        activeUser.setFailedAttempts(4);
        when(userRepository.findByEmailIgnoreCase("parent@sunbaby.edu")).thenReturn(Optional.of(activeUser));

        assertThatThrownBy(() -> authService.login(new LoginRequest("parent@sunbaby.edu", "WrongPass")))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getStatus()).isEqualTo(HttpStatus.LOCKED));

        assertThat(activeUser.getStatus()).isEqualTo(UserStatus.LOCKED);
        assertThat(activeUser.getLockedUntil()).isAfter(Instant.now());
    }

    @Test
    void refreshShouldRejectRevokedToken() {
        RefreshToken revoked = new RefreshToken();
        revoked.setUser(activeUser);
        revoked.setRevoked(true);
        revoked.setExpiresAt(Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.findByTokenHash(any())).thenReturn(Optional.of(revoked));

        assertThatThrownBy(() -> authService.refresh(new RefreshRequest("rt_revoked")))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }
}

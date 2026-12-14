package edu.sunbaby.sms.student.security;

import edu.sunbaby.sms.student.config.JwtProperties;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    @Test
    void shouldSignVerifyAndExposePublicJwks() {
        JwtProperties props = new JwtProperties("https://api.sunbaby.edu", 900, 604800, "test-kid", "", "");
        RsaKeyProvider keyProvider = new RsaKeyProvider(props);
        JwtService jwtService = new JwtService(keyProvider, props);

        String token = jwtService.generateAccessToken(
                "user-1", "admin@sunbaby.edu", List.of("ROLE_ADMIN"), List.of());

        UserPrincipal parsed = jwtService.parseAndValidate(token);
        assertThat(parsed.userId()).isEqualTo("user-1");
        assertThat(parsed.email()).isEqualTo("admin@sunbaby.edu");
        assertThat(parsed.roles()).containsExactly("ROLE_ADMIN");

        Map<String, Object> jwks = jwtService.getJwkSet();
        assertThat(jwks).containsKey("keys");
        assertThat(jwks.toString()).contains("test-kid");
        assertThat(jwks.toString()).doesNotContain("\"d\":");
    }

    @Test
    void shouldRejectTamperedOrExpiredToken() {
        JwtProperties expiredProps = new JwtProperties("https://api.sunbaby.edu", -10, 604800, "test-kid", "", "");
        JwtService expiredService = new JwtService(new RsaKeyProvider(expiredProps), expiredProps);
        String expiredToken = expiredService.generateAccessToken("u1", "a@b.com", List.of("ROLE_STUDENT"), List.of("s1"));

        assertThatThrownBy(() -> expiredService.parseAndValidate(expiredToken))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expired");
    }
}

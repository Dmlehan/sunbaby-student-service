package edu.sunbaby.sms.student.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sunbaby.jwt")
public record JwtProperties(
        String issuer,
        long accessTokenTtlSeconds,
        long refreshTokenTtlSeconds,
        String keyId,
        String privateKeyPem,
        String publicKeyPem
) {}

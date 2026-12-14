package edu.sunbaby.sms.student.security;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import edu.sunbaby.sms.student.config.JwtProperties;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {

    private final RsaKeyProvider keyProvider;
    private final JwtProperties props;

    public JwtService(RsaKeyProvider keyProvider, JwtProperties props) {
        this.keyProvider = keyProvider;
        this.props = props;
    }

    public String generateAccessToken(String userId, String email, List<String> roles, List<String> linkedStudentIds) {
        try {
            Instant now = Instant.now();
            Instant exp = now.plusSeconds(props.accessTokenTtlSeconds());
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(userId)
                    .issuer(props.issuer())
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(exp))
                    .jwtID(UUID.randomUUID().toString())
                    .claim("email", email)
                    .claim("roles", roles)
                    .claim("studentIds", linkedStudentIds)
                    .build();

            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                    .keyID(keyProvider.getRsaKey().getKeyID())
                    .type(JOSEObjectType.JWT)
                    .build();

            SignedJWT jwt = new SignedJWT(header, claims);
            jwt.sign(new RSASSASigner(keyProvider.getRsaKey().toRSAPrivateKey()));
            return jwt.serialize();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to sign JWT", ex);
        }
    }

    public UserPrincipal parseAndValidate(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!jwt.verify(new RSASSAVerifier(keyProvider.getRsaKey().toRSAPublicKey()))) {
                throw new IllegalArgumentException("Invalid JWT signature");
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            if (claims.getExpirationTime() == null || claims.getExpirationTime().before(new Date())) {
                throw new IllegalArgumentException("JWT expired");
            }
            String userId = claims.getSubject();
            String email = claims.getStringClaim("email");
            List<String> roles = claims.getStringListClaim("roles");
            List<String> studentIds = claims.getStringListClaim("studentIds");
            return new UserPrincipal(
                    userId,
                    email,
                    roles != null ? roles : List.of(),
                    studentIds != null ? studentIds : List.of()
            );
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid JWT token", ex);
        }
    }

    public Map<String, Object> getJwkSet() {
        return new JWKSet(keyProvider.getRsaKey().toPublicJWK()).toJSONObject();
    }
}

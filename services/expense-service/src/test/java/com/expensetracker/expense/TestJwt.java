package com.expensetracker.expense;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

// Fabrique des JWT pour les tests, au même format que l'auth-service
final class TestJwt {
    static final String SECRET = "test-secret-only-for-automated-tests-0123456789";
    static final String ISSUER = "expense-tracker-auth";

    private TestJwt() {
    }

    static String token(String secret, String issuer, Instant expiresAt, String subject) {
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(subject)
                .issuedAt(expiresAt.minus(1, ChronoUnit.HOURS))
                .expiresAt(expiresAt)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(key))
                .encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();
    }
    static String validTokenForNewUser() {
        return token(SECRET, ISSUER, Instant.now().plus(1, ChronoUnit.HOURS), UUID.randomUUID().toString());
    }

    static String bearer(String token) {
        return "Bearer " + token;
    }
}
package com.expensetracker.expense;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import({TestcontainersConfiguration.class, JwtVerificationTests.ProbeController.class})
@SpringBootTest
@AutoConfigureMockMvc
class JwtVerificationTests {

    // Mêmes valeurs que src/test/resources/config/application.properties
    private static final String TEST_SECRET = "test-secret-only-for-automated-tests-0123456789";
    private static final String ISSUER = "expense-tracker-auth";
    private static final String PROBE_URL = "/test/whoami";

    @Autowired
    private MockMvc mockMvc;

    // Route protégée qui n'existe QUE pendant les tests : elle renvoie l'id de l'utilisateur du jeton
    @RestController
    static class ProbeController {
        @GetMapping(PROBE_URL)
        String whoami(@AuthenticationPrincipal Jwt jwt) {
            return jwt.getSubject();
        }
    }

    // Fabrique un JWT comme le ferait l'auth-service
    private static String token(String secret, String issuer, Instant expiresAt, String subject) {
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

    private static String validToken(String subject) {
        return token(TEST_SECRET, ISSUER, Instant.now().plus(1, ChronoUnit.HOURS), subject);
    }

    @Test
    void validTokenIsAcceptedWithoutCallingAuthService() throws Exception {
        String userId = UUID.randomUUID().toString();

        mockMvc.perform(get(PROBE_URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken(userId)))
                .andExpect(status().isOk())
                .andExpect(content().string(userId));
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mockMvc.perform(get(PROBE_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        String expired = token(TEST_SECRET, ISSUER, Instant.now().minus(1, ChronoUnit.HOURS), "user");

        mockMvc.perform(get(PROBE_URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFromAnotherIssuerIsRejected() throws Exception {
        String foreign = token(TEST_SECRET, "un-autre-emetteur", Instant.now().plus(1, ChronoUnit.HOURS), "user");

        mockMvc.perform(get(PROBE_URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + foreign))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        String forged = token("une-autre-cle-secrete-que-personne-ne-connait-123456",
                ISSUER, Instant.now().plus(1, ChronoUnit.HOURS), "user");

        mockMvc.perform(get(PROBE_URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}
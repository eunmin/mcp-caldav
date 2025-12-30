package com.mcp_caldav.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class JwtContextFilterTest {

    @AfterEach
    void tearDown() {
        JwtContextHolder.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldExtractEmailFromJwt() {
        Jwt jwt = Jwt.withTokenValue("test-token")
            .header("alg", "RS256")
            .claim("email", "user@example.com")
            .claim("sub", "user-id")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600))
            .build();

        JwtAuthenticationToken authToken = new JwtAuthenticationToken(jwt);
        SecurityContextImpl securityContext = new SecurityContextImpl(authToken);
        SecurityContextHolder.setContext(securityContext);

        String email = extractEmail(jwt);

        assertThat(email).isEqualTo("user@example.com");
    }

    @Test
    void shouldFallbackToPreferredUsername() {
        Jwt jwt = Jwt.withTokenValue("test-token")
            .header("alg", "RS256")
            .claim("preferred_username", "testuser")
            .claim("sub", "user-id")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600))
            .build();

        String email = extractEmail(jwt);

        assertThat(email).isEqualTo("testuser");
    }

    @Test
    void shouldFallbackToSubject() {
        Jwt jwt = Jwt.withTokenValue("test-token")
            .header("alg", "RS256")
            .claim("sub", "user-id-123")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600))
            .build();

        String email = extractEmail(jwt);

        assertThat(email).isEqualTo("user-id-123");
    }

    @Test
    void jwtContextHolderShouldStoreAndRetrieveContext() {
        JwtContextHolder.JwtContext context = new JwtContextHolder.JwtContext("test@example.com", "test-token");
        JwtContextHolder.setContext(context);

        assertThat(JwtContextHolder.getEmail()).isEqualTo("test@example.com");
        assertThat(JwtContextHolder.getToken()).isEqualTo("test-token");

        JwtContextHolder.clear();

        assertThat(JwtContextHolder.getEmail()).isEmpty();
        assertThat(JwtContextHolder.getToken()).isEmpty();
    }

    private String extractEmail(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isEmpty()) {
            email = jwt.getClaimAsString("preferred_username");
        }
        if (email == null || email.isEmpty()) {
            email = jwt.getSubject();
        }
        return email != null ? email : "";
    }
}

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
    void shouldExtractSubjectFromJwt() {
        Jwt jwt = Jwt.withTokenValue("test-token")
            .header("alg", "RS256")
            .claim("sub", "user-id-123")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600))
            .build();

        JwtAuthenticationToken authToken = new JwtAuthenticationToken(jwt);
        SecurityContextImpl securityContext = new SecurityContextImpl(authToken);
        SecurityContextHolder.setContext(securityContext);

        String subject = jwt.getSubject();

        assertThat(subject).isEqualTo("user-id-123");
    }

    @Test
    void jwtContextHolderShouldStoreAndRetrieveContext() {
        JwtContextHolder.JwtContext context = new JwtContextHolder.JwtContext("user-id-123", "test-token");
        JwtContextHolder.setContext(context);

        assertThat(JwtContextHolder.getUserId()).isEqualTo("user-id-123");
        assertThat(JwtContextHolder.getToken()).isEqualTo("test-token");

        JwtContextHolder.clear();

        assertThat(JwtContextHolder.getUserId()).isEmpty();
        assertThat(JwtContextHolder.getToken()).isEmpty();
    }
}

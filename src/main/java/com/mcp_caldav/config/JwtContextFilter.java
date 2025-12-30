package com.mcp_caldav.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtContextFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtContextFilter.class);

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                Jwt jwt = jwtAuth.getToken();
                String email = jwt.getClaimAsString("email");
                String preferredUsername = jwt.getClaimAsString("preferred_username");
                String subject = jwt.getSubject();
                String tokenValue = jwt.getTokenValue();

                log.debug("JWT Claims - email: {}, preferred_username: {}, subject: {}",
                    email, preferredUsername, subject);

                if (email == null || email.isEmpty()) {
                    email = preferredUsername;
                }
                if (email == null || email.isEmpty()) {
                    email = subject;
                }

                log.debug("Final email/username for CalDAV: {}", email);

                JwtContextHolder.JwtContext jwtContext = new JwtContextHolder.JwtContext(
                    email != null ? email : "",
                    tokenValue != null ? tokenValue : ""
                );
                JwtContextHolder.setContext(jwtContext);
            } else if (authentication != null) {
                log.warn("Authentication is not JwtAuthenticationToken: {}", authentication.getClass().getSimpleName());
            } else {
                log.debug("No authentication found");
            }

            filterChain.doFilter(request, response);
        } finally {
            JwtContextHolder.clear();
        }
    }
}

package com.mcp_caldav.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OAuth401ResponseFilter extends OncePerRequestFilter {

    private final OAuthProperties oAuthProperties;

    public OAuth401ResponseFilter(OAuthProperties oAuthProperties) {
        this.oAuthProperties = oAuthProperties;
    }

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        filterChain.doFilter(request, response);

        if (response.getStatus() == HttpServletResponse.SC_UNAUTHORIZED) {
            String resourceUri = oAuthProperties.resourceUri();
            String resourceMetadataUrl;
            if (resourceUri.endsWith("/mcp")) {
                resourceMetadataUrl = resourceUri.substring(0, resourceUri.length() - 4)
                    + "/.well-known/oauth-protected-resource";
            } else {
                resourceMetadataUrl = resourceUri + "/.well-known/oauth-protected-resource";
            }

            String wwwAuth = String.format("Bearer resource_metadata=\"%s\"", resourceMetadataUrl);
            response.setHeader("WWW-Authenticate", wwwAuth);
        }
    }
}

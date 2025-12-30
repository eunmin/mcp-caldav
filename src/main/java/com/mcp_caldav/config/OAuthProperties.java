package com.mcp_caldav.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "oauth2")
public record OAuthProperties(
    String issuerUri,
    String resourceUri
) {
}

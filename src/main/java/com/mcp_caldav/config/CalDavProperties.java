package com.mcp_caldav.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "caldav")
public record CalDavProperties(
    String url,
    String username
) {
}

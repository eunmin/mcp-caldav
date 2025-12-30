package com.mcp_caldav.config;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ProtectedResourceMetadataController {

    private final OAuthProperties oAuthProperties;

    public ProtectedResourceMetadataController(OAuthProperties oAuthProperties) {
        this.oAuthProperties = oAuthProperties;
    }

    @GetMapping(value = "/.well-known/oauth-protected-resource", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> getProtectedResourceMetadata() {
        return Map.of(
            "resource", oAuthProperties.resourceUri(),
            "authorization_servers", List.of(oAuthProperties.issuerUri()),
            "scopes_supported", List.of("openid", "email", "profile"),
            "bearer_methods_supported", List.of("header"),
            "resource_name", "FastCal MCP Server",
            "resource_documentation", "https://github.com/eunmin/mcp-caldav"
        );
    }
}

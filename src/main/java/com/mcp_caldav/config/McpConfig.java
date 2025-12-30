package com.mcp_caldav.config;

import com.mcp_caldav.mcp.CalDavTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({CalDavProperties.class, OAuthProperties.class})
public class McpConfig {

    @Bean
    ToolCallbackProvider calDavToolCallbackProvider(CalDavTools calDavTools) {
        return MethodToolCallbackProvider.builder()
            .toolObjects(calDavTools)
            .build();
    }
}

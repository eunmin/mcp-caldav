package com.mcp_caldav.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void wellKnownEndpoint_shouldBeAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/.well-known/oauth-protected-resource"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.resource").exists())
            .andExpect(jsonPath("$.authorization_servers").isArray());
    }

    @Test
    void mcpEndpoint_shouldReturn401WithoutAuth() throws Exception {
        mockMvc.perform(post("/mcp"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().exists("WWW-Authenticate"));
    }

    @Test
    void mcpEndpoint_shouldIncludeResourceMetadataInWwwAuthenticate() throws Exception {
        mockMvc.perform(post("/mcp"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.containsString("Bearer")))
            .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.containsString("resource_metadata")));
    }
}

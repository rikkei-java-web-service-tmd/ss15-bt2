package com.example.globalconnect_security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GlobalConnectSecurityApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void authEndpointsArePublicAndDoNotRequireCsrfToken() throws Exception {
        mockMvc.perform(post("/api/auth/register"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isNotFound());
    }

    @Test
    void otherApiEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedApiRequestsReachApplicationLayer() throws Exception {
        mockMvc.perform(get("/api/customers")
                        .with(SecurityMockMvcRequestPostProcessors.user("mobile-user")))
                .andExpect(status().isNotFound());
    }

    @Test
    void csrfProtectionStillAppliesOutsideApiRoutes() throws Exception {
        mockMvc.perform(post("/web/form"))
                .andExpect(status().isForbidden());
    }
}

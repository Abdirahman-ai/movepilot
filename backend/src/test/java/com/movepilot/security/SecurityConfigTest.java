
package com.movepilot.security;

import com.movepilot.controller.AuthController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    private static final String EMAIL =
            "test-admin@example.com";

    private static final String PASSWORD =
            "TestOnlyPassword123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AdminUserDetailsService adminUserDetailsService;

    @BeforeEach
    void setUp() {
        when(adminUserDetailsService.loadUserByUsername(EMAIL))
                .thenReturn(
                        User.withUsername(EMAIL)
                                .password(passwordEncoder.encode(PASSWORD))
                                .roles("ADMIN")
                                .build()
                );
    }

    @Test
    void shouldRejectUnauthenticatedAdminAccess()
            throws Exception {

        mockMvc.perform(get("/api/admin/bookings"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUnauthenticatedCurrentUser()
            throws Exception {

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnCsrfToken() throws Exception {

        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.headerName")
                        .value("X-CSRF-TOKEN"));
    }

    @Test
    void shouldLoginWithValidCredentials()
            throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .param("email", EMAIL)
                        .param("password", PASSWORD))
                .andExpect(status().isOk())
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(jsonPath("$.message")
                        .value("Login successful"));
    }

    @Test
    void shouldRejectIncorrectPassword()
            throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .param("email", EMAIL)
                        .param("password", "incorrect-password"))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());
    }

    @Test
    void shouldRejectUnknownAdministrator()
            throws Exception {

        when(adminUserDetailsService
                .loadUserByUsername("unknown@example.com"))
                .thenThrow(new UsernameNotFoundException(
                        "Invalid credentials"
                ));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .param("email", "unknown@example.com")
                        .param("password", PASSWORD))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());
    }

    @Test
    void shouldRejectLoginWithoutCsrfToken()
            throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .param("email", EMAIL)
                        .param("password", PASSWORD))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldMaintainSessionAndLogout()
            throws Exception {

        MockHttpSession session = (MockHttpSession)
                mockMvc.perform(post("/api/auth/login")
                                .with(csrf())
                                .param("email", EMAIL)
                                .param("password", PASSWORD))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getRequest()
                        .getSession(false);

        mockMvc.perform(get("/api/auth/me")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.roles[0]")
                        .value("ROLE_ADMIN"));

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(unauthenticated());

        org.junit.jupiter.api.Assertions
                .assertTrue(session.isInvalid());

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }
}

package com.boom.blog.controllers;

import com.boom.blog.domain.dtos.LoginRequest;
import com.boom.blog.domain.dtos.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerIntegrationTest extends AbstractIntegrationTest {

    private void register(String email, String password) throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .name("Jan Kowalski")
                .email(email)
                .password(password)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    @DisplayName("POST /auth/register creates a USER account and returns a JWT")
    void register_returnsTokenForNewUser() throws Exception {
        register("register-it@example.com", "secret123");
    }

    @Test
    @DisplayName("POST /auth/login returns a JWT for valid credentials")
    void login_returnsTokenForValidCredentials() throws Exception {
        register("login-it@example.com", "secret123");

        LoginRequest login = new LoginRequest("login-it@example.com", "secret123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.email").value("login-it@example.com"));
    }

    @Test
    @DisplayName("POST /auth/login returns 401 for a wrong password")
    void login_returns401ForWrongPassword() throws Exception {
        register("wrong-pass-it@example.com", "secret123");

        LoginRequest login = new LoginRequest("wrong-pass-it@example.com", "not-the-password");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Incorrect username or password"));
    }
}

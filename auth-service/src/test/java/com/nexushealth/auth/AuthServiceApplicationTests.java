package com.nexushealth.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexushealth.auth.model.AuthRequest;
import com.nexushealth.auth.model.User;
import com.nexushealth.auth.repository.UserRepository;
import com.nexushealth.auth.security.JwtUtil;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthServiceApplicationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtUtil jwtUtil;

    @Test
    @Order(1)
    void contextLoads() {
        assertThat(mockMvc).isNotNull();
    }

    @Test
    @Order(2)
    void registerUser_Success() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername("testdoctor");
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("testdoctor"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    @Order(3)
    void registerUser_DuplicateUsername_Fails() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername("testdoctor");
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @Order(4)
    void login_ValidCredentials_ReturnsToken() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername("testdoctor");
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @Order(5)
    void login_InvalidPassword_Fails() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername("testdoctor");
        request.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @Order(6)
    void jwtUtil_GenerateAndValidateToken() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        assertThat(jwtUtil.isTokenValid(token)).isTrue();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("admin");
    }

    @Test
    @Order(7)
    void jwtUtil_InvalidToken_ReturnsFalse() {
        assertThat(jwtUtil.isTokenValid("invalid.token.here")).isFalse();
    }
}


package com.apiwatch.controller;

import com.apiwatch.dto.LoginRequest;
import com.apiwatch.dto.LoginResponse;
import com.apiwatch.dto.RegisterRequest;
import com.apiwatch.entity.User;
import com.apiwatch.exception.EmailAlreadyExistsException;
import com.apiwatch.exception.GlobalExceptionHandler;
import com.apiwatch.exception.InvalidCredentialsException;
import com.apiwatch.security.JwtService;
import com.apiwatch.service.AuthService;
import com.apiwatch.service.GoogleAuthService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private GoogleAuthService googleAuthService;

    @MockitoBean
    private JwtService jwtService;


    // Test 1: Successful registration
    @Test
    void registerUser_ShouldReturnCreated() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Deepika");
        request.setEmail("deepika@test.com");
        request.setPassword("password123");

        User user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);

        when(authService.registerUser(any(RegisterRequest.class)))
                .thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "User registered successfully. User ID: 1"));
    }


    // Test 2: Duplicate email
    @Test
    void registerUser_ShouldReturnConflict() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Deepika");
        request.setEmail("deepika@test.com");
        request.setPassword("password123");

        when(authService.registerUser(any(RegisterRequest.class)))
                .thenThrow(new EmailAlreadyExistsException(
                        "Email already registered"));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isConflict())
                .andExpect(content().string(
                        "Email already registered"));
    }


    // Test 3: Invalid registration input
    @Test
    void registerUser_ShouldReturnBadRequest() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("");
        request.setEmail("invalid-email");
        request.setPassword("123");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        org.hamcrest.Matchers.startsWith(
                                "Validation failed:")));
    }


    // Test 4: Successful login
    @Test
    void loginUser_ShouldReturnSuccess() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("deepika@test.com");
        request.setPassword("password123");

        LoginResponse response = new LoginResponse(
                1L,
                "Deepika",
                "deepika@test.com",
                "USER",
                "Login successful",
                "test.jwt.token"
        );

        when(authService.loginUser(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Deepika"))
                .andExpect(jsonPath("$.email").value("deepika@test.com"))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.token").value("test.jwt.token"));
    }


    // Test 5: Incorrect credentials
    @Test
    void loginUser_ShouldReturnUnauthorized() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("deepika@test.com");
        request.setPassword("wrongpassword");

        when(authService.loginUser(any(LoginRequest.class)))
                .thenThrow(new InvalidCredentialsException(
                        "Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isUnauthorized())
                .andExpect(content().string(
                        "Invalid email or password"));
    }


    // Test 6: Invalid login input
    @Test
    void loginUser_ShouldReturnBadRequest() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("invalid-email");
        request.setPassword("");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        org.hamcrest.Matchers.startsWith(
                                "Validation failed:")));
    }
}

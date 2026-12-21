
package com.apiwatch.controller;

import com.apiwatch.dto.RegisterRequest;
import com.apiwatch.dto.LoginRequest;
import com.apiwatch.dto.LoginResponse;
import com.apiwatch.entity.User;
import com.apiwatch.service.AuthService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(
        name = "Authentication",
        description = "Register new users and authenticate existing users"
)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Register a new user",
            description = "Creates a new API Watch account using name, email and password."
    )
    public ResponseEntity<String> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        User user = authService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully. User ID: " + user.getId());
    }

    @PostMapping("/login")
    @Operation(
            summary = "Login to API Watch",
            description = "Authenticates a registered user and returns a JWT token."
    )
    public ResponseEntity<LoginResponse> loginUser(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.loginUser(request);

        return ResponseEntity.ok(response);
    }
}

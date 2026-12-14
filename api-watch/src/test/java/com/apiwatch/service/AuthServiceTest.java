
package com.apiwatch.service;

import com.apiwatch.dto.RegisterRequest;
import com.apiwatch.dto.LoginRequest;
import com.apiwatch.dto.LoginResponse;
import com.apiwatch.entity.User;
import com.apiwatch.repository.UserRepository;
import com.apiwatch.security.JwtService;
import com.apiwatch.exception.EmailAlreadyExistsException;
import com.apiwatch.exception.InvalidCredentialsException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerUserSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Deepika");
        request.setEmail("deepikat7358@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = authService.registerUser(request);

        assertEquals("Deepika", savedUser.getName());
        assertEquals("deepikat7358@gmail.com", savedUser.getEmail());
        assertEquals("hashedPassword", savedUser.getPasswordHash());

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void registerUserWithExistingEmail() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Deepika");
        request.setEmail("deepikat7358@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail(request.getEmail()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.registerUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginUserSuccessfully() {

        LoginRequest request = new LoginRequest();
        request.setEmail("deepikat7358@gmail.com");
        request.setPassword("password123");

        User user = new User();
        user.setName("Deepika");
        user.setEmail("deepikat7358@gmail.com");
        user.setPasswordHash("hashedPassword");

        when(userRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "hashedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("mock-jwt-token");

        LoginResponse response = authService.loginUser(request);

        assertNotNull(response);
        assertEquals("Deepika", response.getName());
        assertEquals("deepikat7358@gmail.com", response.getEmail());
        assertEquals("mock-jwt-token", response.getToken());

        verify(jwtService).generateToken(user);
    }

    @Test
    void loginUserWithWrongPassword() {

        LoginRequest request = new LoginRequest();
        request.setEmail("deepikat7358@gmail.com");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setEmail("deepikat7358@gmail.com");
        user.setPasswordHash("hashedPassword");

        when(userRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "hashedPassword"))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.loginUser(request)
        );

        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void loginUserWithUnknownEmail() {

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.loginUser(request)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}


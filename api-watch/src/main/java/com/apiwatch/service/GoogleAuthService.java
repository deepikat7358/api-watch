
package com.apiwatch.service;

import com.apiwatch.dto.LoginResponse;
import com.apiwatch.entity.User;
import com.apiwatch.repository.UserRepository;
import com.apiwatch.security.JwtService;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.Base64;

@Service
public class GoogleAuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.google.client-id}")
    private String googleClientId;

    public GoogleAuthService(
            UserRepository userRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse loginWithGoogle(String credential) {

        try {
            GoogleIdTokenVerifier verifier =
                    new GoogleIdTokenVerifier.Builder(
                            new NetHttpTransport(),
                            GsonFactory.getDefaultInstance()
                    )
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(credential);

            if (idToken == null) {
                throw new IllegalArgumentException(
                        "Invalid Google ID token");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new IllegalArgumentException(
                        "Google email is not verified");
            }

            String email = payload.getEmail();
            String name = (String) payload.get("name");

            User user = userRepository.findByEmail(email)
                    .orElseGet(() -> createGoogleUser(name, email));

            String token = jwtService.generateToken(user);

            return new LoginResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole(),
                    "Google login successful",
                    token
            );

        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Google authentication failed");
        }
    }

    private User createGoogleUser(String name, String email) {

        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);

        String randomPassword =
                Base64.getEncoder().encodeToString(randomBytes);

        User user = new User();
        user.setName(name != null ? name : "Google User");
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(randomPassword));

        return userRepository.save(user);
    }
}


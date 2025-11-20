package com.hotel.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.AuthResponse;
import com.hotel.dto.LoginRequest;
import com.hotel.dto.RegisterRequest;
import com.hotel.model.User;
import com.hotel.repository.UserRepository;
import com.hotel.security.JwtUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        String email = req.getEmail().toLowerCase().trim();

        if (userRepository.findByEmail(email).isPresent()) {
            return buildError(HttpStatus.BAD_REQUEST, "Email already in use", "/api/auth/register");
        }

        if (!("CUSTOMER".equalsIgnoreCase(req.getRole()) || "MANAGER".equalsIgnoreCase(req.getRole()))) {
            return buildError(HttpStatus.BAD_REQUEST, "role must be CUSTOMER or MANAGER", "/api/auth/register");
        }

        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setName(req.getName());
        u.setRole(req.getRole().toUpperCase());
        userRepository.save(u);

        URI location = URI.create("/api/users/me"); // generic; user can fetch /users/me afterwards
        return ResponseEntity.created(location).body(
                // returning id and email and name but not password
                java.util.Map.of("id", u.getId(), "email", u.getEmail(), "name", u.getName(), "role", u.getRole())
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
            );
        } catch (Exception ex) {
            return buildError(HttpStatus.UNAUTHORIZED, "Invalid credentials", "/api/auth/login");
        }

        User u = userRepository.findByEmail(req.getEmail()).orElseThrow();
        String token = jwtUtil.generateToken(u.getId(), u.getEmail(), List.of(u.getRole()));
        long expiresIn = Long.parseLong(System.getProperty("jwt.expiration-seconds", "3600"));
        // prefer reading from application.properties via JwtUtil but returning simple value here
        return ResponseEntity.ok(new AuthResponse(token, expiresIn));
    }

    // small helper to follow your error JSON contract
    private ResponseEntity<?> buildError(HttpStatus status, String message, String path) {
        var body = java.util.Map.of(
                "timestamp", java.time.Instant.now().toString(),
                "status", status.value(),
                "message", message,
                "path", path
        );
        return ResponseEntity.status(status).body(body);
    }
}

package com.hotel.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.UpdateProfileRequest;
import com.hotel.model.User;
import com.hotel.repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getProfile() {
        User u = getCurrentUser();
        return ResponseEntity.ok(
                Map.of(
                    "id", u.getId(),
                    "email", u.getEmail(),
                    "name", u.getName(),
                    "role", u.getRole()
                )
        );
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        User u = getCurrentUser();
        u.setName(req.getName());
        userRepository.save(u);

        return ResponseEntity.ok(
                Map.of(
                        "id", u.getId(),
                        "email", u.getEmail(),
                        "name", u.getName(),
                        "role", u.getRole()
                )
        );
    }

    private User getCurrentUser() {
        String userIdStr = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID userId = UUID.fromString(userIdStr);
        return userRepository.findById(userId).orElseThrow();
    }
}

package com.hotel.controller;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.PaymentRequest;
import com.hotel.dto.PaymentResponse;
import com.hotel.model.Payment;
import com.hotel.model.User;
import com.hotel.repository.PaymentRepository;
import com.hotel.repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> createPayment(@Valid @RequestBody PaymentRequest req) {
        // get current user id from JWT (subject)
        String userIdStr = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID userId = UUID.fromString(userIdStr);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        Payment p = new Payment();
        p.setUser(user);
        
        p.setAmount(500.0);
        p.setStatus("SUCCESS");
        p.setCreatedAt(Instant.now());

        Payment saved = paymentRepository.save(p);

        PaymentResponse resp = new PaymentResponse(
                saved.getId(),
                saved.getUser().getId(),
                // convert back to BigDecimal for response
                java.math.BigDecimal.valueOf(saved.getAmount()),
                saved.getStatus(),
                saved.getCreatedAt()
        );

        URI location = URI.create("/api/payments/" + saved.getId());
        return ResponseEntity.created(location).body(resp);
    }
}

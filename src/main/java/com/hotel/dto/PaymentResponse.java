package com.hotel.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentResponse {
    private UUID id;
    private UUID userId;
    private BigDecimal amount;
    private String status;
    private Instant createdAt;
}

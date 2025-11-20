package com.hotel.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookingResponse {
    private UUID id;
    private UUID userId;
    private UUID roomId;
    private UUID hotelId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Double totalPrice;
    private String status;
    private UUID paymentId;
    private Instant createdAt;
}

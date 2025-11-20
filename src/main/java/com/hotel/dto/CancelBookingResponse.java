package com.hotel.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CancelBookingResponse {
    private UUID bookingId;
    private String status;
    private String paymentStatus;
}

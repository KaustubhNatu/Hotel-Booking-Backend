package com.hotel.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RoomResponse {
    private UUID id;
    private UUID hotelId;
    private String hotelName;
    private String hotelCity;
    private String roomNumber;
    private String roomType;
    private Double pricePerNight;
    private Integer capacity;
}

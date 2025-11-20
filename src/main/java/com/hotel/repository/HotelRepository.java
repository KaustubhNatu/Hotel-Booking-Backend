package com.hotel.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.model.Hotel;

public interface HotelRepository extends JpaRepository<Hotel, UUID> {
}

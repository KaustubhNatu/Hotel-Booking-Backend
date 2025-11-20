package com.hotel.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.model.Room;

public interface RoomRepository extends JpaRepository<Room, UUID> {
    List<Room> findByHotel_CityIgnoreCase(String city);
}

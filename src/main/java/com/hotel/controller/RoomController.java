package com.hotel.controller;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.RoomResponse;
import com.hotel.model.Room;
import com.hotel.repository.RoomRepository;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomRepository roomRepository;

    @GetMapping("/{id}")
    public ResponseEntity<?> getRoomById(@PathVariable UUID id) {
        Room r = roomRepository.findById(id)
                .orElse(null);

        if (r == null) {
            return ResponseEntity.status(404).body(
                    error(404, "Room not found", "/api/rooms/" + id)
            );
        }

        return ResponseEntity.ok(toDto(r));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchRooms(
            @RequestParam @NotBlank String city
    ) {
        List<Room> rooms = roomRepository.findByHotel_CityIgnoreCase(city);

        List<RoomResponse> out = rooms.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(out);
    }

    private RoomResponse toDto(Room r) {
        return new RoomResponse(
                r.getId(),
                r.getHotel().getId(),
                r.getHotel().getName(),
                r.getHotel().getCity(),
                r.getRoomNumber(),
                r.getRoomType(),
                r.getPricePerNight(),
                r.getCapacity()
        );
    }

    private Object error(int status, String msg, String path) {
        return java.util.Map.of(
                "timestamp", java.time.Instant.now().toString(),
                "status", status,
                "message", msg,
                "path", path
        );
    }
}

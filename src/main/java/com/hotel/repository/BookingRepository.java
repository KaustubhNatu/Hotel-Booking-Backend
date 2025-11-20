package com.hotel.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hotel.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    @Query(value = """
        SELECT 1 FROM bookings
        WHERE room_id = :roomId
          AND status != 'CANCELLED'
          AND (check_in < :checkOut)
          AND (check_out > :checkIn)
        LIMIT 1
        """, nativeQuery = true)
    Optional<Integer> findOverlap(
        @Param("roomId") UUID roomId,
        @Param("checkIn") LocalDate checkIn,
        @Param("checkOut") LocalDate checkOut
    );

    default boolean existsOverlap(UUID roomId, LocalDate checkIn, LocalDate checkOut) {
        return findOverlap(roomId, checkIn, checkOut).isPresent();
    }

    // bookings belonging to a user (for GET /users/me/bookings)
    List<Booking> findByUser_Id(UUID userId);

    // find booking by id that belongs to a specific user
    Optional<Booking> findByIdAndUser_Id(UUID id, UUID userId);
}

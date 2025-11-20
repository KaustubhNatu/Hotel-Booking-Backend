package com.hotel.controller;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.BookingResponse;
import com.hotel.dto.CreateBookingRequest;
import com.hotel.model.Booking;
import com.hotel.repository.BookingRepository;
import com.hotel.service.BookingConflictException;
import com.hotel.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@Valid @RequestBody CreateBookingRequest req) {
        try {
            Booking saved = bookingService.createBooking(req.getRoomId(), req.getCheckIn(), req.getCheckOut(), req.getPaymentId());
            BookingResponse resp = toDto(saved);
            URI location = URI.create("/api/bookings/" + saved.getId());
            return ResponseEntity.created(location).body(resp);
        } catch (BookingConflictException bce) {
            return buildError(HttpStatus.CONFLICT, bce.getMessage(), "/api/bookings");
        } catch (IllegalArgumentException iae) {
            return buildError(HttpStatus.BAD_REQUEST, iae.getMessage(), "/api/bookings");
        } catch (RuntimeException re) {
            return buildError(HttpStatus.BAD_REQUEST, re.getMessage(), "/api/bookings");
        }
    }

    @GetMapping("/users/me/bookings")
    public ResponseEntity<?> myBookings() {
        UUID userId = currentUserId();
        List<Booking> bookings = bookingRepository.findByUser_Id(userId);
        List<BookingResponse> out = bookings.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(out);
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<?> getBooking(@PathVariable UUID id) {
        Booking b = bookingRepository.findById(id).orElse(null);
        if (b == null) {
            return buildError(HttpStatus.NOT_FOUND, "Booking not found", "/api/bookings/" + id);
        }
        // allow owner or manager
        UUID userId = currentUserId();
        if (!b.getUser().getId().equals(userId) && !currentUserIsManager()) {
            return buildError(HttpStatus.FORBIDDEN, "Access denied", "/api/bookings/" + id);
        }
        return ResponseEntity.ok(toDto(b));
    }

    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancelBookingByCustomer(@PathVariable UUID id) {
        UUID userId = currentUserId();
        try {
            Booking b = bookingService.cancelBookingAsCustomer(id, userId);
            return ResponseEntity.ok(toDto(b));
        } catch (RuntimeException re) {
            return buildError(HttpStatus.BAD_REQUEST, re.getMessage(), "/api/bookings/" + id + "/cancel");
        }
    }

    // Manager cancel (manager-only endpoint)
    @PutMapping("/manager/bookings/{id}/cancel")
    public ResponseEntity<?> cancelBookingByManager(@PathVariable UUID id) {
        if (!currentUserIsManager()) {
            return buildError(HttpStatus.FORBIDDEN, "Manager role required", "/api/manager/bookings/" + id + "/cancel");
        }
        try {
            Booking b = bookingService.cancelBookingAsManager(id);
            return ResponseEntity.ok(toDto(b));
        } catch (RuntimeException re) {
            return buildError(HttpStatus.BAD_REQUEST, re.getMessage(), "/api/manager/bookings/" + id + "/cancel");
        }
    }

    private BookingResponse toDto(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getUser().getId(),
                b.getRoom().getId(),
                b.getHotel().getId(),
                b.getCheckIn(),
                b.getCheckOut(),
                b.getTotalPrice(),
                b.getStatus(),
                b.getPayment().getId(),
                b.getCreatedAt()
        );
    }

    private UUID currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return UUID.fromString(auth.getName());
    }

    private boolean currentUserIsManager() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities() == null) return false;
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
    }

    private ResponseEntity<Object> buildError(HttpStatus status, String message, String path) {
        var body = java.util.Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "message", message,
                "path", path
        );
        return ResponseEntity.status(status).body(body);
    }
}

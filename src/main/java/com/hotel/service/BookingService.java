package com.hotel.service;

import com.hotel.model.Booking;
import com.hotel.model.Payment;
import com.hotel.model.Room;
import com.hotel.model.User;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.PaymentRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    /**
     * Create a booking if room is available. If conflict occurs, mark payment as REFUNDED and throw.
     *
     * @param roomId    room UUID
     * @param checkIn   inclusive
     * @param checkOut  exclusive (client should pass > checkIn)
     * @param paymentId payment UUID (must belong to current user and be SUCCESS)
     * @return saved Booking
     * @throws BookingConflictException if overlap found (payment refunded)
     * @throws IllegalArgumentException for invalid dates or payment state
     * @throws RuntimeException for not found entities
     */
    @Transactional
    public Booking createBooking(UUID roomId, LocalDate checkIn, LocalDate checkOut, UUID paymentId) {
        // validate dates
        if (checkIn == null || checkOut == null || !checkIn.isBefore(checkOut)) {
            throw new IllegalArgumentException("check_in must be before check_out and not null");
        }
        LocalDate today = LocalDate.now();
        if (checkIn.isBefore(today) || checkOut.isBefore(today) || checkIn.isEqual(checkOut)) {
            throw new IllegalArgumentException("Booking dates must be >= today and check_in < check_out");
        }

        // get current user id from SecurityContext (subject stored as userId string)
        String userIdStr = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID currentUserId = UUID.fromString(userIdStr);
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        // verify payment
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        if (!"SUCCESS".equals(payment.getStatus())) {
            throw new IllegalArgumentException("Payment status must be SUCCESS");
        }
        if (!payment.getUser().getId().equals(currentUserId)) {
            throw new IllegalArgumentException("Payment does not belong to current user");
        }

        // lock the room row to avoid race conditions
        Room room = entityManager.find(Room.class, roomId, LockModeType.PESSIMISTIC_WRITE);
        if (room == null) {
            throw new RuntimeException("Room not found");
        }

        // overlap check (uses the repository's native query)
        boolean overlap = bookingRepository.existsOverlap(roomId, checkIn, checkOut);
        if (overlap) {
            // refund payment and persist
            payment.setStatus("REFUNDED");
            paymentRepository.save(payment);
            throw new BookingConflictException("Room already booked for requested dates. Payment refunded.");
        }

        // compute total_price: nights * price_per_night
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double pricePerNight = room.getPricePerNight(); // assuming Double
        double totalPrice = nights * pricePerNight;

        // create booking
        Booking booking = new Booking();
        booking.setUser(currentUser);
        booking.setRoom(room);
        booking.setHotel(room.getHotel());
        booking.setCheckIn(checkIn);
        booking.setCheckOut(checkOut);
        booking.setTotalPrice(totalPrice);
        booking.setStatus("CONFIRMED");
        booking.setPayment(payment);

        Booking saved = bookingRepository.save(booking);
        return saved;
    }

    // helper for managers/customers when canceling (outside transactional boundary here,
    // use @Transactional on calling method if needed)
    @Transactional
    public Booking cancelBookingAsCustomer(UUID bookingId, UUID currentUserId) {
        Booking b = bookingRepository.findByIdAndUser_Id(bookingId, currentUserId)
                .orElseThrow(() -> new RuntimeException("Booking not found for user"));
        b.setStatus("CANCELLED");
        Payment p = b.getPayment();
        if (p != null) {
            p.setStatus("REFUNDED");
            paymentRepository.save(p);
        }
        return bookingRepository.save(b);
    }

    @Transactional
    public Booking cancelBookingAsManager(UUID bookingId) {
        Booking b = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        b.setStatus("CANCELLED");
        Payment p = b.getPayment();
        if (p != null) {
            p.setStatus("REFUNDED");
            paymentRepository.save(p);
        }
        return bookingRepository.save(b);
    }
}

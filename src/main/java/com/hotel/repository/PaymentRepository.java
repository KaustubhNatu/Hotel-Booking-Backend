package com.hotel.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.model.Payment;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
}

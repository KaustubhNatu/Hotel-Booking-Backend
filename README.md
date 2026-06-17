# Hotel-Booking-Backend

Hotel Booking Backend API
A complete backend system for booking hotel rooms, built using Spring Boot, PostgreSQL, Flyway, and JWT-based authentication.
This project was developed as part of my Backend Development Internship Final Task.
Features:
Authentication & User Management
•	User Registration (CUSTOMER / MANAGER)
•	Secure Login with JWT
•	View / Edit your profile
Rooms
•	Search rooms by city
•	View room details
Payments (Mock)
•	Fixed booking charge: ₹500
•	Payment is created instantly with status SUCCESS
•	Payment must be completed before booking
Booking System
•	Create booking only after successful payment
•	Transaction-safe booking creation
•	Prevent overlapping bookings
•	Calculate total price on the server
•	Customers can view/cancel their own bookings
•	Managers can view/cancel all bookings
Manager Features
•	View all bookings
•	Cancel any booking (marks payment as REFUNDED)

 Tech Stack
•	Java 17+
•	Spring Boot
•	Spring Security (JWT)
•	Spring Data JPA
•	PostgreSQL
•	Flyway Migration
•	Lombok

Database Schema (UUID-based)
Tables:
•	users
•	hotels
•	rooms
•	payments
•	bookings

Setup & Run
1. Clone repo
git clone https://github.com/KaustubhNatu/Hotel-Booking-Backend.git
cd Hotel-Booking-Backend
2. Configure PostgreSQL
Create DB:
CREATE DATABASE hotel_db;
3. Update application.properties
Add your DB credentials:
spring.datasource.url=jdbc:postgresql://localhost:5432/hotel_db
spring.datasource.username=postgres
spring.datasource.password="your_password"
4. Run the application
./mvnw spring-boot:run
Flyway migrations will auto-create tables and seed initial data.

Seed Data (Hotels & Rooms)
Located in:
src/main/resources/db/migration/V2__seed_data.sql

Future Improvements
•	Frontend UI (React / Next.js)
•	Real payment gateway (Razorpay/Stripe)
•	Booking expiration system
•	Email notifications


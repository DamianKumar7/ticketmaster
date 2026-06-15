package com.example.booking_service.Repository;

import com.example.booking_service.Entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, String> {
    Optional<Booking> findByReservationId(String reservationId);
}

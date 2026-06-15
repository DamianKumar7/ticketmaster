package com.example.booking_service.Repository;

import com.example.booking_service.Entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation,String> {
    Optional<Reservation> findByRazorPaySessionId(String razorPaySessionId);
}

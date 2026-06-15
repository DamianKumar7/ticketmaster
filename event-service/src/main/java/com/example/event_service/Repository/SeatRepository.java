package com.example.event_service.Repository;

import com.example.event_service.Entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, String> {
    List<Seat> findByVenueId(String venueId);
}

package com.example.event_service.Repository;

import com.example.event_service.Entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, String> {
}

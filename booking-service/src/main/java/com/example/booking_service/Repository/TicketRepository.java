package com.example.booking_service.Repository;

import com.example.booking_service.Entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket,String> {
    Ticket findBySeatId(String seatId);

    List<Ticket> findByReservationId(String id);

    List<Ticket> findByEventId(String eventId);
}

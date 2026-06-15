package com.example.booking_service.Controller;

import com.example.booking_service.DTO.ReservationRequestBody;
import com.example.booking_service.DTO.ReservationResponseDTO;
import com.example.booking_service.Service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    BookingService bookingService;

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    @PostMapping("/reserve")
    public ReservationResponseDTO reserveSeats(@RequestBody ReservationRequestBody reservationRequestBody){
        log.info("Revieved Booking Request for event: {}, and seats: {}", reservationRequestBody.getEventId(),reservationRequestBody.getSeatId());
        ReservationResponseDTO response = bookingService.reserveTickets(reservationRequestBody);
        return response;
    }
}

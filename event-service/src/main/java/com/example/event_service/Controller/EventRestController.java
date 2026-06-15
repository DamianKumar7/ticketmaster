package com.example.event_service.Controller;

import com.example.event_service.DTO.CreateEventRequestDTO;
import com.example.event_service.DTO.CreateEventResponseDTO;
import com.example.event_service.DTO.PerformerResponseDTO;
import com.example.event_service.DTO.SeatResponseDTO;
import com.example.event_service.DTO.VenueResponseDTO;
import com.example.event_service.Service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/rest-events")
public class EventRestController {

    @Autowired
    EventService eventService;

    @PostMapping("/create")
    public CreateEventResponseDTO createEvent(@RequestBody CreateEventRequestDTO createEventRequest){
        CreateEventResponseDTO response = eventService.createEvent(createEventRequest);
        return response;
    }

    @GetMapping("/search")
    public List<CreateEventResponseDTO> searchEvents(@RequestParam String query) {
        return eventService.searchEvents(query);
    }

    @GetMapping
    public List<CreateEventResponseDTO> getEvents() {
        return eventService.getAllEventResponses();
    }

    @GetMapping("/venues")
    public List<VenueResponseDTO> getVenues() {
        return eventService.getVenues();
    }

    @GetMapping("/venues/{venueId}/seats")
    public List<SeatResponseDTO> getSeats(@PathVariable String venueId) {
        return eventService.getSeatsForVenue(venueId);
    }

    @GetMapping("/performers")
    public List<PerformerResponseDTO> getPerformers() {
        return eventService.getPerformers();
    }
}

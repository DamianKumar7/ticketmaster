package com.example.event_service.Service;

import com.example.event_service.DTO.CreateEventRequestDTO;
import com.example.event_service.DTO.CreateEventResponseDTO;
import com.example.event_service.Entity.*;
import com.example.event_service.Repository.EventRepository;
import com.example.event_service.Repository.PerformerRepository;
import com.example.event_service.Repository.UserRepository;
import com.example.event_service.Repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    @Autowired
    EventRepository eventRepository;

    @Autowired
    VenueRepository venueRepository;

    @Autowired
    PerformerRepository performerRepository;

    @Autowired
    UserRepository userRepository;

    public Event getEvent(String eventId) {
        Optional<Event> event =  eventRepository.findById(eventId);
        return event.orElse(null);
    }

    public List<Event> returnAll() {
        return eventRepository.findAll();
    }

    public List<CreateEventResponseDTO> searchEvents(String query) {
        return eventRepository.search(query).stream()
                .map(this::buildEventResponse)
                .toList();
    }

    @CachePut(value = "eventCache" , key = "#result.id")
    public CreateEventResponseDTO createEvent(CreateEventRequestDTO createEventRequest) {
        Event event = new Event();
        populateEvent(createEventRequest, event);

        Event eventResponse;
        try {
            eventResponse = eventRepository.save(event);

        } catch (Exception e) {
            throw new RuntimeException("Failed to Save to DB", e);
        }
        CreateEventResponseDTO createEventResponse = new CreateEventResponseDTO();
        populateEventResponse(createEventResponse, eventResponse);

        return createEventResponse;
    }

    private CreateEventResponseDTO buildEventResponse(Event event) {
        CreateEventResponseDTO response = new CreateEventResponseDTO();
        populateEventResponse(response, event);
        return response;
    }

    private void populateEventResponse(CreateEventResponseDTO createEventResponse, Event eventResponse) {
        createEventResponse.setEventDescription(eventResponse.getEventDescription());
        createEventResponse.setEventName(eventResponse.getEventName());
        createEventResponse.setEventId(eventResponse.getId());
        createEventResponse.setVenueId(eventResponse.getVenue().getId());
        createEventResponse.setPerformerId(eventResponse.getPerformer().getId());
        createEventResponse.setOrganizerId(eventResponse.getOrganizer().getId());
        createEventResponse.setStartDate(eventResponse.getStartDate());
        createEventResponse.setEndDate(eventResponse.getEndDate());
    }

    private void populateEvent(CreateEventRequestDTO createEventRequest, Event event) {
        Venue venue = venueRepository.findById(createEventRequest.getVenueId()).orElseThrow(()-> new IllegalArgumentException("No Venue Found"));
        Performer performer = performerRepository.findById(createEventRequest.getPerformerId()).orElseThrow(()-> new IllegalArgumentException("No performer found"));
        User organizer = userRepository.findById(createEventRequest.getOrganizerId()).orElseThrow(()-> new IllegalArgumentException("No organizer found"));

        if (organizer.getRole() != UserRole.ORGANIZER && organizer.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("User is not allowed to create events");
        }

        event.setEventName(createEventRequest.getEventName());
        event.setEventDescription(createEventRequest.getEventDescription());
        event.setPerformer(performer);
        event.setVenue(venue);
        event.setOrganizer(organizer);
        event.setStartDate(createEventRequest.getStartDate());
        event.setEndDate(createEventRequest.getEndDate());

    }

    public List<Event> getMyOrganisedEvents(String organiserId) {
        Optional<User> organiser = userRepository.findById(organiserId);
        if(organiser.isEmpty()){
            throw new RuntimeException("Organiser does not exist");
        }
        List<Event> events = eventRepository.findByOrganiserId(organiserId);
        return events;
    }

}

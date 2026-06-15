package com.example.event_service.Service;

import com.example.event_service.DTO.CreateEventRequestDTO;
import com.example.event_service.DTO.CreateEventResponseDTO;
import com.example.event_service.DTO.CreateTicketsRequestDTO;
import com.example.event_service.DTO.PerformerResponseDTO;
import com.example.event_service.DTO.SeatSectionRequestDTO;
import com.example.event_service.DTO.SeatResponseDTO;
import com.example.event_service.DTO.VenueResponseDTO;
import com.example.event_service.Entity.*;
import com.example.event_service.Repository.EventRepository;
import com.example.event_service.Repository.PerformerRepository;
import com.example.event_service.Repository.SeatRepository;
import com.example.event_service.Repository.UserRepository;
import com.example.event_service.Repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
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

    @Autowired
    SeatRepository seatRepository;

    private final RestClient bookingServiceClient;

    public EventService(
            @Value("${services.booking-service.url:http://localhost:8082}") String bookingServiceUrl
    ) {
        this.bookingServiceClient = RestClient.builder().baseUrl(bookingServiceUrl).build();
    }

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

    public List<CreateEventResponseDTO> getAllEventResponses() {
        return eventRepository.findAll().stream()
                .map(this::buildEventResponse)
                .toList();
    }

    public List<VenueResponseDTO> getVenues() {
        return venueRepository.findAll().stream()
                .map(venue -> new VenueResponseDTO(
                        venue.getId(),
                        venue.getName(),
                        venue.getAddress(),
                        venue.getSeatMapJson()
                ))
                .toList();
    }

    public List<PerformerResponseDTO> getPerformers() {
        return performerRepository.findAll().stream()
                .map(performer -> new PerformerResponseDTO(
                        performer.getId(),
                        performer.getName(),
                        performer.getDescription(),
                        performer.getImageUrl()
                ))
                .toList();
    }

    public List<SeatResponseDTO> getSeatsForVenue(String venueId) {
        return seatRepository.findByVenueId(venueId).stream()
                .map(seat -> new SeatResponseDTO(
                        seat.getId(),
                        seat.getVenue().getId(),
                        seat.getSection(),
                        seat.getRowName(),
                        seat.getSeatNumber(),
                        seat.getSeatType()
                ))
                .toList();
    }

    public CreateEventResponseDTO createEvent(CreateEventRequestDTO createEventRequest) {
        Event event = new Event();
        populateEvent(createEventRequest, event);

        Event eventResponse;
        try {
            eventResponse = eventRepository.save(event);
            createTicketsForEvent(eventResponse, createEventRequest.getTicketPrice());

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
        Venue venue = resolveVenue(createEventRequest);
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

    private Venue resolveVenue(CreateEventRequestDTO createEventRequest) {
        if (createEventRequest.getVenueId() != null && !createEventRequest.getVenueId().isBlank()) {
            return venueRepository.findById(createEventRequest.getVenueId())
                    .orElseThrow(()-> new IllegalArgumentException("No Venue Found"));
        }

        Venue venue = new Venue();
        if (createEventRequest.getVenueName() == null || createEventRequest.getVenueName().isBlank()) {
            throw new IllegalArgumentException("venueName is required when venueId is not provided");
        }
        if (createEventRequest.getSeatSections() == null || createEventRequest.getSeatSections().isEmpty()) {
            throw new IllegalArgumentException("seatSections are required when venueId is not provided");
        }
        venue.setName(createEventRequest.getVenueName());
        venue.setAddress(createEventRequest.getVenueAddress());
        venue.setSeatMapJson(buildSeatMapJson(createEventRequest.getSeatSections()));
        Venue savedVenue = venueRepository.save(venue);

        List<Seat> seats = new ArrayList<>();
        for (SeatSectionRequestDTO section : createEventRequest.getSeatSections()) {
            for (int row = 1; row <= section.getRows(); row++) {
                for (int seatNumber = 1; seatNumber <= section.getSeatsPerRow(); seatNumber++) {
                    Seat seat = new Seat();
                    seat.setVenue(savedVenue);
                    seat.setSection(section.getSection());
                    seat.setRowName(section.getRowPrefix() + row);
                    seat.setSeatNumber(String.valueOf(seatNumber));
                    seat.setSeatType(section.getSeatType());
                    seats.add(seat);
                }
            }
        }
        seatRepository.saveAll(seats);
        return savedVenue;
    }

    private String buildSeatMapJson(List<SeatSectionRequestDTO> seatSections) {
        StringBuilder builder = new StringBuilder("{\"sections\":[");
        for (int i = 0; i < seatSections.size(); i++) {
            SeatSectionRequestDTO section = seatSections.get(i);
            if (i > 0) {
                builder.append(",");
            }
            builder.append("{\"name\":\"")
                    .append(section.getSection())
                    .append("\",\"rows\":")
                    .append(section.getRows())
                    .append(",\"seatsPerRow\":")
                    .append(section.getSeatsPerRow())
                    .append("}");
        }
        builder.append("]}");
        return builder.toString();
    }

    private void createTicketsForEvent(Event event, BigDecimal ticketPrice) {
        List<String> seatIds = seatRepository.findByVenueId(event.getVenue().getId()).stream()
                .map(Seat::getId)
                .toList();

        CreateTicketsRequestDTO request = new CreateTicketsRequestDTO(
                event.getId(),
                ticketPrice == null ? BigDecimal.valueOf(1000) : ticketPrice,
                seatIds
        );

        bookingServiceClient.post()
                .uri("/bookings/tickets/create")
                .body(request)
                .retrieve()
                .toBodilessEntity();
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

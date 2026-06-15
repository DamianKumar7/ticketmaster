package com.example.event_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateEventRequestDTO {
    private String venueId;
    private String performerId;
    private String organizerId;
    private String eventName;
    private String eventDescription;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String venueName;
    private String venueAddress;
    private List<SeatSectionRequestDTO> seatSections;
    private BigDecimal ticketPrice;
}

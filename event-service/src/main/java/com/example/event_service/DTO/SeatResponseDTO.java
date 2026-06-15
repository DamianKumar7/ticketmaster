package com.example.event_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SeatResponseDTO {
    private String id;
    private String venueId;
    private String section;
    private String rowName;
    private String seatNumber;
    private String seatType;
}

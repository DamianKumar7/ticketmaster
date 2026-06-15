package com.example.event_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SeatSectionRequestDTO {
    private String section;
    private String rowPrefix;
    private Integer rows;
    private Integer seatsPerRow;
    private String seatType;
}

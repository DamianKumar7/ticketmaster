package com.example.event_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VenueResponseDTO {
    private String id;
    private String name;
    private String address;
    private String seatMapJson;
}

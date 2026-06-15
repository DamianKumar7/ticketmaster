package com.example.booking_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReservationResponseDTO {
    private String reservationId;
    private String status;
    private String error;
    private String message;
    private String checkoutUrl;
}

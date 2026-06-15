package com.example.booking_service.DTO;

import com.example.booking_service.Entity.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TicketResponseDTO {
    private String id;
    private String eventId;
    private String seatId;
    private BigDecimal price;
    private TicketStatus status;
}

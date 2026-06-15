package com.example.booking_service.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "razorpay_session_id")
    private String razorPaySessionId;

    @Column(name = "user_id",nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column
    private Instant expiresAt;
}

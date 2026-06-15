package com.example.booking_service.Service;

import com.example.booking_service.DTO.ReservationRequestBody;
import com.example.booking_service.DTO.ReservationResponseDTO;
import com.example.booking_service.DTO.CreateTicketsRequestDTO;
import com.example.booking_service.DTO.TicketResponseDTO;
import com.example.booking_service.Entity.*;
import com.example.booking_service.Exception.SeatLockedException;
import com.example.booking_service.Exception.TicketAlreadyBookedException;
import com.example.booking_service.Exception.TicketNotFoundException;
import com.example.booking_service.Repository.BookingRepository;
import com.example.booking_service.Repository.ReservationRepository;
import com.example.booking_service.Repository.TicketRepository;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static java.time.temporal.ChronoUnit.MINUTES;

@Service
public class BookingService {
    @Autowired
    RedisDistributedLock redisDistributedLock;

    @Autowired
    TicketRepository ticketRepository;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    BookingRepository bookingRepository;

    @Value("${razorpay.api.key}")
    private String razorpayApiKey;

    @Value("${razorpay.api.secret}")
    private String razorpayApiSecret;

    @Value("${razorpay.webhook.secret:}")
    private String razorpayWebhookSecret;

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    @Transactional(propagation = Propagation.REQUIRED)
    public List<TicketResponseDTO> createTickets(CreateTicketsRequestDTO request) {
        List<Ticket> tickets = request.getSeatIds().stream()
                .map(seatId -> {
                    Ticket ticket = new Ticket();
                    ticket.setEventId(request.getEventId());
                    ticket.setSeatId(seatId);
                    ticket.setPrice(request.getPrice());
                    ticket.setStatus(TicketStatus.AVAILABLE);
                    return ticket;
                })
                .toList();

        return ticketRepository.saveAll(tickets).stream()
                .map(this::buildTicketResponse)
                .toList();
    }

    public List<TicketResponseDTO> getTicketsForEvent(String eventId) {
        return ticketRepository.findByEventId(eventId).stream()
                .map(this::buildTicketResponse)
                .toList();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public ReservationResponseDTO reserveTickets(ReservationRequestBody reservationRequestBody) {
        log.info("inside booking service");
        List<String> lockedSeats = new ArrayList<>();
        String eventId = reservationRequestBody.getEventId();
        try{
            log.info("acquiring lock for seats");
            List<String> seats = reservationRequestBody.getSeatId();
            for(String seatId: seats){
                redisDistributedLock.lock(eventId,seatId);
                lockedSeats.add(seatId);
            }
            log.info("locking complete");
            log.info("Fetch tickets for each seat");
            List<Ticket>tickets = new ArrayList<>();
            for (String seatId: seats){
                Ticket ticket = ticketRepository.findBySeatId(seatId);
                if(ticket!= null){
                    tickets.add(ticket);
                }else{
                    log.error("ticket not found for given seat");
                    throw new TicketNotFoundException("Ticket Not Found For Seat: "+seatId);
                }


            }
            log.info("update the ticket state to reserved");
            for(Ticket ticket: tickets){
                if(ticket.getStatus()!= TicketStatus.AVAILABLE){
                    log.error("Ticket is already booked");
                    throw  new TicketAlreadyBookedException("Ticket Already Booked for the Seat:"+ticket.getSeatId());
                }
                log.info("Update the ticket status to RESEVED");
                ticket.setStatus(TicketStatus.RESERVED);
                ticket.setUserId(reservationRequestBody.getUserId());
            }
            Reservation reservation = createReservation(tickets,eventId, reservationRequestBody.getUserId());
            String checkoutUrl = createRazorpayCheckoutUrl(reservation, tickets);
            return new ReservationResponseDTO(reservation.getId(), reservation.getStatus().name(), null, "Reservation created", checkoutUrl);

        }catch (SeatLockedException | TicketNotFoundException | TicketAlreadyBookedException | RazorpayException e){
            releaseLocks(eventId, lockedSeats);
            return new ReservationResponseDTO(null, null, e.getClass().getSimpleName(), e.getMessage(),"");
        }catch (RuntimeException e){
            releaseLocks(eventId, lockedSeats);
            throw e;
        }
    }

    private String createRazorpayCheckoutUrl(Reservation reservation, List<Ticket> tickets) throws RazorpayException {
        RazorpayClient razorpayClient = new RazorpayClient(razorpayApiKey, razorpayApiSecret);
        long amountInPaise = tickets.stream()
                .map(Ticket::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        JSONObject paymentLinkRequest = new JSONObject();
        paymentLinkRequest.put("amount", amountInPaise);
        paymentLinkRequest.put("currency", "INR");
        paymentLinkRequest.put("description", "Ticket reservation " + reservation.getId());
        paymentLinkRequest.put("reference_id", reservation.getId());

        JSONObject notes = new JSONObject();
        notes.put("reservation_id", reservation.getId());
        notes.put("event_id", reservation.getEventId());
        notes.put("user_id", reservation.getUserId());
        paymentLinkRequest.put("notes", notes);

        PaymentLink paymentLink = razorpayClient.paymentLink.create(paymentLinkRequest);
        Object paymentLinkId = paymentLink.get("id");
        Object checkoutUrl = paymentLink.get("short_url");
        reservation.setRazorPaySessionId(String.valueOf(paymentLinkId));
        reservationRepository.save(reservation);
        return String.valueOf(checkoutUrl);
    }

    private void releaseLocks(String eventId, List<String> seatIds) {
        for (String seatId : seatIds) {
            redisDistributedLock.release(eventId, seatId);
        }
    }

    private TicketResponseDTO buildTicketResponse(Ticket ticket) {
        return new TicketResponseDTO(
                ticket.getId(),
                ticket.getEventId(),
                ticket.getSeatId(),
                ticket.getPrice(),
                ticket.getStatus()
        );
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void handleRazorpayWebhook(String payload, String signature) throws RazorpayException {
        if (razorpayWebhookSecret == null || razorpayWebhookSecret.isBlank()) {
            throw new IllegalArgumentException("Razorpay webhook secret is not configured");
        }
        if (!Utils.verifyWebhookSignature(payload, signature, razorpayWebhookSecret)) {
            throw new IllegalArgumentException("Invalid Razorpay webhook signature");
        }

        JSONObject webhookPayload = new JSONObject(payload);
        String event = webhookPayload.optString("event");
        Reservation reservation = findReservationForWebhook(webhookPayload);
        if (reservation == null) {
            log.warn("No reservation found for Razorpay webhook event: {}", event);
            return;
        }

        if ("payment_link.paid".equals(event) || "payment.captured".equals(event)) {
            reservation.setStatus(ReservationStatus.COMPLETED);
            List<Ticket> tickets = ticketRepository.findByReservationId(reservation.getId());
            long amountInPaise = tickets.stream()
                    .map(Ticket::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();
            Booking booking = bookingRepository.findByReservationId(reservation.getId())
                    .orElseGet(Booking::new);
            booking.setEventId(reservation.getEventId());
            booking.setUserId(reservation.getUserId());
            booking.setTotalAmount(BigDecimal.valueOf(amountInPaise).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            booking.setConfirmedAt(LocalDateTime.now());
            booking.setReservationId(reservation.getId());
            bookingRepository.save(booking);

            for(Ticket ticket: tickets){
                ticket.setStatus(TicketStatus.BOOKED);
                redisDistributedLock.release(ticket.getEventId(), ticket.getSeatId());
            }
            ticketRepository.saveAll(tickets);

            reservationRepository.save(reservation);
            log.info("Marked reservation {} as completed from Razorpay event {}", reservation.getId(), event);
            return;
        }

        if ("payment_link.cancelled".equals(event)
                || "payment_link.expired".equals(event)
                || "payment.failed".equals(event)) {
            reservation.setStatus(ReservationStatus.EXPIRED);
            List<Ticket> tickets = ticketRepository.findByReservationId(reservation.getId());
            for(Ticket ticket: tickets){
                ticket.setStatus(TicketStatus.AVAILABLE);
                redisDistributedLock.release(ticket.getEventId(), ticket.getSeatId());
            }
            ticketRepository.saveAll(tickets);
            reservationRepository.save(reservation);
            log.info("Marked reservation {} as expired from Razorpay event {}", reservation.getId(), event);
        }
    }

    private Reservation findReservationForWebhook(JSONObject webhookPayload) {
        JSONObject payload = webhookPayload.optJSONObject("payload");
        if (payload == null) {
            return null;
        }

        JSONObject paymentLink = payload.optJSONObject("payment_link");
        if (paymentLink != null) {
            JSONObject entity = paymentLink.optJSONObject("entity");
            if (entity != null) {
                String paymentLinkId = entity.optString("id", null);
                if (paymentLinkId != null) {
                    Reservation reservation = reservationRepository.findByRazorPaySessionId(paymentLinkId).orElse(null);
                    if (reservation != null) {
                        return reservation;
                    }
                }

                String referenceId = entity.optString("reference_id", null);
                if (referenceId != null) {
                    return reservationRepository.findById(referenceId).orElse(null);
                }
            }
        }

        JSONObject payment = payload.optJSONObject("payment");
        if (payment != null) {
            JSONObject entity = payment.optJSONObject("entity");
            if (entity != null) {
                JSONObject notes = entity.optJSONObject("notes");
                if (notes != null) {
                    String reservationId = notes.optString("reservation_id", null);
                    if (reservationId != null) {
                        return reservationRepository.findById(reservationId).orElse(null);
                    }
                }
            }
        }

        return null;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    private Reservation createReservation(List<Ticket> tickets, String eventId, String userId) {
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setExpiresAt(Instant.now().plus(10, MINUTES));
        reservation.setEventId(eventId);
        reservation.setUserId(userId);
        Reservation reservationRecord = reservationRepository.save(reservation);

        log.info("Update Reservation id in tickets");
        for(Ticket ticket: tickets){
            ticket.setReservationId(reservationRecord.getId());
            ticketRepository.save(ticket);
        }
        return reservationRecord;
    }
}

"use client";

import { useMemo, useState } from "react";
import { CircleCheck, ExternalLink, LockKeyhole, RefreshCw } from "lucide-react";
import { currency, requestJson } from "@/lib/api";
import { EventSummary, ReservationResponse, Seat, Ticket, User } from "@/lib/types";

type Props = {
  event: EventSummary;
  seats: Seat[];
  initialTickets: Ticket[];
};

export function EventSeatPicker({ event, seats, initialTickets }: Props) {
  const [tickets, setTickets] = useState<Ticket[]>(initialTickets);
  const [selectedSeats, setSelectedSeats] = useState<Set<string>>(new Set());
  const [message, setMessage] = useState("");
  const [checkoutUrl, setCheckoutUrl] = useState("");
  const [loading, setLoading] = useState(false);

  const ticketBySeat = useMemo(() => new Map(tickets.map(ticket => [ticket.seatId, ticket])), [tickets]);
  const availableCount = tickets.filter(ticket => ticket.status === "AVAILABLE").length;

  async function refreshTickets() {
    const fresh = await requestJson<Ticket[]>(`/api/booking-service/bookings/events/${event.eventId}/tickets`);
    setTickets(fresh);
  }

  function toggleSeat(seatId: string) {
    const ticket = ticketBySeat.get(seatId);
    if (!ticket || ticket.status !== "AVAILABLE") {
      return;
    }

    const next = new Set(selectedSeats);
    if (next.has(seatId)) {
      next.delete(seatId);
    } else {
      next.add(seatId);
    }
    setSelectedSeats(next);
  }

  async function reserve() {
    const storedUser = window.localStorage.getItem("ticketmaster.user");
    const user = storedUser ? JSON.parse(storedUser) as User : null;
    if (!user) {
      setMessage("Sign in first with the seeded user.");
      return;
    }

    setLoading(true);
    setMessage("");
    setCheckoutUrl("");
    try {
      const response = await requestJson<ReservationResponse>("/api/booking-service/bookings/reserve", {
        method: "POST",
        body: JSON.stringify({
          userId: user.id,
          eventId: event.eventId,
          seatId: Array.from(selectedSeats)
        })
      });
      setMessage(response.message || response.error || "Reservation created.");
      setCheckoutUrl(response.checkoutUrl);
      setSelectedSeats(new Set());
      await refreshTickets();
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Reservation failed.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="split">
      <section className="panel">
        <div className="panel-header">
          <div>
            <h2>Seat Map</h2>
            <p>{availableCount} available tickets out of {tickets.length}</p>
          </div>
          <button className="secondary-button" onClick={refreshTickets}>
            <RefreshCw size={16} /> Refresh
          </button>
        </div>

        <div className="seat-grid">
          {seats.map(seat => {
            const ticket = ticketBySeat.get(seat.id);
            const status = ticket?.status || "UNAVAILABLE";
            const selected = selectedSeats.has(seat.id);
            const disabled = status !== "AVAILABLE";
            return (
              <button
                className={`seat-button ${status.toLowerCase()} ${selected ? "selected" : ""}`}
                disabled={disabled}
                key={seat.id}
                onClick={() => toggleSeat(seat.id)}
              >
                <strong>{seat.section}</strong>
                <small>{seat.rowName}-{seat.seatNumber}</small>
                <small>{ticket ? `${status} / ${currency(Number(ticket.price))}` : "No ticket"}</small>
              </button>
            );
          })}
        </div>
      </section>

      <aside className="panel">
        <div className="panel-header">
          <div>
            <h2>Checkout</h2>
            <p>Reserve seats and continue through Razorpay.</p>
          </div>
          <LockKeyhole color="#00796b" />
        </div>

        <div className="grid">
          <div className="chip">
            <CircleCheck size={15} /> {selectedSeats.size} seats selected
          </div>
          <button disabled={selectedSeats.size === 0 || loading} onClick={reserve}>
            {loading ? "Reserving..." : "Reserve selected"}
          </button>
          {message && <p className="message">{message}</p>}
          {checkoutUrl && (
            <a className="chip" href={checkoutUrl} target="_blank" rel="noreferrer">
              <ExternalLink size={15} /> Open Razorpay checkout
            </a>
          )}
        </div>
      </aside>
    </div>
  );
}

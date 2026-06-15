import Link from "next/link";
import { ArrowLeft, Calendar, MapPinned, UserRound } from "lucide-react";
import { EventSeatPicker } from "@/components/EventSeatPicker";
import { EventSummary, Performer, Seat, Ticket, User } from "@/lib/types";
import { formatDateTime } from "@/lib/api";

export const dynamic = "force-dynamic";

type Props = {
  params: Promise<{ eventId: string }>;
};

async function getEventData(eventId: string) {
  const eventBase = process.env.EVENT_SERVICE_INTERNAL_URL || "http://localhost:8081";
  const bookingBase = process.env.BOOKING_SERVICE_INTERNAL_URL || "http://localhost:8082";
  const events = await fetch(`${eventBase}/rest-events`, { cache: "no-store" }).then(r => r.json()) as EventSummary[];
  const event = events.find(item => item.eventId === eventId);
  if (!event) {
    throw new Error("Event not found");
  }

  const [seats, tickets, users, performers] = await Promise.all([
    fetch(`${eventBase}/rest-events/venues/${event.venueId}/seats`, { cache: "no-store" }).then(r => r.json()) as Promise<Seat[]>,
    fetch(`${bookingBase}/bookings/events/${event.eventId}/tickets`, { cache: "no-store" }).then(r => r.json()) as Promise<Ticket[]>,
    fetch(`${eventBase}/rest-users`, { cache: "no-store" }).then(r => r.json()) as Promise<User[]>,
    fetch(`${eventBase}/rest-events/performers`, { cache: "no-store" }).then(r => r.json()) as Promise<Performer[]>
  ]);

  return {
    event,
    seats,
    tickets,
    organizer: users.find(user => user.id === event.organizerId),
    performer: performers.find(item => item.id === event.performerId)
  };
}

export default async function EventDetailPage({ params }: Props) {
  const { eventId } = await params;
  const { event, seats, tickets, organizer, performer } = await getEventData(eventId);

  return (
    <div className="grid">
      <Link href="/events" className="chip">
        <ArrowLeft size={15} /> Back to events
      </Link>

      <section className="panel detail-hero">
        <div className="detail-art">
          <img src={performer?.imageUrl || "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=1200&q=80"} alt="" />
        </div>
        <div className="panel-header">
          <div>
            <h2>{event.eventName}</h2>
            <p>{event.eventDescription}</p>
          </div>
        </div>
        <div className="meta-line">
          <span className="chip">
            <Calendar size={15} /> {formatDateTime(event.startDate)}
          </span>
          <span className="chip">
            <MapPinned size={15} /> {event.venueId}
          </span>
          <span className="chip">
            <UserRound size={15} /> {organizer?.fullName || event.organizerId}
          </span>
          <span className="chip">{performer?.name || event.performerId}</span>
          <span className="chip">{tickets.length} tickets</span>
        </div>
      </section>

      <EventSeatPicker event={event} seats={seats} initialTickets={tickets} />
    </div>
  );
}

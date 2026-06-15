import Link from "next/link";
import { Calendar, MapPinned, Search } from "lucide-react";
import { EventSummary, Performer } from "@/lib/types";
import { formatDateTime } from "@/lib/api";

export const dynamic = "force-dynamic";

async function getData() {
  const eventBase = process.env.EVENT_SERVICE_INTERNAL_URL || "http://localhost:8081";
  const [events, performers] = await Promise.all([
    fetch(`${eventBase}/rest-events`, { cache: "no-store" }).then(r => r.json()) as Promise<EventSummary[]>,
    fetch(`${eventBase}/rest-events/performers`, { cache: "no-store" }).then(r => r.json()) as Promise<Performer[]>
  ]);
  return { events, performerById: new Map(performers.map(performer => [performer.id, performer])) };
}

export default async function EventsPage() {
  const { events, performerById } = await getData();

  return (
    <div className="grid">
      <section className="panel">
        <div className="panel-header">
          <div>
            <h2>Events</h2>
            <p>Open an event to inspect seats, ticket availability, and checkout flow.</p>
          </div>
          <div className="chip">
            <Search size={14} /> {events.length} records
          </div>
        </div>

        <div className="grid three">
          {events.map(event => (
            <article className="event-card panel" key={event.eventId}>
              <div className="event-media">
                <img src={performerById.get(event.performerId)?.imageUrl || "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=1200&q=80"} alt="" />
              </div>
              <div className="event-body">
                <h3>{event.eventName}</h3>
                <p>{event.eventDescription}</p>
                <div className="meta-line">
                  <span className="chip">
                    <Calendar size={14} /> {formatDateTime(event.startDate)}
                  </span>
                  <span className="chip">
                    <MapPinned size={14} /> {event.venueId}
                  </span>
                </div>
                <Link href={`/events/${event.eventId}`}>
                  <button>View seats</button>
                </Link>
              </div>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}

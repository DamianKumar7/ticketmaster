import Link from "next/link";
import { CalendarDays, CircleDollarSign, MapPin, UsersRound } from "lucide-react";
import { EventSummary, Performer, User } from "@/lib/types";
import { formatDateTime } from "@/lib/api";

export const dynamic = "force-dynamic";

async function getData() {
  const eventBase = process.env.EVENT_SERVICE_INTERNAL_URL || "http://localhost:8081";
  const [events, users, performers] = await Promise.all([
    fetch(`${eventBase}/rest-events`, { cache: "no-store" }).then(r => r.json()) as Promise<EventSummary[]>,
    fetch(`${eventBase}/rest-users`, { cache: "no-store" }).then(r => r.json()) as Promise<User[]>,
    fetch(`${eventBase}/rest-events/performers`, { cache: "no-store" }).then(r => r.json()) as Promise<Performer[]>
  ]);

  return { events, users, performers };
}

export default async function DashboardPage() {
  const { events, users, performers } = await getData();
  const organizers = users.filter(user => user.role === "ORGANIZER" || user.role === "ADMIN");
  const performerById = new Map(performers.map(performer => [performer.id, performer]));

  return (
    <div className="grid">
      <section className="grid four">
        <article className="panel metric">
          <div>
            <span>Live events</span>
            <strong>{events.length}</strong>
          </div>
          <CalendarDays color="#00796b" />
        </article>
        <article className="panel metric">
          <div>
            <span>Users</span>
            <strong>{users.length}</strong>
          </div>
          <UsersRound color="#2563eb" />
        </article>
        <article className="panel metric">
          <div>
            <span>Organizers</span>
            <strong>{organizers.length}</strong>
          </div>
          <MapPin color="#b7791f" />
        </article>
        <article className="panel metric">
          <div>
            <span>Performers</span>
            <strong>{performers.length}</strong>
          </div>
          <CircleDollarSign color="#15803d" />
        </article>
      </section>

      <section className="panel">
        <div className="panel-header">
          <div>
            <h2>Upcoming Events</h2>
            <p>Seeded and API-created events from event-service.</p>
          </div>
          <Link href="/events">
            <button>Browse events</button>
          </Link>
        </div>
        <div className="grid three">
          {events.slice(0, 6).map(event => (
            <article className="event-card panel" key={event.eventId}>
              <div className="event-media">
                <img src={performerById.get(event.performerId)?.imageUrl || "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=1200&q=80"} alt="" />
              </div>
              <div className="event-body">
                <h3>{event.eventName}</h3>
                <p>{event.eventDescription}</p>
                <div className="meta-line">
                  <span className="chip">{formatDateTime(event.startDate)}</span>
                  <span className="chip">{event.venueId}</span>
                </div>
                <Link href={`/events/${event.eventId}`}>
                  <button className="secondary-button">Open event</button>
                </Link>
              </div>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}

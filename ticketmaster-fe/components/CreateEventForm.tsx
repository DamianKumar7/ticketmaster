"use client";

import { CalendarPlus, Sparkles } from "lucide-react";
import { useState } from "react";
import { requestJson } from "@/lib/api";
import { EventSummary, Performer, User } from "@/lib/types";

type Props = {
  performers: Performer[];
  organizers: User[];
};

function defaultDate(offsetDays: number, hours: number) {
  const date = new Date(Date.now() + offsetDays * 24 * 60 * 60 * 1000);
  date.setHours(hours, 0, 0, 0);
  return date.toISOString().slice(0, 16);
}

export function CreateEventForm({ performers, organizers }: Props) {
  const [message, setMessage] = useState("");
  const [createdEvent, setCreatedEvent] = useState<EventSummary | null>(null);
  const [form, setForm] = useState({
    eventName: "Local Showcase Night",
    eventDescription: "A polished end-to-end event created from the Next.js console.",
    performerId: performers[0]?.id || "",
    organizerId: organizers[0]?.id || "",
    venueName: "Harborline Theater",
    venueAddress: "12 Front Street, Local City",
    ticketPrice: "1499",
    startDate: defaultDate(10, 20),
    endDate: defaultDate(10, 22)
  });

  function update(key: keyof typeof form, value: string) {
    setForm(current => ({ ...current, [key]: value }));
  }

  async function createEvent() {
    setMessage("Creating event, venue, seats, and tickets...");
    setCreatedEvent(null);
    try {
      const event = await requestJson<EventSummary>("/api/event-service/rest-events/create", {
        method: "POST",
        body: JSON.stringify({
          ...form,
          ticketPrice: Number(form.ticketPrice),
          seatSections: [
            { section: "Orchestra", rowPrefix: "A", rows: 2, seatsPerRow: 6, seatType: "STANDARD" },
            { section: "Balcony", rowPrefix: "B", rows: 2, seatsPerRow: 5, seatType: "PREMIUM" }
          ]
        })
      });
      setCreatedEvent(event);
      setMessage(`Created ${event.eventName}`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Create event failed.");
    }
  }

  return (
    <section className="panel">
      <div className="panel-header">
        <div>
          <h2>Create Event</h2>
          <p>Creates a venue, seats, event record, and matching available tickets.</p>
        </div>
        <CalendarPlus color="#00796b" />
      </div>

      <div className="form-grid">
        <label>Event name
          <input value={form.eventName} onChange={event => update("eventName", event.target.value)} />
        </label>
        <label>Ticket price
          <input type="number" value={form.ticketPrice} onChange={event => update("ticketPrice", event.target.value)} />
        </label>
        <label>Performer
          <select value={form.performerId} onChange={event => update("performerId", event.target.value)}>
            {performers.map(performer => <option key={performer.id} value={performer.id}>{performer.name}</option>)}
          </select>
        </label>
        <label>Organizer
          <select value={form.organizerId} onChange={event => update("organizerId", event.target.value)}>
            {organizers.map(user => <option key={user.id} value={user.id}>{user.fullName} ({user.role})</option>)}
          </select>
        </label>
        <label>Venue name
          <input value={form.venueName} onChange={event => update("venueName", event.target.value)} />
        </label>
        <label>Venue address
          <input value={form.venueAddress} onChange={event => update("venueAddress", event.target.value)} />
        </label>
        <label>Start
          <input type="datetime-local" value={form.startDate} onChange={event => update("startDate", event.target.value)} />
        </label>
        <label>End
          <input type="datetime-local" value={form.endDate} onChange={event => update("endDate", event.target.value)} />
        </label>
      </div>

      <div className="form-grid full" style={{ marginTop: 14 }}>
        <label>Description
          <textarea value={form.eventDescription} onChange={event => update("eventDescription", event.target.value)} />
        </label>
      </div>

      <div className="actions" style={{ marginTop: 14 }}>
        <button onClick={createEvent}>
          <Sparkles size={16} /> Create event bundle
        </button>
        {createdEvent && (
          <a className="chip" href={`/events/${createdEvent.eventId}`}>Open created event</a>
        )}
      </div>
      <p className="message">{message}</p>
    </section>
  );
}

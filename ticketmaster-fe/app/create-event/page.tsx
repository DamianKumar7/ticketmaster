import { CreateEventForm } from "@/components/CreateEventForm";
import { Performer, User } from "@/lib/types";

export const dynamic = "force-dynamic";

async function getFormData() {
  const eventBase = process.env.EVENT_SERVICE_INTERNAL_URL || "http://localhost:8081";
  const [performers, users] = await Promise.all([
    fetch(`${eventBase}/rest-events/performers`, { cache: "no-store" }).then(r => r.json()) as Promise<Performer[]>,
    fetch(`${eventBase}/rest-users`, { cache: "no-store" }).then(r => r.json()) as Promise<User[]>
  ]);

  return {
    performers,
    organizers: users.filter(user => user.role === "ORGANIZER" || user.role === "ADMIN")
  };
}

export default async function CreateEventPage() {
  const { performers, organizers } = await getFormData();
  return (
    <div className="grid">
      <CreateEventForm performers={performers} organizers={organizers} />
    </div>
  );
}

"use client";

import { User } from "@/lib/types";
import { useEffect, useState } from "react";

export function UserBadge() {
  const [user, setUser] = useState<User | null>(null);

  useEffect(() => {
    const sync = () => {
      const stored = window.localStorage.getItem("ticketmaster.user");
      setUser(stored ? JSON.parse(stored) as User : null);
    };

    sync();
    window.addEventListener("storage", sync);
    window.addEventListener("ticketmaster:user", sync);
    return () => {
      window.removeEventListener("storage", sync);
      window.removeEventListener("ticketmaster:user", sync);
    };
  }, []);

  return (
    <div className="user-pill">
      {user ? `${user.fullName} (${user.role})` : "Not signed in"}
    </div>
  );
}

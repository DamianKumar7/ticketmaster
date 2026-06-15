"use client";

import { LogIn } from "lucide-react";
import { useState } from "react";
import { requestJson } from "@/lib/api";
import { User } from "@/lib/types";

export function SigninForm() {
  const [email, setEmail] = useState("damiankumar2000@gmail.com");
  const [password, setPassword] = useState("Damian2000#");
  const [message, setMessage] = useState("");

  async function signIn() {
    try {
      const user = await requestJson<User>("/api/event-service/rest-users/signin", {
        method: "POST",
        body: JSON.stringify({ email, password })
      });
      window.localStorage.setItem("ticketmaster.user", JSON.stringify(user));
      window.dispatchEvent(new Event("ticketmaster:user"));
      setMessage(`Signed in as ${user.fullName}`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Sign-in failed.");
    }
  }

  return (
    <section className="panel">
      <div className="panel-header">
        <div>
          <h2>Sign In</h2>
          <p>Uses the simple seeded user flow in event-service.</p>
        </div>
        <LogIn color="#00796b" />
      </div>

      <div className="form-grid">
        <label>Email
          <input value={email} onChange={event => setEmail(event.target.value)} />
        </label>
        <label>Password
          <input type="password" value={password} onChange={event => setPassword(event.target.value)} />
        </label>
      </div>

      <div className="actions">
        <button onClick={signIn}>Sign in</button>
      </div>
      <p className="message">{message}</p>
    </section>
  );
}

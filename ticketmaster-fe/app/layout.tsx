import type { Metadata } from "next";
import Link from "next/link";
import { CalendarPlus, ChartNoAxesColumn, Cpu, Ticket, UserRound } from "lucide-react";
import "./globals.css";
import { UserBadge } from "@/components/UserBadge";

export const metadata: Metadata = {
  title: "Ticketmaster Console",
  description: "Local Ticketmaster test console"
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body>
        <div className="app-frame">
          <aside className="sidebar">
            <div className="brand">
              <div className="brand-mark">TM</div>
              <div>
                <strong>Ticketmaster</strong>
                <span>Integration Console</span>
              </div>
            </div>

            <div className="nav-caption">Workspace</div>
            <nav className="nav">
              <Link href="/">
                <ChartNoAxesColumn size={18} /> Overview
              </Link>
              <Link href="/events">
                <Ticket size={18} /> Events
              </Link>
              <Link href="/create-event">
                <CalendarPlus size={18} /> Create
              </Link>
              <Link href="/graphql">
                <Cpu size={18} /> GraphQL
              </Link>
            </nav>

            <div className="nav-caption">Seed Login</div>
            <nav className="nav">
              <Link href="/signin">
                <UserRound size={18} /> Sign in
              </Link>
            </nav>
          </aside>

          <section className="main">
            <header className="topbar">
              <div>
                <h1>Local Test Bundle</h1>
                <p>Event service, booking service, Razorpay checkout, and GraphQL in one UI.</p>
              </div>
              <UserBadge />
            </header>
            <main className="content">{children}</main>
          </section>
        </div>
      </body>
    </html>
  );
}

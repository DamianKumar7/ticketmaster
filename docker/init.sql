-- ─── Ticketmaster Local Dev DB Init ──────────────────────────────────────────
-- Runs once on first container start (only if the data volume is empty)

-- Create dedicated databases per service (each service owns its own DB)
CREATE DATABASE ticketmaster;

-- Grant the shared dev user access to both
GRANT ALL PRIVILEGES ON DATABASE ticketmaster_events TO ticketmaster;
GRANT ALL PRIVILEGES ON DATABASE ticketmaster_bookings TO ticketmaster;

-- Ticketmaster local dev database bootstrap.
-- Data seeding runs later from docker/seed-events.sql after Hibernate creates tables.

SELECT 'CREATE DATABASE ticketmaster'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'ticketmaster')\gexec

GRANT ALL PRIVILEGES ON DATABASE ticketmaster TO ticketmaster;

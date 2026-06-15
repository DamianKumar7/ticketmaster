# Ticketmaster Clone

A Dockerized ticket-booking platform built with Spring Boot microservices, PostgreSQL, Redis, Elasticsearch, Razorpay test payments, GraphQL, and a Next.js frontend.

The project demonstrates the complete event booking lifecycle: event discovery, venue and seat creation, ticket inventory creation, seat reservation, checkout URL generation, Razorpay webhook handling, booking confirmation, and concurrency-safe seat locking.

## What This Solves

Ticket booking systems have one hard problem: the same seat must never be sold twice, even when multiple users click checkout at the same time.

This project handles that with two layers:

- Redis distributed locks for short-lived checkout exclusivity.
- Database state transitions for durable correctness.

The typical flow is:

1. A user selects a seat.
2. `booking-service` acquires a Redis lock for that seat.
3. The ticket moves from `AVAILABLE` to `RESERVED`.
4. Razorpay creates a checkout payment link.
5. Razorpay sends a webhook after payment success, failure, or expiry.
6. On success, the reservation becomes `COMPLETED`, the ticket becomes `BOOKED`, a booking row is created, and the Redis lock is released.
7. On failure or expiry, the reservation expires, the ticket becomes `AVAILABLE`, and the Redis lock is released.

## Architecture

```text
Frontend Next.js
      |
      | REST / GraphQL proxy
      v
Event Service -------------------- Booking Service
Spring Boot                         Spring Boot
Events, venues, seats, users        Reservations, tickets, payments
      |                                  |
      |                                  |
      v                                  v
PostgreSQL <-----------------------> Redis
Shared relational store              Seat locks with TTL
      |
      v
Elasticsearch
Event search support

Razorpay Webhook --> Booking Service /razorpay/webhook
```

## Services

| Service | URL | Purpose |
| --- | --- | --- |
| Frontend | http://localhost:3000 | Next.js UI for testing the full flow |
| Event Service | http://localhost:8081 | Users, organizers, venues, seats, performers, events, GraphQL |
| Booking Service | http://localhost:8082 | Ticket inventory, reservations, Razorpay checkout, webhooks |
| PostgreSQL | localhost:5432 | Application database |
| Redis | localhost:6379 | Distributed seat locks |
| Elasticsearch | http://localhost:9200 | Event search |
| pgAdmin | http://localhost:5050 | Database UI |

## Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Redis
- Elasticsearch
- Razorpay test payments
- GraphQL
- Next.js
- TypeScript
- Docker Compose

## Project Structure

```text
ticketmaster/
├── booking-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── event-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── ticketmaster-fe/
│   ├── app/
│   ├── components/
│   ├── lib/
│   ├── package.json
│   └── Dockerfile
├── docker/
│   ├── init.sql
│   └── seed-events.sql
└── docker-compose.yml
```

## Getting Started

### Prerequisites

- Docker Desktop
- Docker Compose
- At least 4 GB memory allocated to Docker
- ngrok, only if you want to test Razorpay webhooks end to end
- Razorpay test account

### Start Everything

```bash
docker compose up --build
```

Detached mode:

```bash
docker compose up --build -d
```

Rebuild one service:

```bash
docker compose up --build booking-service
```

Stop containers while keeping data:

```bash
docker compose down
```

Stop containers and wipe local volumes:

```bash
docker compose down -v
```

## Seeded Login

The local seed script creates a test user:

```text
Email: damiankumar2000@gmail.com
Password: Damian2000#
```

This is intentionally simple for local testing only.

## Database Access

Connect through `psql`:

```bash
docker exec -it tm-postgres psql -U ticketmaster -d ticketmaster
```

Open pgAdmin:

```text
URL: http://localhost:5050
Email: admin@ticketmaster.local
Password: admin
```

Register the PostgreSQL server in pgAdmin:

```text
Host: postgres
Port: 5432
Username: ticketmaster
Password: secret
Database: ticketmaster
```

## Razorpay Webhook Setup

The booking service exposes:

```text
POST /razorpay/webhook
```

For local Docker testing, expose the booking service with ngrok:

```bash
ngrok http 8082
```

Use the HTTPS forwarding URL in Razorpay:

```text
https://your-ngrok-domain.ngrok-free.app/razorpay/webhook
```

Set the same webhook secret in Razorpay and Docker:

```bash
RAZORPAY_WEBHOOK_SECRET=your_webhook_secret docker compose up --build
```

For public repositories, do not commit real Razorpay secrets. Use a `.env` file or environment variables.

## Core API Examples

Reserve seats:

```http
POST http://localhost:8082/bookings/reserve
Content-Type: application/json

{
  "userId": "user-damian-001",
  "eventId": "event-midnight-001",
  "seatIds": ["seat-msg-fl-a-1"]
}
```

List tickets for an event:

```http
GET http://localhost:8082/bookings/events/event-midnight-001/tickets
```

List events:

```http
GET http://localhost:8081/rest-events
```

Sign in:

```http
POST http://localhost:8081/rest-users/signin
Content-Type: application/json

{
  "email": "damiankumar2000@gmail.com",
  "password": "Damian2000#"
}
```

## Payment Test Notes

Use Razorpay test mode only while developing. Razorpay test payments do not charge real money.

Common Razorpay test card:

```text
Card: 4111 1111 1111 1111
Expiry: any future date
CVV: 123
OTP: 1234, if prompted
```

## Useful Debug Commands

View service logs:

```bash
docker compose logs -f booking-service
docker compose logs -f event-service
docker compose logs -f frontend
```

Check recent reservations:

```sql
select
  r.id as reservation_id,
  r.status as reservation_status,
  r.razorpay_session_id,
  t.seat_id,
  t.status as ticket_status,
  b.id as booking_id,
  b.total_amount
from reservation r
left join tickets t on t.reservation_id = r.id
left join bookings b on b.reservation_id = r.id
order by r.expires_at desc, t.seat_id;
```

Check a Redis seat lock:

```bash
docker exec tm-redis redis-cli exists lock:seat:seat-id-here
```

## Current Capabilities

- Event listing and search
- Performer, venue, and seat seed data
- User sign-in
- Event creation with venue and seat generation
- Automatic ticket creation for generated seats
- Seat reservation
- Redis lock acquisition and release
- Razorpay checkout URL generation
- Razorpay webhook signature verification
- Payment success and failure handling
- Booking creation after successful payment
- Next.js frontend for testing the full flow
- GraphQL playground-style frontend page

## Local Development Notes

This project is intended as a local learning and system-design project. Some implementation choices, such as simple password handling and broad Docker defaults, are deliberately minimal for development speed.

Before production use, add:

- Password hashing
- JWT or session-based authentication
- Strong validation and authorization
- Idempotency keys for all payment flows
- Structured migrations with Flyway or Liquibase
- Observability and tracing
- Stronger webhook replay protection
- Automated integration tests for concurrent booking

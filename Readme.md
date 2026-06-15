# Ticketmaster — Local Docker Setup

## Prerequisites
- Docker Desktop (or Docker Engine + Compose plugin)
- At least **4 GB RAM** allocated to Docker (Elasticsearch needs ~1 GB alone)

---

## Folder Structure Expected
```
ticketmaster/
├── docker-compose.yml
├── .env
├── .dockerignore
├── docker/
│   └── init.sql
├── ticketmaster-eventservice/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
├── ticketmaster-bookingservice/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
└── ticketmaster-fe/
    ├── Dockerfile
    ├── package.json
    └── src/
```

---

## Commands

### Start the entire cluster
```bash
docker compose up --build
```

### Start in detached mode (background)
```bash
docker compose up --build -d
```

### Rebuild a single service (e.g. after code change)
```bash
docker compose up --build event-service
```

### Stop everything (keeps volumes/data)
```bash
docker compose down
```

### Stop and wipe all data (fresh start)
```bash
docker compose down -v
```

### View logs for a specific service
```bash
docker compose logs -f event-service
docker compose logs -f booking-service
docker compose logs -f frontend
```

### Open a shell in a running container
```bash
docker exec -it tm-event-service sh
```

---

## Service URLs

| Service           | URL                          | Notes                        |
|-------------------|------------------------------|------------------------------|
| Frontend          | http://localhost:3000        | Next.js app                  |
| Event Service     | http://localhost:8081        | Spring Boot REST API         |
| Booking Service   | http://localhost:8082        | Spring Boot REST API         |
| pgAdmin           | http://localhost:5050        | Login: admin@ticketmaster.local / admin |
| PostgreSQL        | localhost:5432               | User: ticketmaster / secret  |
| Redis             | localhost:6379               | No auth in dev               |
| Elasticsearch     | http://localhost:9200        | No auth in dev               |

---

## pgAdmin — Connect to PostgreSQL

1. Open http://localhost:5050
2. Login: `admin@ticketmaster.local` / `admin`
3. Right-click **Servers → Register → Server**
4. **General tab:** Name = `Ticketmaster Local`
5. **Connection tab:**
    - Host: `postgres` *(container name, not localhost)*
    - Port: `5432`
    - Username: `ticketmaster`
    - Password: `secret`

---

## Spring Boot — application.properties for Dev

Your Spring Boot services don't need any local `application.properties` changes —
all configuration is injected via environment variables in `docker-compose.yml`.

If you run services **outside Docker** (e.g. in IntelliJ), use these in your `application-dev.properties`:

```properties
# Event Service (ticketmaster-eventservice)
spring.datasource.url=jdbc:postgresql://localhost:5432/ticketmaster_events
spring.datasource.username=ticketmaster
spring.datasource.password=secret
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.elasticsearch.uris=http://localhost:9200
```

```properties
# Booking Service (ticketmaster-bookingservice)
spring.datasource.url=jdbc:postgresql://localhost:5432/ticketmaster_bookings
spring.datasource.username=ticketmaster
spring.datasource.password=secret
spring.data.redis.host=localhost
spring.data.redis.port=6379
services.event-service.url=http://localhost:8081
```

---

## Next.js — next.config.js output for Docker

Make sure your `next.config.js` has standalone output enabled (required for the Dockerfile):

```js
/** @type {import('next').NextConfig} */
const nextConfig = {
  output: 'standalone',
}

module.exports = nextConfig
```

---

## Startup Order

Docker Compose respects `depends_on` with healthchecks:

```
postgres ──► event-service ──► frontend
redis    ──►                ──►
postgres ──► booking-service ──► frontend
redis    ──►
elasticsearch ──► event-service
```

Elasticsearch takes ~30–60 seconds to become healthy on first boot — this is normal.
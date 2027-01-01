# Restaurant Booking API

[![CI](https://github.com/AliiDeveloper/restaurant-booking-api/actions/workflows/ci.yml/badge.svg)](https://github.com/AliiDeveloper/restaurant-booking-api/actions/workflows/ci.yml)

Table booking for a single restaurant. Customers search for a free time and book, and the API picks the table. Staff see which tables are free right now and the reservations of each day, and can cancel them.

**Stack:** Java 21, Spring Boot 4, PostgreSQL 17, Flyway, Angular 22, Docker, GitHub Actions. Tests with JUnit 5, Testcontainers and Vitest.

![Staff view: a drawing of every table, free or occupied, above the reservations of the day](docs/staff.png)

<details>
<summary>Customer view</summary>

![Search page: date, number of people and the free times for lunch and dinner](docs/search.png)

</details>

## Run it

Requirement: Docker.

```bash
docker compose up --build
```

The first build downloads everything it needs and can take a few minutes. Then open:

- Web client: http://localhost:4200 (staff view: http://localhost:4200/staff, log in with `staff` / `staff`)
- Swagger UI: http://localhost:8080/swagger-ui.html

It starts with sample tables and opening hours. The restaurant is closed on Mondays.

`docker compose down` stops it and keeps the data. Add `-v` to delete the data too.

If a port is taken, choose another one with `WEB_PORT`, `API_PORT` or `DB_PORT`, for example `DB_PORT=5433 docker compose up --build`.

## Develop

Requirements: Docker, Java 21 and Node 24.15 or later. Stop the full stack first, because it uses the same ports.

```bash
docker compose up -d --wait db   # only PostgreSQL, on localhost:5432
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo   # API on http://localhost:8080
```

The `demo` profile adds the sample data to an empty database. Leave it out to start with no data.

In another terminal:

```bash
cd frontend
npm ci
npm start   # http://localhost:4200, reloads on every change
```

## Booking rules

1. The party must fit at the largest active table.
2. A reservation lasts 90 minutes and must fit inside one opening period. It cannot span the break between lunch and dinner.
3. It must be in the future and at most 60 days ahead.
4. It starts at one of the times that the API offers: every 30 minutes from the opening time.
5. It gets the smallest active table that fits the party and is free.
6. Two confirmed reservations never overlap on the same table. One can start when the other ends.
7. It can be cancelled until 2 hours before the start.

## How it works

```mermaid
flowchart LR
    Browser --> nginx["nginx (Angular files)"]
    nginx -->|"/api"| Controllers
    subgraph API [Spring Boot API]
        Controllers --> Services
        Services --> Rules["Booking rules (no database)"]
        Services --> Repositories
    end
    Repositories --> PostgreSQL[(PostgreSQL)]
```

The code is grouped by feature: `reservation`, `table` and `openinghours`. A good place to start reading is [`ReservationService`](src/main/java/com/restaurantbooking/reservation/ReservationService.java).

### Design decisions

- **The database prevents double bookings.** Two requests can arrive together and both see the last table as free, so checking in Java is not enough. A PostgreSQL [exclusion constraint](src/main/resources/db/migration/V2__prevent_overlapping_reservations.sql) rejects the second one, and the API answers 409. [`ConcurrentBookingTest`](src/test/java/com/restaurantbooking/reservation/ConcurrentBookingTest.java) proves it with simultaneous bookings.
- **The booking rules do not touch the database.** They are plain static methods that receive everything they need, including the current time, so their unit tests are fast and simple.
- **Random codes instead of ids.** Customers have no account, so the address of a reservation must be impossible to guess. Each one has a random UUID, and its database id never leaves the API. Anyone who has the link can see and cancel that reservation.
- **Stateless staff login with HTTP Basic.** It is enough for one shared account, but on the internet it needs HTTPS. The Angular route guard is only for convenience: the API checks the credentials on every request.
- **One format for every error.** Errors use `ProblemDetail` (RFC 9457): 400 for invalid data, 401 without a valid login, 404 when something does not exist, and 409 when a rule or another reservation is in the way.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/availability?date=&partySize=` | Free start times |
| POST | `/api/reservations` | Book a table (assigned automatically) |
| GET | `/api/reservations/{code}` | Read a reservation |
| PATCH | `/api/reservations/{code}/cancel` | Cancel, until 2 hours before the start |
| GET | `/api/admin/reservations?date=` | Reservations of a day |
| GET, POST | `/api/admin/tables` | List and add tables |
| PUT | `/api/admin/tables/{id}` | Change or deactivate a table |
| GET, PUT | `/api/admin/opening-hours` | Read or replace the opening hours of the week |

The `/api/admin` endpoints need the staff account (HTTP Basic): `staff` / `staff` by default. In Swagger UI, log in with the Authorize button.

## Run the tests

```bash
./mvnw verify
```

The tests start their own PostgreSQL with Testcontainers, so Docker must be running. They cover the rules, every endpoint, the login, the database constraints and simultaneous bookings.

```bash
cd frontend
npm test -- --watch=false
```

Every push runs both test suites in GitHub Actions and starts the full stack with Docker Compose.

## Configuration

`DB_URL`, `DB_USER` and `DB_PASSWORD` override the local development defaults of the API. Docker Compose reads `DB_USER` and `DB_PASSWORD` too.

`STAFF_USER` and `STAFF_PASSWORD` set the staff account, with and without Docker Compose. Change the password before anyone else can reach the application.

## Next steps

- One account per staff member, to know who cancelled what
- A limit on failed login attempts
- Confirmation emails, and a cancel button for customers on the confirmation page
- Walk-ins: seat guests who arrive without a reservation

## How it was built

I built this project to learn Spring Boot, with Claude Code as an assistant. It wrote most of the configuration and the Angular client, and helped with the Java code and the tests. My focus is the backend.

# Restaurant Booking API

Table booking API for a single restaurant, built with Java 21, Spring Boot 4 and PostgreSQL.

A customer searches for a free time, books and gets a confirmation. The API picks the table. Staff see which tables are free right now and the reservations of each day, and can cancel them.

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

Each reservation has a random `code` (UUID). Customers need no account, so the address of a reservation must be impossible to guess.

## Run the tests

```bash
./mvnw verify
```

The tests start their own PostgreSQL with Testcontainers, so Docker must be running.

```bash
cd frontend
npm test -- --watch=false
```

## Configuration

`DB_URL`, `DB_USER` and `DB_PASSWORD` override the local development defaults of the API. Docker Compose reads `DB_USER` and `DB_PASSWORD` too.

`STAFF_USER` and `STAFF_PASSWORD` set the staff account, with and without Docker Compose. Change the password before anyone else can reach the application.

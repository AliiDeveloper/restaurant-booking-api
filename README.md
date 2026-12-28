# Restaurant Booking API

Table booking API for a single restaurant, built with Java 21, Spring Boot 4 and PostgreSQL.

> Work in progress: the API and the web client work. Running everything with one command comes next.

## Run it locally

Requirements: Java 21 and Docker.

```bash
docker compose up -d --wait   # PostgreSQL on localhost:5432
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo   # API on http://localhost:8080
```

The `demo` profile adds sample tables and opening hours to an empty database. Leave it out to start with no data.

Swagger UI: http://localhost:8080/swagger-ui.html

Then start the web client in another terminal. It needs Node 24.15 or later.

```bash
cd frontend
npm ci
npm start   # http://localhost:4200, staff view on /staff
```

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/availability?date=&partySize=` | Free start times |
| POST | `/api/reservations` | Book a table (assigned automatically) |
| GET | `/api/reservations/{id}` | Read a reservation |
| PATCH | `/api/reservations/{id}/cancel` | Cancel, until 2 hours before the start |
| GET | `/api/admin/reservations?date=` | Reservations of a day |
| GET, POST | `/api/admin/tables` | List and add tables |
| PUT | `/api/admin/tables/{id}` | Change or deactivate a table |
| GET, PUT | `/api/admin/opening-hours` | Read or replace the opening hours of the week |

There is no authentication yet, not even for the admin endpoints.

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

`DB_URL`, `DB_USER` and `DB_PASSWORD` override the local development defaults.

# Restaurant Booking API

Table booking API for a single restaurant, built with Java 21, Spring Boot 4 and PostgreSQL.

> Work in progress: the database schema and entities are ready. The booking rules and endpoints come next.

## Run it locally

Requirements: Java 21 and Docker.

```bash
docker compose up -d --wait   # PostgreSQL on localhost:5432
./mvnw spring-boot:run        # API on http://localhost:8080
```

Swagger UI: http://localhost:8080/swagger-ui.html

## Run the tests

```bash
./mvnw verify
```

The tests start their own PostgreSQL with Testcontainers, so Docker must be running.

## Configuration

`DB_URL`, `DB_USER` and `DB_PASSWORD` override the local development defaults.

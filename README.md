# pos-platform

Retail POS platform: inventory, RFID, promotions, loyalty, B2C & B2B, multi-store,
accounting and eCommerce in one Spring Boot service.

## Stack

- Java 25, Spring Boot 4.x (Maven)
- PostgreSQL 18 + Flyway migrations
- JUnit 6, Testcontainers for integration tests

## Run locally

```bash
docker compose up -d          # PostgreSQL 18 on localhost:5432
./mvnw spring-boot:run
```

- API docs: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs
- Health: http://localhost:8080/actuator/health

Configuration is environment driven: `DB_URL`, `DB_USER`, `DB_PASSWORD`,
`APP_REQUIRE_AUTH` (JWT auth on/off), `EVENTS_POLL_INTERVAL_MS`.

## Test

```bash
./mvnw verify
```

The Testcontainers integration test requires Docker and is skipped automatically
when Docker is not available.

## Container image

```bash
docker build -t pos .
docker run -p 8080:8080 -e DB_URL=jdbc:postgresql://host:5432/pos pos
```

## Auth (Keycloak)

`docker compose up -d` also starts Keycloak on http://localhost:8180 with an
imported `pos` realm (users `cashier`/`manager`/`admin`, password = username).
Run the API with auth enforced:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=keycloak
```

The JWT `roles` claim maps to ROLE_* authorities and `store_id` to the store
context. Get a token:

```bash
curl -s -X POST http://localhost:8180/realms/pos/protocol/openid-connect/token \
  -d grant_type=password -d client_id=pos-api -d client_secret=pos-api-secret \
  -d username=manager -d password=manager
```

## Observability

- Metrics: `/actuator/metrics`, Prometheus scrape: `/actuator/prometheus`
- Health (with outbox backlog details): `/actuator/health`
- Business metrics: `pos.sales.completed`, `pos.sales.returned`,
  `pos.payments.capture.queued`, `pos.outbox.pending`

## Layout

Each bounded context lives in its own package under `org.knnk.pos`
(`store`, `catalog`, `inventory`, `sales`, `promotions`, `loyalty`, `b2b`,
`accounting`, `ecommerce`, `rfid`), with shared infrastructure in `common`.
Store-scoped data carries `store_id` and requests resolve the active store from
the `X-Store-Id` header or JWT `store_id` claim.

# Hookline

Hookline delivers other companies' events to the URLs their customers registered, as signed webhooks.
It retries when an endpoint is slow or down, records every try, and can replay a failed delivery.

## What's here

| Module | What it does |
|---|---|
| `hookline-domain` | Shared value types: `TenantId`, `EndpointId`, `EventId` and `EndpointUrl`. Plain Java records that validate themselves. |
| `ingest-service` | Spring Boot service on Postgres. Tenants register the endpoints that receive their events. |

Built with Java 25, Spring Boot 4.2, Spring Data JPA, PostgreSQL, Liquibase and Testcontainers.

## Run it

Needs Java 25 and Docker. Maven comes with the repo (`./mvnw`).

```sh
cp .env.example .env            # then set your own password in .env
docker compose up -d            # Postgres on 127.0.0.1:5432
./mvnw -pl ingest-service spring-boot:run
```

ingest-service listens on `127.0.0.1:8080`. Two sample tenants are created on the first start:
`11111111-1111-1111-1111-111111111111` (Acme Billing) and `22222222-2222-2222-2222-222222222222` (Globex Shop).

```sh
T=11111111-1111-1111-1111-111111111111
curl -s -X POST localhost:8080/v1/endpoints -H "X-Tenant-Id: $T" -H 'Content-Type: application/json' \
  -d '{"url": "https://example.com/hooks", "description": "test"}'
```

Tests use Testcontainers, so Docker must be running: `./mvnw verify`.

## The API

Until login is added, the tenant comes from an `X-Tenant-Id` header. Every query is scoped to that tenant.
Errors come back as `application/problem+json`.

| Request | What it does |
|---|---|
| `POST /v1/endpoints` | Register `{url, description}`. The URL is normalized and must be `https` (`http://localhost` is allowed for tests). Returns 201 and a signing secret, shown only this once. |
| `GET /v1/endpoints?page=&size=&sort=` | This tenant's endpoints, paged, newest first by default. |
| `GET /v1/endpoints/{id}` | One endpoint. 404 if it belongs to another tenant. |

# Shortly (URL Shortener Backend)

Shortly is a Spring Boot backend service that shortens long URLs, redirects users with low latency, tracks analytics, supports custom aliases and expiration, and includes basic abuse prevention via rate limiting.

## Tech Stack

- Java 17
- Spring Boot 3.5.x
- Spring Web
- Spring Data JPA
- Hibernate
- H2 (current local runtime DB)
- Maven
- Swagger/OpenAPI (`springdoc-openapi`)

## Current Status

Implemented:

- Create short URL (`POST /api/links`)
- Redirect by alias (`GET /{alias}`)
- Link analytics (`GET /api/links/{alias}/stats`)
- Custom alias support
- Expiry support
- Basic per-IP rate limiting on create endpoint
- Swagger API documentation + Swagger UI
- Unit and integration tests

Planned next:

- Redis cache for redirect lookups
- Batched/async analytics updates
- PostgreSQL + production deployment profile

## Project Structure

```text
src/main/java/cto/shortly/shortner
├── config
├── controller
├── dto
├── exception
├── model
├── rateLimit
├── repository
├── service
└── util
```

## How It Works

1. `POST /api/links` validates URL and alias, stores link, returns short URL.
2. `GET /{alias}` resolves alias, validates expiry, increments clicks, returns `302 Location`.
3. `GET /api/links/{alias}/stats` returns clicks and lifecycle metadata.

Alias generation uses Base62 encoding from database ID when `customAlias` is not provided.

## API Reference

### 1) Create Short URL

`POST /api/links`

Request:

```json
{
  "originalUrl": "https://example.com/very/long/url",
  "customAlias": "gojo123",
  "expiryDate": "2026-12-31T23:59:59"
}
```

Notes:

- `originalUrl` is required and must be `http` or `https`.
- `customAlias` is optional.
- `expiryDate` is optional and uses format `yyyy-MM-dd'T'HH:mm:ss` (interpreted as UTC).

Success response (`201`):

```json
{
  "shortUrl": "http://localhost:8080/gojo123",
  "alias": "gojo123",
  "expiryDate": "2026-12-31T23:59:59Z",
  "createdAt": "2026-02-16T15:50:00Z"
}
```

Possible errors:

- `400` invalid input
- `409` alias already exists
- `429` rate limit exceeded

### 2) Redirect

`GET /{alias}`

Behavior:

- Returns `302 Found`
- Sets `Location` header to original URL
- Increments click count
- Updates `lastAccessedAt`

Possible errors:

- `404` alias not found
- `410` alias expired

### 3) Stats

`GET /api/links/{alias}/stats`

Success response (`200`):

```json
{
  "alias": "gojo123",
  "totalClicks": 12,
  "createdAt": "2026-02-16T15:50:00Z",
  "expiryDate": "2026-12-31T23:59:59Z",
  "lastAccessedAt": "2026-02-16T16:10:30Z"
}
```

Possible errors:

- `404` alias not found

## Swagger / OpenAPI

After starting the app:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Validation Rules

- URL must be absolute and include host
- Allowed schemes: `http`, `https`
- Alias pattern: `^[A-Za-z0-9_-]{3,32}$`
- Expiry must be a future timestamp

## Rate Limiting

Current implementation:

- Endpoint: `POST /api/links`
- Limit: `100 requests / minute / IP`
- Strategy: in-memory sliding window

For multi-instance deployments, move this to Redis.

## Database Model

Entity: `links`

- `id` (PK)
- `original_url` (text, required)
- `alias` (unique)
- `created_at`
- `expiry_date` (nullable)
- `click_count`
- `last_accessed_at` (nullable)
- `is_active`

Indexes:

- unique on `alias`
- index on `expiry_date`
- index on `created_at`

## Local Development

### Prerequisites

- Java 17+
- Maven 3.9+

### Run

```bash
mvn spring-boot:run
```

Default port: `8080`

### Test

```bash
mvn test
```

## Configuration

Current `application.properties` is configured for local H2 in-memory database and JPA auto-update.

Important properties:

- `server.port=8080`
- `spring.datasource.url=jdbc:h2:mem:shortner...`
- `spring.jpa.hibernate.ddl-auto=update`
- `springdoc.swagger-ui.path=/swagger-ui.html`

## Design Notes

- Current Phase 1 prioritizes correctness and clean API behavior.
- Click updates are synchronous for now.
- Phase 2 will introduce Redis read-through caching for redirect performance.
- Phase 3 will move click counting to Redis + periodic DB flush to avoid DB write hotspots.

## Example cURL

Create:

```bash
curl -X POST http://localhost:8080/api/links \
  -H "Content-Type: application/json" \
  -d "{\"originalUrl\":\"https://example.com/very/long/url\",\"customAlias\":\"gojo123\"}"
```

Redirect:

```bash
curl -i http://localhost:8080/gojo123
```

Stats:

```bash
curl http://localhost:8080/api/links/gojo123/stats
```

## Roadmap

1. Phase 1: Core APIs, validation, stats, basic rate limiting, docs (completed)
2. Phase 2: Redis caching + low-latency redirect path
3. Phase 3: Async analytics pipeline
4. Phase 4: Security hardening and abuse protection
5. Phase 5: Horizontal scalability + production infra


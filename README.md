# Reading List Service

A REST API for tracking books you want to read, are reading, or have finished. Books live in a local catalog, optionally enriched via the Google Books API.

## Tech stack

Java 25, Spring Boot 4, Spring Security (JWT resource server), Spring Data JPA, PostgreSQL, Gradle.

## Prerequisites

- JDK 25
- Docker (for the local Postgres instance)

## Setup

1. Clone the repo.
2. Copy `.env.example` to `.env` and fill in `JWT_SECRET` (required — generate one with `openssl rand -base64 32`). `GOOGLE_BOOKS_API_KEY` is optional; see [Google Books integration](#google-books-integration-optional) below.
3. Start Postgres:
   ```
   docker compose up -d
   ```
4. Run the app:
   ```
   ./gradlew bootRun
   ```

The app starts on `http://localhost:8080`. The database schema is created automatically on first startup (`src/main/resources/db/schema.sql`) — no manual migration step needed.

## API docs

- Interactive Swagger UI: http://localhost:8080/swagger-ui/index.html
- Raw OpenAPI spec: http://localhost:8080/v3/api-docs

## Authentication

1. Register: `POST /api/auth/register` with `{"username": "...", "password": "..."}`
2. Log in: `POST /api/auth/login` with the same body — returns `{"token": "<jwt>"}`
3. Send the token as `Authorization: Bearer <jwt>` on subsequent requests (in Swagger UI's "Authorize" button, paste just the token — no `Bearer` prefix needed there).

New users get the `USER` role by default. There's no self-service way to become an `ADMIN` — promote a user manually:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your-username';
```

Log in again after the change; the role is baked into the JWT at login time, so an existing token won't reflect it.

## Roles & permissions

| Endpoint | Access |
|---|---|
| `GET /api/books`, `GET /api/books/{isbn}` | Public |
| `POST /api/books`, `DELETE /api/books/{isbn}` | ADMIN only |
| `POST /api/auth/register`, `POST /api/auth/login` | Public |
| `/api/reading-list/**` | Any authenticated user, scoped to their own list |

## Google Books integration (optional)

`GET /api/books/{isbn}` checks the local catalog first. If the book isn't found there and `GOOGLE_BOOKS_API_KEY` is set, it falls back to the Google Books API and caches the result for future lookups. Without a key, the fallback is skipped and the endpoint returns `404` for anything not already in the local catalog.

## CORS

Cross-origin requests are allowed from `http://localhost:4200` by default (a typical local Angular dev server). Override with the `CORS_ALLOWED_ORIGINS` env var (comma-separated for multiple origins) if your frontend runs elsewhere.

## Running tests

```
./gradlew test
```

Tests run against an in-memory H2 database and don't require Postgres, `.env`, or any external services.

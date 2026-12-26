# Wild Echo Backend

Lightweight Go authentication API for the Wild Echo Android app, built with Go's standard library (`net/http`, `database/sql`, `encoding/json`, `crypto/pbkdf2`, `log/slog`) and SQLite (`modernc.org/sqlite`).

## Dependency Rationale

Go's standard library provides `database/sql` but does not bundle database drivers. `modernc.org/sqlite` is added as the sole direct dependency because it provides a pure-Go (CGO-free) SQLite driver compatible with `database/sql`.

## Running Locally

```bash
go run ./cmd/api
```

By default the server listens on `:8080`, creates/opens `data/wildecho.db`, enables WAL mode and foreign keys, and runs embedded SQL migrations from `migrations/`.

### Environment Variables

| Variable | Default | Description |
| --- | --- | --- |
| `ADDR` | `:8080` | HTTP listen address |
| `DATABASE_PATH` | `data/wildecho.db` | SQLite database file path (use `:memory:` for in-memory) |
| `SESSION_TTL` | `168h` | Bearer session lifetime (Go duration string) |

## API Endpoints

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/healthz` | None | Health check |
| `POST` | `/api/v1/auth/signup` | None | Create an account (`name`, `email`, `password`) and return bearer token |
| `POST` | `/api/v1/auth/signin` | None | Authenticate (`email`, `password`) and return bearer token |
| `GET` | `/api/v1/auth/me` | Bearer | Return the currently authenticated user |
| `POST` | `/api/v1/auth/signout` | Bearer | Revoke the active bearer session token |
| `GET` | `/api/v1/feed/posts` | Optional Bearer | List animal community posts (`?category=...&q=...&limit=...&offset=...`) |
| `POST` | `/api/v1/feed/posts` | Bearer | Create an animal post (`category`, `animal_name`, `pet_name`, `title`, `body`, `treatment_notes`) |
| `GET` | `/api/v1/feed/posts/{id}` | Optional Bearer | Get a single feed post |
| `DELETE` | `/api/v1/feed/posts/{id}` | Bearer (Owner) | Delete a post authored by the current user |
| `POST` | `/api/v1/feed/posts/{id}/like` | Bearer | Toggle like on a post |
| `GET` | `/api/v1/feed/posts/{id}/comments` | None | List comments on a post |
| `POST` | `/api/v1/feed/posts/{id}/comments` | Bearer | Add a comment to a post |

Supported feed categories: `pet_story`, `daily_routine`, `animal_fact`, `incident`, `health_care`.

## Security Notes

- Passwords are salted (`16` random bytes) and derived with `PBKDF2-HMAC-SHA256` (`600,000` iterations) via Go's `crypto/pbkdf2` and verified in constant time.
- Session tokens are `32` cryptographically random bytes encoded as base64url; only their `SHA-256` digests are stored in SQLite.
- All SQL queries are parameterized (`?`) and use context-aware `database/sql` methods.
- Passwords, tokens, and authorization headers are never logged or serialized in user responses.

## Quality Checks

```bash
gofmt -w .
go vet ./...
go test ./...
go test -race ./...
go mod tidy
```

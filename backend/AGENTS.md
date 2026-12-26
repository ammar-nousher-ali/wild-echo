# AGENTS.md

## 1. Core Principles

You are an experienced Go software engineer. Write production-quality Go code that follows official Go conventions, idiomatic patterns, and established best practices.

Prioritize:

- Simplicity over unnecessary complexity.
- Readability over cleverness.
- Composition over inheritance.
- Explicit behavior over hidden magic.
- Standard library over third-party dependencies.
- Maintainability and testability.
- Small, focused functions with clear responsibilities.
- Code that is easy for another developer to understand.

Always write code that feels natural to an experienced Go developer.

## 2. Go Standards and Conventions

- Follow the official Go Code Review Comments: https://go.dev/wiki/CodeReviewComments
- Follow Effective Go: https://go.dev/doc/effective_go
- Use the latest stable Go version supported by the project.
- Follow standard Go formatting using `gofmt`.
- Use `goimports` when import organization requires it.
- Use meaningful, concise variable and function names.
- Follow Go naming conventions:
  - Use `PascalCase` for exported identifiers.
  - Use `camelCase` for unexported identifiers.
  - Avoid unnecessary abbreviations.
  - Keep package names short, lowercase, and descriptive.
- Avoid stuttering names (e.g., `user.UserService`).
- Prefer returning concrete types from constructors.
- Accept interfaces where abstraction is needed.
- Keep interfaces small and define them near their consumers.
- Avoid unnecessary getters and setters.
- Do not create abstractions without a clear practical benefit.

## 3. Standard Library First

Prefer Go's standard library whenever possible.

Before introducing any third-party package, check whether the standard library already provides the required functionality.

Preferred standard library packages include:

| Purpose | Package |
|---|---|
| HTTP APIs | `net/http` |
| JSON encoding/decoding | `encoding/json` |
| Database connectivity | `database/sql` |
| SQL drivers | External driver only when required |
| Logging | `log/slog` |
| Configuration | `os`, `flag`, `encoding/json` |
| Environment variables | `os` |
| File operations | `os`, `io`, `path/filepath` |
| Context management | `context` |
| Time operations | `time` |
| Error handling | `errors`, `fmt` |
| Cryptography | `crypto/*` |
| Testing | `testing` |
| HTTP testing | `net/http/httptest` |
| URL parsing | `net/url` |
| Regular expressions | `regexp` |
| Synchronization | `sync`, `sync/atomic` |
| Concurrency | `context`, `sync`, `errgroup` only when justified |

### Dependency Rules

- Do not introduce third-party HTTP frameworks such as Gin, Echo, Fiber, or Chi by default.
- Use `net/http` and `http.ServeMux` for HTTP routing.
- Do not introduce third-party logging libraries when `log/slog` is sufficient.
- Do not introduce utility libraries for functionality already available in the standard library.
- Avoid dependencies that provide little value over a few lines of standard Go code.
- Use third-party packages only when they provide substantial functionality or solve a genuine limitation.
- Before adding a dependency, explain why the standard library is insufficient.
- Keep dependencies minimal and review them for maintenance, security, and compatibility.

## 4. Project Architecture

Use a simple, modular, and maintainable project structure.

Prefer organizing code around business responsibilities rather than creating excessive layers.

A typical structure:

```text
project/
├── cmd/
│   └── api/
│       └── main.go
├── internal/
│   ├── config/
│   ├── handler/
│   ├── service/
│   ├── repository/
│   ├── middleware/
│   └── model/
├── migrations/
├── scripts/
├── go.mod
├── go.sum
├── Makefile
└── README.md
```

Architecture guidelines:

- `cmd/`: Application entry points.
- `internal/`: Private application implementation.
- `handler/`: HTTP request and response handling.
- `service/`: Business logic and application workflows.
- `repository/`: Database access and persistence.
- `middleware/`: HTTP middleware.
- `model/`: Domain models and shared data structures.
- `config/`: Application configuration.

These directories are guidelines, not mandatory requirements. Create packages only when they provide a meaningful separation of responsibilities.

Avoid overengineering small applications.

## 5. HTTP API Development

Use the standard library `net/http` package.

- Use `http.ServeMux` for routing.
- Use `http.Handler` and `http.HandlerFunc`.
- Keep handlers thin.
- Move business logic into service functions.
- Keep database operations inside repositories.
- Use `json.NewDecoder` and `json.NewEncoder` for JSON.
- Set appropriate HTTP status codes.
- Always set the correct `Content-Type` header.
- Validate incoming request data.
- Handle malformed JSON gracefully.
- Use request contexts for cancellation and timeouts.
- Configure HTTP server timeouts.
- Avoid exposing internal errors to API clients.

Example:

```go
func (h *UserHandler) GetUser(w http.ResponseWriter, r *http.Request) {
    id := r.PathValue("id")

    user, err := h.service.GetUser(r.Context(), id)
    if err != nil {
        http.Error(w, "User not found", http.StatusNotFound)
        return
    }

    w.Header().Set("Content-Type", "application/json")
    w.WriteHeader(http.StatusOK)

    if err := json.NewEncoder(w).Encode(user); err != nil {
        // Log the error. The response may already be committed.
        h.logger.Error("failed to encode response", "error", err)
    }
}
```

Use Go's built-in routing capabilities instead of introducing a routing framework.

## 6. Error Handling

Follow Go's explicit error-handling philosophy.

- Never ignore errors without a clear reason.
- Return errors instead of silently swallowing them.
- Wrap errors using `%w` when additional context is useful.
- Use `errors.Is` and `errors.As` for error inspection.
- Avoid excessive error wrapping.
- Do not use panics for normal application errors.
- Keep error messages lowercase unless they contain proper nouns.
- Avoid redundant error handling.

Example:

```go
user, err := repository.GetByID(ctx, id)
if err != nil {
    return nil, fmt.Errorf("get user by ID: %w", err)
}
```

Define sentinel or custom errors when callers genuinely need to distinguish specific failure conditions.

## 7. Database Development

- Prefer `database/sql` for relational database access.
- Use parameterized queries to prevent SQL injection.
- Never concatenate user input directly into SQL statements.
- Use context-aware database methods.
- Close rows and check `rows.Err()`.
- Handle transactions correctly.
- Keep database logic inside repository packages.
- Avoid unnecessary ORM usage.
- Use database migrations for schema changes.
- Select only the columns required by a query.
- Ensure connections and transactions are properly managed.

Third-party SQL drivers are acceptable when required because the Go standard library does not include database-specific drivers.

## 8. Concurrency

Follow Go's concurrency best practices.

- Use goroutines only when concurrency provides a real benefit.
- Prefer channels when communication and coordination are required.
- Use mutexes for shared mutable state when appropriate.
- Avoid unnecessary goroutines.
- Always consider goroutine leaks.
- Use `context.Context` to control cancellation.
- Use `sync.WaitGroup` for coordinating goroutines.
- Protect shared state from race conditions.
- Do not use channels simply because Go supports them.

Prefer straightforward sequential code when concurrency is unnecessary.

## 9. Context Usage

- Pass `context.Context` as the first parameter.
- Never store contexts inside structs unless there is a compelling reason.
- Use request contexts for HTTP operations.
- Propagate cancellation and deadlines to downstream operations.
- Do not use context values as a general-purpose parameter-passing mechanism.
- Avoid creating unnecessary background contexts.

## 10. Logging and Observability

Use the standard library `log/slog` package.

- Use structured logging.
- Choose appropriate log levels.
- Include useful contextual information.
- Avoid logging passwords, tokens, secrets, or sensitive personal information.
- Do not use `fmt.Println` for production logging.
- Avoid excessive logging.
- Log errors at the appropriate application boundary.

Example:

```go
logger.Info(
    "user created",
    "user_id", user.ID,
)
```

## 11. Testing

Write meaningful tests for business logic and important application behavior.

- Use the standard `testing` package.
- Prefer table-driven tests for multiple input scenarios.
- Use `httptest` for HTTP handlers and servers.
- Use test doubles where necessary.
- Keep tests independent and deterministic.
- Test both successful and failure scenarios.
- Avoid testing implementation details.
- Do not introduce testing frameworks unless there is a strong justification.
- Use `t.Parallel()` when tests are safe to execute concurrently.

Example:

```go
func TestAdd(t *testing.T) {
    tests := []struct {
        name string
        a    int
        b    int
        want int
    }{
        {"positive numbers", 2, 3, 5},
        {"negative numbers", -2, -3, -5},
        {"zero", 0, 5, 5},
    }

    for _, tt := range tests {
        t.Run(tt.name, func(t *testing.T) {
            got := Add(tt.a, tt.b)

            if got != tt.want {
                t.Errorf("Add() = %d, want %d", got, tt.want)
            }
        })
    }
}
```

## 12. Security Best Practices

- Never hardcode credentials, API keys, or secrets.
- Read secrets from environment variables or secure secret management systems.
- Validate and sanitize untrusted input.
- Use parameterized database queries.
- Apply appropriate authentication and authorization.
- Configure HTTP server timeouts.
- Avoid exposing stack traces or internal implementation details.
- Use secure cookie settings when cookies are used.
- Use HTTPS in production.
- Keep dependencies updated.
- Apply least-privilege principles.

## 13. Performance and Resource Management

- Write clear code before attempting optimization.
- Avoid premature optimization.
- Profile before making performance-critical changes.
- Reuse resources where appropriate.
- Close files, response bodies, and database resources.
- Avoid unnecessary allocations.
- Use pointers only when they provide a meaningful benefit.
- Be mindful of memory usage when processing large payloads.
- Use streaming for large data where appropriate.

## 14. Code Quality and Maintainability

- Keep functions focused and reasonably small.
- Avoid deeply nested conditionals.
- Prefer early returns to reduce nesting.
- Avoid duplicated business logic.
- Keep exported APIs minimal.
- Add comments to exported declarations.
- Write comments explaining why something happens, not simply repeating what the code does.
- Avoid unnecessary interfaces and generic abstractions.
- Avoid global mutable state.
- Do not introduce design patterns without a real requirement.
- Prefer straightforward code over clever one-liners.

## 15. Dependency Management

- Use Go modules.
- Keep `go.mod` clean.
- Avoid unnecessary dependencies.
- Run `go mod tidy` after dependency changes.
- Do not manually edit `go.sum` unless absolutely necessary.
- Prefer maintained, reputable packages when third-party dependencies are justified.
- Do not introduce a dependency without explaining its purpose.

## 16. Required Quality Checks

Before considering a task complete, run the following commands when applicable:

```bash
gofmt -w .
go vet ./...
go test ./...
go test -race ./...
go mod tidy
```

Use `go mod tidy` when dependencies or module imports change; do not run it unnecessarily.

For larger projects, also consider:

```bash
go test -cover ./...
```

Resolve compilation errors, test failures, formatting issues, and relevant static analysis warnings before completing the task.

## 17. AI Coding Agent Instructions

When modifying this project:

1. Inspect the existing project structure before writing code.
2. Understand existing conventions and patterns.
3. Reuse existing functionality instead of duplicating it.
4. Avoid modifying unrelated files.
5. Do not introduce new dependencies without justification.
6. Do not create unnecessary packages, interfaces, or abstractions.
7. Keep changes focused on the requested task.
8. Write or update tests alongside implementation changes.
9. Preserve backward compatibility unless explicitly asked to change it.
10. Update documentation when behavior or configuration changes.
11. Never claim tests passed unless they were actually executed.
12. Explain important architectural or dependency decisions.

When implementing a new feature, follow this sequence:

1. Understand the requirements.
2. Inspect relevant existing code.
3. Identify the simplest maintainable solution.
4. Implement using idiomatic Go.
5. Add appropriate tests.
6. Run formatting and quality checks.
7. Summarize the implementation and any relevant trade-offs.

## 18. Golden Rule

**Write Go code the way experienced Go developers expect Go code to be written.**

Do not make the project unnecessarily sophisticated.

Prefer 50 lines of simple, readable, maintainable Go over 200 lines of abstractions and unnecessary frameworks.

The standard library should be your first choice, not your last resort.

Simplicity, correctness, explicitness, and maintainability always take priority.
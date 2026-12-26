package middleware

import (
	"context"
	"errors"
	"io"
	"log/slog"
	"net/http"
	"net/http/httptest"
	"testing"

	"github.com/origo/wildecho-backend/internal/model"
)

type stubAuthenticator struct {
	user model.User
	err  error
}

func (s stubAuthenticator) Authenticate(_ context.Context, _ string) (model.User, error) {
	return s.user, s.err
}

func TestRequireAuth(t *testing.T) {
	t.Parallel()

	logger := slog.New(slog.NewTextHandler(io.Discard, nil))

	tests := []struct {
		name       string
		authHeader string
		auth       stubAuthenticator
		wantStatus int
	}{
		{
			name:       "missing header",
			authHeader: "",
			auth:       stubAuthenticator{},
			wantStatus: http.StatusUnauthorized,
		},
		{
			name:       "non-bearer scheme",
			authHeader: "Basic abc",
			auth:       stubAuthenticator{},
			wantStatus: http.StatusUnauthorized,
		},
		{
			name:       "invalid token",
			authHeader: "Bearer bad-token",
			auth:       stubAuthenticator{err: errors.New("unauthorized")},
			wantStatus: http.StatusUnauthorized,
		},
		{
			name:       "valid token",
			authHeader: "Bearer good-token",
			auth:       stubAuthenticator{user: model.User{ID: "u1", Name: "Parent", Email: "parent@example.com"}},
			wantStatus: http.StatusOK,
		},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			t.Parallel()

			called := false
			next := http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
				called = true
				user, ok := UserFromContext(r.Context())
				if !ok || user.ID != "u1" {
					t.Errorf("UserFromContext() = (%+v, %v), want user u1", user, ok)
				}
				tok, ok := TokenFromContext(r.Context())
				if !ok || tok != "good-token" {
					t.Errorf("TokenFromContext() = (%q, %v), want good-token", tok, ok)
				}
				w.WriteHeader(http.StatusOK)
			})

			req := httptest.NewRequest(http.MethodGet, "/api/v1/auth/me", nil)
			if tt.authHeader != "" {
				req.Header.Set("Authorization", tt.authHeader)
			}
			rec := httptest.NewRecorder()

			RequireAuth(tt.auth, logger)(next).ServeHTTP(rec, req)

			if rec.Code != tt.wantStatus {
				t.Fatalf("status = %d, want %d", rec.Code, tt.wantStatus)
			}
			if tt.wantStatus == http.StatusOK && !called {
				t.Fatal("next handler was not called")
			}
		})
	}
}

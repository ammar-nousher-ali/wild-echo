package handler

import (
	"bytes"
	"context"
	"encoding/json"
	"io"
	"log/slog"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/repository"
	"github.com/origo/wildecho-backend/internal/service"
)

func newTestMux(t *testing.T) *http.ServeMux {
	t.Helper()
	store, err := repository.NewSQLiteStore(context.Background(), ":memory:")
	if err != nil {
		t.Fatalf("NewSQLiteStore() error = %v", err)
	}
	t.Cleanup(func() {
		_ = store.Close()
	})
	authSvc := service.NewAuthService(store, service.NewPasswordHasher(10_000), time.Hour)
	logger := slog.New(slog.NewTextHandler(io.Discard, nil))
	h := NewAuthHandler(authSvc, logger)

	mux := http.NewServeMux()
	h.RegisterRoutes(mux)
	return mux
}

func TestAuthLifecycleHTTP(t *testing.T) {
	t.Parallel()

	mux := newTestMux(t)

	// 1. Health check.
	healthReq := httptest.NewRequest(http.MethodGet, "/healthz", nil)
	healthRec := httptest.NewRecorder()
	mux.ServeHTTP(healthRec, healthReq)
	if healthRec.Code != http.StatusOK {
		t.Fatalf("GET /healthz status = %d, want 200", healthRec.Code)
	}

	// 2. Sign up.
	signUpBody := `{"name":"Samira","email":"samira@example.com","password":"wild-password"}`
	signUpReq := httptest.NewRequest(http.MethodPost, "/api/v1/auth/signup", strings.NewReader(signUpBody))
	signUpRec := httptest.NewRecorder()
	mux.ServeHTTP(signUpRec, signUpReq)
	if signUpRec.Code != http.StatusCreated {
		t.Fatalf("POST /signup status = %d, body = %s, want 201", signUpRec.Code, signUpRec.Body.String())
	}
	if strings.Contains(signUpRec.Body.String(), "password") {
		t.Fatalf("signup response unexpectedly leaked password field: %s", signUpRec.Body.String())
	}

	var signUpResp model.AuthResponse
	if err := json.NewDecoder(signUpRec.Body).Decode(&signUpResp); err != nil {
		t.Fatalf("decode signup response: %v", err)
	}
	if signUpResp.Token == "" || signUpResp.User.Email != "samira@example.com" {
		t.Fatalf("unexpected signup response: %+v", signUpResp)
	}

	// 3. Duplicate sign up returns 409 Conflict.
	dupReq := httptest.NewRequest(http.MethodPost, "/api/v1/auth/signup", strings.NewReader(signUpBody))
	dupRec := httptest.NewRecorder()
	mux.ServeHTTP(dupRec, dupReq)
	if dupRec.Code != http.StatusConflict {
		t.Fatalf("duplicate POST /signup status = %d, want 409", dupRec.Code)
	}

	// 4. GET /me with bearer token succeeds.
	meReq := httptest.NewRequest(http.MethodGet, "/api/v1/auth/me", nil)
	meReq.Header.Set("Authorization", "Bearer "+signUpResp.Token)
	meRec := httptest.NewRecorder()
	mux.ServeHTTP(meRec, meReq)
	if meRec.Code != http.StatusOK {
		t.Fatalf("GET /me status = %d, want 200", meRec.Code)
	}

	var meResp model.UserResponse
	if err := json.NewDecoder(meRec.Body).Decode(&meResp); err != nil {
		t.Fatalf("decode /me response: %v", err)
	}
	if meResp.User.ID != signUpResp.User.ID {
		t.Fatalf("/me user ID = %q, want %q", meResp.User.ID, signUpResp.User.ID)
	}

	// 5. Sign out revokes token.
	signOutReq := httptest.NewRequest(http.MethodPost, "/api/v1/auth/signout", nil)
	signOutReq.Header.Set("Authorization", "Bearer "+signUpResp.Token)
	signOutRec := httptest.NewRecorder()
	mux.ServeHTTP(signOutRec, signOutReq)
	if signOutRec.Code != http.StatusNoContent {
		t.Fatalf("POST /signout status = %d, want 204", signOutRec.Code)
	}

	// 6. GET /me with revoked token returns 401.
	meAfterReq := httptest.NewRequest(http.MethodGet, "/api/v1/auth/me", nil)
	meAfterReq.Header.Set("Authorization", "Bearer "+signUpResp.Token)
	meAfterRec := httptest.NewRecorder()
	mux.ServeHTTP(meAfterRec, meAfterReq)
	if meAfterRec.Code != http.StatusUnauthorized {
		t.Fatalf("GET /me after signout status = %d, want 401", meAfterRec.Code)
	}

	// 7. Sign in with valid credentials succeeds.
	signInBody := `{"email":"SAMIRA@example.com","password":"wild-password"}`
	signInReq := httptest.NewRequest(http.MethodPost, "/api/v1/auth/signin", strings.NewReader(signInBody))
	signInRec := httptest.NewRecorder()
	mux.ServeHTTP(signInRec, signInReq)
	if signInRec.Code != http.StatusOK {
		t.Fatalf("POST /signin status = %d, body = %s, want 200", signInRec.Code, signInRec.Body.String())
	}
}

func TestAuthHandlerBadRequests(t *testing.T) {
	t.Parallel()

	mux := newTestMux(t)

	tests := []struct {
		name       string
		path       string
		body       string
		wantStatus int
	}{
		{
			name:       "empty signup body",
			path:       "/api/v1/auth/signup",
			body:       "",
			wantStatus: http.StatusBadRequest,
		},
		{
			name:       "malformed JSON",
			path:       "/api/v1/auth/signin",
			body:       `{"email":`,
			wantStatus: http.StatusBadRequest,
		},
		{
			name:       "unknown JSON field",
			path:       "/api/v1/auth/signin",
			body:       `{"email":"a@b.com","password":"password123","role":"admin"}`,
			wantStatus: http.StatusBadRequest,
		},
		{
			name:       "invalid credentials",
			path:       "/api/v1/auth/signin",
			body:       `{"email":"nobody@example.com","password":"password123"}`,
			wantStatus: http.StatusUnauthorized,
		},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			t.Parallel()
			req := httptest.NewRequest(http.MethodPost, tt.path, bytes.NewBufferString(tt.body))
			rec := httptest.NewRecorder()
			mux.ServeHTTP(rec, req)

			if rec.Code != tt.wantStatus {
				t.Fatalf("status = %d, body = %s, want %d", rec.Code, rec.Body.String(), tt.wantStatus)
			}
			if gotCT := rec.Header().Get("Content-Type"); !strings.HasPrefix(gotCT, "application/json") {
				t.Fatalf("Content-Type = %q, want application/json", gotCT)
			}
		})
	}
}

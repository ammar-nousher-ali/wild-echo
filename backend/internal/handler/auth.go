package handler

import (
	"context"
	"encoding/json"
	"errors"
	"io"
	"log/slog"
	"net/http"

	"github.com/origo/wildecho-backend/internal/middleware"
	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/service"
)

const maxRequestBodyBytes = 1 << 20 // 1 MiB

// AuthService defines the authentication workflows consumed by AuthHandler.
type AuthService interface {
	SignUp(ctx context.Context, req model.SignUpRequest) (service.AuthResult, error)
	SignIn(ctx context.Context, req model.SignInRequest) (service.AuthResult, error)
	Authenticate(ctx context.Context, rawToken string) (model.User, error)
	SignOut(ctx context.Context, rawToken string) error
}

// AuthHandler handles HTTP endpoints for account sign-up, sign-in, profile lookup, and sign-out.
type AuthHandler struct {
	auth   AuthService
	logger *slog.Logger
}

// NewAuthHandler creates a new AuthHandler.
func NewAuthHandler(auth AuthService, logger *slog.Logger) *AuthHandler {
	return &AuthHandler{
		auth:   auth,
		logger: logger,
	}
}

// RegisterRoutes mounts health and authentication routes on mux.
func (h *AuthHandler) RegisterRoutes(mux *http.ServeMux) {
	requireAuth := middleware.RequireAuth(h.auth, h.logger)

	mux.HandleFunc("GET /healthz", h.Health)
	mux.HandleFunc("POST /api/v1/auth/signup", h.SignUp)
	mux.HandleFunc("POST /api/v1/auth/signin", h.SignIn)
	mux.Handle("GET /api/v1/auth/me", requireAuth(http.HandlerFunc(h.Me)))
	mux.Handle("POST /api/v1/auth/signout", requireAuth(http.HandlerFunc(h.SignOut)))
}

// Health responds with a simple liveness payload.
func (h *AuthHandler) Health(w http.ResponseWriter, _ *http.Request) {
	h.writeJSON(w, http.StatusOK, map[string]string{"status": "ok"})
}

// SignUp creates a new Wild Echo account and returns a session token.
func (h *AuthHandler) SignUp(w http.ResponseWriter, r *http.Request) {
	var req model.SignUpRequest
	if err := decodeJSON(w, r, &req); err != nil {
		h.writeError(w, http.StatusBadRequest, err.Error())
		return
	}

	result, err := h.auth.SignUp(r.Context(), req)
	if err != nil {
		h.handleServiceError(w, err, "signup failed")
		return
	}

	h.logger.Info("user signed up", "user_id", result.User.ID)
	h.writeJSON(w, http.StatusCreated, model.AuthResponse{
		Token:     result.Token,
		ExpiresAt: result.ExpiresAt,
		User:      result.User,
	})
}

// SignIn verifies credentials and returns a new session token.
func (h *AuthHandler) SignIn(w http.ResponseWriter, r *http.Request) {
	var req model.SignInRequest
	if err := decodeJSON(w, r, &req); err != nil {
		h.writeError(w, http.StatusBadRequest, err.Error())
		return
	}

	result, err := h.auth.SignIn(r.Context(), req)
	if err != nil {
		h.handleServiceError(w, err, "signin failed")
		return
	}

	h.logger.Info("user signed in", "user_id", result.User.ID)
	h.writeJSON(w, http.StatusOK, model.AuthResponse{
		Token:     result.Token,
		ExpiresAt: result.ExpiresAt,
		User:      result.User,
	})
}

// Me returns the profile of the currently authenticated user.
func (h *AuthHandler) Me(w http.ResponseWriter, r *http.Request) {
	user, ok := middleware.UserFromContext(r.Context())
	if !ok {
		h.writeError(w, http.StatusUnauthorized, "authentication required")
		return
	}

	h.writeJSON(w, http.StatusOK, model.UserResponse{User: user})
}

// SignOut revokes the current bearer session token.
func (h *AuthHandler) SignOut(w http.ResponseWriter, r *http.Request) {
	token, ok := middleware.TokenFromContext(r.Context())
	if !ok {
		h.writeError(w, http.StatusUnauthorized, "authentication required")
		return
	}

	if err := h.auth.SignOut(r.Context(), token); err != nil {
		h.handleServiceError(w, err, "signout failed")
		return
	}

	if user, ok := middleware.UserFromContext(r.Context()); ok {
		h.logger.Info("user signed out", "user_id", user.ID)
	}
	w.WriteHeader(http.StatusNoContent)
}

func (h *AuthHandler) handleServiceError(w http.ResponseWriter, err error, logMsg string) {
	var validationErr *service.ValidationError
	switch {
	case errors.As(err, &validationErr):
		h.writeError(w, http.StatusBadRequest, validationErr.Message)
	case errors.Is(err, service.ErrEmailTaken):
		h.writeError(w, http.StatusConflict, service.ErrEmailTaken.Error())
	case errors.Is(err, service.ErrInvalidCredentials):
		h.writeError(w, http.StatusUnauthorized, service.ErrInvalidCredentials.Error())
	case errors.Is(err, service.ErrUnauthorized):
		h.writeError(w, http.StatusUnauthorized, service.ErrUnauthorized.Error())
	default:
		h.logger.Error(logMsg, "error", err)
		h.writeError(w, http.StatusInternalServerError, "internal server error")
	}
}

func (h *AuthHandler) writeJSON(w http.ResponseWriter, status int, payload any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(status)
	if err := json.NewEncoder(w).Encode(payload); err != nil {
		h.logger.Error("failed to encode response", "error", err)
	}
}

func (h *AuthHandler) writeError(w http.ResponseWriter, status int, message string) {
	h.writeJSON(w, status, model.ErrorResponse{Error: message})
}

func decodeJSON(w http.ResponseWriter, r *http.Request, dst any) error {
	r.Body = http.MaxBytesReader(w, r.Body, maxRequestBodyBytes)
	dec := json.NewDecoder(r.Body)
	dec.DisallowUnknownFields()

	if err := dec.Decode(dst); err != nil {
		if errors.Is(err, io.EOF) {
			return errors.New("request body is required")
		}
		var maxBytesErr *http.MaxBytesError
		if errors.As(err, &maxBytesErr) {
			return errors.New("request body is too large")
		}
		return errors.New("invalid JSON request body")
	}

	if err := dec.Decode(&struct{}{}); !errors.Is(err, io.EOF) {
		return errors.New("request body must contain a single JSON object")
	}

	return nil
}

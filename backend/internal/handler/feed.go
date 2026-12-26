package handler

import (
	"context"
	"encoding/json"
	"errors"
	"log/slog"
	"net/http"
	"strconv"

	"github.com/origo/wildecho-backend/internal/middleware"
	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/service"
)

// FeedService defines the animal feed workflows consumed by FeedHandler.
type FeedService interface {
	ListPosts(ctx context.Context, filter model.PostFilter) ([]model.Post, error)
	GetPost(ctx context.Context, postID, viewerUserID string) (model.Post, error)
	CreatePost(ctx context.Context, author model.User, req model.CreatePostRequest) (model.Post, error)
	DeletePost(ctx context.Context, postID string, author model.User) error
	ToggleLike(ctx context.Context, postID string, user model.User) (bool, int, error)
	ListComments(ctx context.Context, postID string) ([]model.Comment, error)
	AddComment(ctx context.Context, postID string, author model.User, req model.CreateCommentRequest) (model.Comment, error)
}

// FeedHandler exposes HTTP endpoints for the animal community social feed.
type FeedHandler struct {
	feed   FeedService
	auth   middleware.Authenticator
	logger *slog.Logger
}

// NewFeedHandler creates a new FeedHandler.
func NewFeedHandler(feed FeedService, auth middleware.Authenticator, logger *slog.Logger) *FeedHandler {
	return &FeedHandler{
		feed:   feed,
		auth:   auth,
		logger: logger,
	}
}

// RegisterRoutes mounts feed endpoints on mux.
func (h *FeedHandler) RegisterRoutes(mux *http.ServeMux) {
	requireAuth := middleware.RequireAuth(h.auth, h.logger)
	optionalAuth := middleware.OptionalAuth(h.auth)

	mux.Handle("GET /api/v1/feed/posts", optionalAuth(http.HandlerFunc(h.ListPosts)))
	mux.Handle("POST /api/v1/feed/posts", requireAuth(http.HandlerFunc(h.CreatePost)))
	mux.Handle("GET /api/v1/feed/posts/{id}", optionalAuth(http.HandlerFunc(h.GetPost)))
	mux.Handle("DELETE /api/v1/feed/posts/{id}", requireAuth(http.HandlerFunc(h.DeletePost)))
	mux.Handle("POST /api/v1/feed/posts/{id}/like", requireAuth(http.HandlerFunc(h.ToggleLike)))
	mux.HandleFunc("GET /api/v1/feed/posts/{id}/comments", h.ListComments)
	mux.Handle("POST /api/v1/feed/posts/{id}/comments", requireAuth(http.HandlerFunc(h.AddComment)))
}

// ListPosts returns newest-first community posts with optional category and search filtering.
func (h *FeedHandler) ListPosts(w http.ResponseWriter, r *http.Request) {
	var viewerID string
	if user, ok := middleware.UserFromContext(r.Context()); ok {
		viewerID = user.ID
	}

	query := r.URL.Query()
	limit, _ := strconv.Atoi(query.Get("limit"))
	offset, _ := strconv.Atoi(query.Get("offset"))

	posts, err := h.feed.ListPosts(r.Context(), model.PostFilter{
		Category:     query.Get("category"),
		Query:        query.Get("q"),
		ViewerUserID: viewerID,
		Limit:        limit,
		Offset:       offset,
	})
	if err != nil {
		h.handleServiceError(w, err, "list feed posts failed")
		return
	}

	h.writeJSON(w, http.StatusOK, model.FeedListResponse{Posts: posts})
}

// GetPost returns a single post by ID.
func (h *FeedHandler) GetPost(w http.ResponseWriter, r *http.Request) {
	var viewerID string
	if user, ok := middleware.UserFromContext(r.Context()); ok {
		viewerID = user.ID
	}

	post, err := h.feed.GetPost(r.Context(), r.PathValue("id"), viewerID)
	if err != nil {
		h.handleServiceError(w, err, "get feed post failed")
		return
	}

	h.writeJSON(w, http.StatusOK, model.PostResponse{Post: post})
}

// CreatePost creates a new animal post authored by the signed-in user.
func (h *FeedHandler) CreatePost(w http.ResponseWriter, r *http.Request) {
	user, ok := middleware.UserFromContext(r.Context())
	if !ok {
		h.writeError(w, http.StatusUnauthorized, "authentication required")
		return
	}

	var req model.CreatePostRequest
	if err := decodeJSON(w, r, &req); err != nil {
		h.writeError(w, http.StatusBadRequest, err.Error())
		return
	}

	post, err := h.feed.CreatePost(r.Context(), user, req)
	if err != nil {
		h.handleServiceError(w, err, "create feed post failed")
		return
	}

	h.logger.Info("feed post created", "post_id", post.ID, "user_id", user.ID, "category", post.Category)
	h.writeJSON(w, http.StatusCreated, model.PostResponse{Post: post})
}

// DeletePost deletes a post owned by the signed-in user.
func (h *FeedHandler) DeletePost(w http.ResponseWriter, r *http.Request) {
	user, ok := middleware.UserFromContext(r.Context())
	if !ok {
		h.writeError(w, http.StatusUnauthorized, "authentication required")
		return
	}

	if err := h.feed.DeletePost(r.Context(), r.PathValue("id"), user); err != nil {
		h.handleServiceError(w, err, "delete feed post failed")
		return
	}

	h.logger.Info("feed post deleted", "post_id", r.PathValue("id"), "user_id", user.ID)
	w.WriteHeader(http.StatusNoContent)
}

// ToggleLike likes or unlikes a post for the signed-in user.
func (h *FeedHandler) ToggleLike(w http.ResponseWriter, r *http.Request) {
	user, ok := middleware.UserFromContext(r.Context())
	if !ok {
		h.writeError(w, http.StatusUnauthorized, "authentication required")
		return
	}

	liked, count, err := h.feed.ToggleLike(r.Context(), r.PathValue("id"), user)
	if err != nil {
		h.handleServiceError(w, err, "toggle post like failed")
		return
	}

	h.writeJSON(w, http.StatusOK, model.LikeResponse{
		Liked:     liked,
		LikeCount: count,
	})
}

// ListComments lists all comments on a post.
func (h *FeedHandler) ListComments(w http.ResponseWriter, r *http.Request) {
	comments, err := h.feed.ListComments(r.Context(), r.PathValue("id"))
	if err != nil {
		h.handleServiceError(w, err, "list post comments failed")
		return
	}

	h.writeJSON(w, http.StatusOK, model.CommentsListResponse{Comments: comments})
}

// AddComment appends a comment by the signed-in user to a post.
func (h *FeedHandler) AddComment(w http.ResponseWriter, r *http.Request) {
	user, ok := middleware.UserFromContext(r.Context())
	if !ok {
		h.writeError(w, http.StatusUnauthorized, "authentication required")
		return
	}

	var req model.CreateCommentRequest
	if err := decodeJSON(w, r, &req); err != nil {
		h.writeError(w, http.StatusBadRequest, err.Error())
		return
	}

	comment, err := h.feed.AddComment(r.Context(), r.PathValue("id"), user, req)
	if err != nil {
		h.handleServiceError(w, err, "add post comment failed")
		return
	}

	h.writeJSON(w, http.StatusCreated, model.CommentResponse{Comment: comment})
}

func (h *FeedHandler) handleServiceError(w http.ResponseWriter, err error, logMsg string) {
	var validationErr *service.ValidationError
	switch {
	case errors.As(err, &validationErr):
		h.writeError(w, http.StatusBadRequest, validationErr.Message)
	case errors.Is(err, service.ErrPostNotFound):
		h.writeError(w, http.StatusNotFound, service.ErrPostNotFound.Error())
	case errors.Is(err, service.ErrForbidden):
		h.writeError(w, http.StatusForbidden, service.ErrForbidden.Error())
	case errors.Is(err, service.ErrUnauthorized):
		h.writeError(w, http.StatusUnauthorized, service.ErrUnauthorized.Error())
	default:
		h.logger.Error(logMsg, "error", err)
		h.writeError(w, http.StatusInternalServerError, "internal server error")
	}
}

func (h *FeedHandler) writeJSON(w http.ResponseWriter, status int, payload any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(status)
	if err := json.NewEncoder(w).Encode(payload); err != nil {
		h.logger.Error("failed to encode response", "error", err)
	}
}

func (h *FeedHandler) writeError(w http.ResponseWriter, status int, message string) {
	h.writeJSON(w, status, model.ErrorResponse{Error: message})
}

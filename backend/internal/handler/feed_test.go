package handler

import (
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

func newTestFullMux(t *testing.T) *http.ServeMux {
	t.Helper()
	store, err := repository.NewSQLiteStore(context.Background(), ":memory:")
	if err != nil {
		t.Fatalf("NewSQLiteStore() error = %v", err)
	}
	t.Cleanup(func() {
		_ = store.Close()
	})
	authSvc := service.NewAuthService(store, service.NewPasswordHasher(10_000), time.Hour)
	feedSvc := service.NewFeedService(store)
	logger := slog.New(slog.NewTextHandler(io.Discard, nil))

	mux := http.NewServeMux()
	NewAuthHandler(authSvc, logger).RegisterRoutes(mux)
	NewFeedHandler(feedSvc, authSvc, logger).RegisterRoutes(mux)
	return mux
}

func TestFeedLifecycleHTTP(t *testing.T) {
	t.Parallel()

	mux := newTestFullMux(t)

	// 1. Anonymous user can browse empty feed.
	listReq := httptest.NewRequest(http.MethodGet, "/api/v1/feed/posts", nil)
	listRec := httptest.NewRecorder()
	mux.ServeHTTP(listRec, listReq)
	if listRec.Code != http.StatusOK {
		t.Fatalf("GET /feed/posts status = %d, want 200", listRec.Code)
	}

	// 2. Anonymous user cannot create a post.
	unauthCreate := httptest.NewRequest(http.MethodPost, "/api/v1/feed/posts", strings.NewReader(`{}`))
	unauthRec := httptest.NewRecorder()
	mux.ServeHTTP(unauthRec, unauthCreate)
	if unauthRec.Code != http.StatusUnauthorized {
		t.Fatalf("unauthenticated POST /feed/posts status = %d, want 401", unauthRec.Code)
	}

	// 3. Sign up to obtain a bearer token.
	signUpReq := httptest.NewRequest(
		http.MethodPost,
		"/api/v1/auth/signup",
		strings.NewReader(`{"name":"Maya","email":"maya@example.com","password":"password123"}`),
	)
	signUpRec := httptest.NewRecorder()
	mux.ServeHTTP(signUpRec, signUpReq)
	if signUpRec.Code != http.StatusCreated {
		t.Fatalf("POST /signup status = %d, want 201", signUpRec.Code)
	}
	var authResp model.AuthResponse
	if err := json.NewDecoder(signUpRec.Body).Decode(&authResp); err != nil {
		t.Fatalf("decode signup response: %v", err)
	}

	// 4. Create a Health & Care post.
	createBody := `{
		"category": "health_care",
		"animal_name": "Cat",
		"pet_name": "Olive",
		"title": "Recovering from a mild ear infection",
		"body": "Olive started tilting her head after our balcony play session. Our vet prescribed ear drops.",
		"treatment_notes": "Administered vet-prescribed drops twice daily for 7 days and kept ears dry."
	}`
	createReq := httptest.NewRequest(http.MethodPost, "/api/v1/feed/posts", strings.NewReader(createBody))
	createReq.Header.Set("Authorization", "Bearer "+authResp.Token)
	createRec := httptest.NewRecorder()
	mux.ServeHTTP(createRec, createReq)
	if createRec.Code != http.StatusCreated {
		t.Fatalf("POST /feed/posts status = %d, body = %s, want 201", createRec.Code, createRec.Body.String())
	}
	var postResp model.PostResponse
	if err := json.NewDecoder(createRec.Body).Decode(&postResp); err != nil {
		t.Fatalf("decode post response: %v", err)
	}
	postID := postResp.Post.ID

	// 5. Like the post.
	likeReq := httptest.NewRequest(http.MethodPost, "/api/v1/feed/posts/"+postID+"/like", nil)
	likeReq.Header.Set("Authorization", "Bearer "+authResp.Token)
	likeRec := httptest.NewRecorder()
	mux.ServeHTTP(likeRec, likeReq)
	if likeRec.Code != http.StatusOK {
		t.Fatalf("POST /like status = %d, want 200", likeRec.Code)
	}
	var likeResp model.LikeResponse
	if err := json.NewDecoder(likeRec.Body).Decode(&likeResp); err != nil {
		t.Fatalf("decode like response: %v", err)
	}
	if !likeResp.Liked || likeResp.LikeCount != 1 {
		t.Fatalf("like response = %+v, want liked=true count=1", likeResp)
	}

	// 6. Add and list comments.
	commentReq := httptest.NewRequest(
		http.MethodPost,
		"/api/v1/feed/posts/"+postID+"/comments",
		strings.NewReader(`{"body":"So glad Olive is feeling better!"}`),
	)
	commentReq.Header.Set("Authorization", "Bearer "+authResp.Token)
	commentRec := httptest.NewRecorder()
	mux.ServeHTTP(commentRec, commentReq)
	if commentRec.Code != http.StatusCreated {
		t.Fatalf("POST /comments status = %d, body = %s, want 201", commentRec.Code, commentRec.Body.String())
	}

	getCommentsReq := httptest.NewRequest(http.MethodGet, "/api/v1/feed/posts/"+postID+"/comments", nil)
	getCommentsRec := httptest.NewRecorder()
	mux.ServeHTTP(getCommentsRec, getCommentsReq)
	if getCommentsRec.Code != http.StatusOK {
		t.Fatalf("GET /comments status = %d, want 200", getCommentsRec.Code)
	}
	var commentsResp model.CommentsListResponse
	if err := json.NewDecoder(getCommentsRec.Body).Decode(&commentsResp); err != nil {
		t.Fatalf("decode comments response: %v", err)
	}
	if len(commentsResp.Comments) != 1 {
		t.Fatalf("comments count = %d, want 1", len(commentsResp.Comments))
	}

	// 7. Authenticated list returns liked_by_me = true and comment_count = 1.
	authListReq := httptest.NewRequest(http.MethodGet, "/api/v1/feed/posts?category=health_care&q=olive", nil)
	authListReq.Header.Set("Authorization", "Bearer "+authResp.Token)
	authListRec := httptest.NewRecorder()
	mux.ServeHTTP(authListRec, authListReq)
	if authListRec.Code != http.StatusOK {
		t.Fatalf("GET /feed/posts filtered status = %d, want 200", authListRec.Code)
	}
	var feedList model.FeedListResponse
	if err := json.NewDecoder(authListRec.Body).Decode(&feedList); err != nil {
		t.Fatalf("decode feed list: %v", err)
	}
	if len(feedList.Posts) != 1 || !feedList.Posts[0].LikedByMe || feedList.Posts[0].CommentCount != 1 {
		t.Fatalf("unexpected feed list: %+v", feedList.Posts)
	}

	// 8. Delete post as author.
	delReq := httptest.NewRequest(http.MethodDelete, "/api/v1/feed/posts/"+postID, nil)
	delReq.Header.Set("Authorization", "Bearer "+authResp.Token)
	delRec := httptest.NewRecorder()
	mux.ServeHTTP(delRec, delReq)
	if delRec.Code != http.StatusNoContent {
		t.Fatalf("DELETE /feed/posts/{id} status = %d, want 204", delRec.Code)
	}
}

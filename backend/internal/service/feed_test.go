package service

import (
	"context"
	"errors"
	"testing"
	"time"

	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/repository"
)

func newTestFeedFixture(t *testing.T) (*AuthService, *FeedService) {
	t.Helper()
	store, err := repository.NewSQLiteStore(context.Background(), ":memory:")
	if err != nil {
		t.Fatalf("NewSQLiteStore() error = %v", err)
	}
	t.Cleanup(func() {
		_ = store.Close()
	})
	authSvc := NewAuthService(store, NewPasswordHasher(10_000), time.Hour)
	feedSvc := NewFeedService(store)
	return authSvc, feedSvc
}

func TestFeedServiceValidation(t *testing.T) {
	t.Parallel()

	ctx := context.Background()
	authSvc, feedSvc := newTestFeedFixture(t)

	author, err := authSvc.SignUp(ctx, model.SignUpRequest{
		Name:     "Maya",
		Email:    "maya@example.com",
		Password: "password123",
	})
	if err != nil {
		t.Fatalf("SignUp() error = %v", err)
	}

	tests := []struct {
		name string
		req  model.CreatePostRequest
	}{
		{
			name: "invalid category",
			req: model.CreatePostRequest{
				Category:   "random_topic",
				AnimalName: "Dog",
				Title:      "Walk in the park",
				Body:       "A wonderful walk in the morning sun.",
			},
		},
		{
			name: "short animal name",
			req: model.CreatePostRequest{
				Category:   model.CategoryPetStory,
				AnimalName: "A",
				Title:      "Walk in the park",
				Body:       "A wonderful walk in the morning sun.",
			},
		},
		{
			name: "short title",
			req: model.CreatePostRequest{
				Category:   model.CategoryPetStory,
				AnimalName: "Dog",
				Title:      "Hi",
				Body:       "A wonderful walk in the morning sun.",
			},
		},
		{
			name: "short body",
			req: model.CreatePostRequest{
				Category:   model.CategoryHealthCare,
				AnimalName: "Cat",
				Title:      "Ear drops",
				Body:       "Too short",
			},
		},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			t.Parallel()
			_, err := feedSvc.CreatePost(ctx, author.User, tt.req)
			var validationErr *ValidationError
			if !errors.As(err, &validationErr) {
				t.Fatalf("CreatePost() error = %v, want *ValidationError", err)
			}
		})
	}
}

func TestFeedServicePostLikeCommentDeleteFlow(t *testing.T) {
	t.Parallel()

	ctx := context.Background()
	authSvc, feedSvc := newTestFeedFixture(t)

	alice, err := authSvc.SignUp(ctx, model.SignUpRequest{
		Name:     "Alice",
		Email:    "alice@example.com",
		Password: "password123",
	})
	if err != nil {
		t.Fatalf("SignUp(alice) error = %v", err)
	}
	bob, err := authSvc.SignUp(ctx, model.SignUpRequest{
		Name:     "Bob",
		Email:    "bob@example.com",
		Password: "password123",
	})
	if err != nil {
		t.Fatalf("SignUp(bob) error = %v", err)
	}

	post, err := feedSvc.CreatePost(ctx, alice.User, model.CreatePostRequest{
		Category:       model.CategoryHealthCare,
		AnimalName:     "Dog",
		PetName:        "Biscuit",
		Title:          "Cleared up seasonal paw allergy",
		Body:           "Biscuit kept chewing his paws after walking through wet grass every morning.",
		TreatmentNotes: "Vet recommended lukewarm paw rinses and medicated wipes for 10 days.",
	})
	if err != nil {
		t.Fatalf("CreatePost() error = %v", err)
	}

	// Bob likes and comments.
	liked, count, err := feedSvc.ToggleLike(ctx, post.ID, bob.User)
	if err != nil || !liked || count != 1 {
		t.Fatalf("ToggleLike(on) = (%v, %d, %v), want (true, 1, nil)", liked, count, err)
	}

	comment, err := feedSvc.AddComment(ctx, post.ID, bob.User, model.CreateCommentRequest{
		Body: "Thanks for sharing! Warm paw rinses helped our pup too.",
	})
	if err != nil {
		t.Fatalf("AddComment() error = %v", err)
	}
	if comment.AuthorName != "Bob" {
		t.Fatalf("comment.AuthorName = %q, want Bob", comment.AuthorName)
	}

	// Filter by category and search term.
	posts, err := feedSvc.ListPosts(ctx, model.PostFilter{
		Category:     model.CategoryHealthCare,
		Query:        "biscuit",
		ViewerUserID: bob.User.ID,
	})
	if err != nil {
		t.Fatalf("ListPosts() error = %v", err)
	}
	if len(posts) != 1 || !posts[0].LikedByMe || posts[0].LikeCount != 1 || posts[0].CommentCount != 1 {
		t.Fatalf("ListPosts() = %+v, want 1 post with liked_by_me=true, like_count=1, comment_count=1", posts)
	}

	// Bob cannot delete Alice's post.
	if err := feedSvc.DeletePost(ctx, post.ID, bob.User); !errors.Is(err, ErrForbidden) {
		t.Fatalf("DeletePost(other user) error = %v, want ErrForbidden", err)
	}

	// Toggle like off.
	liked, count, err = feedSvc.ToggleLike(ctx, post.ID, bob.User)
	if err != nil || liked || count != 0 {
		t.Fatalf("ToggleLike(off) = (%v, %d, %v), want (false, 0, nil)", liked, count, err)
	}

	// Alice deletes her own post.
	if err := feedSvc.DeletePost(ctx, post.ID, alice.User); err != nil {
		t.Fatalf("DeletePost(owner) error = %v", err)
	}
	if _, err := feedSvc.GetPost(ctx, post.ID, alice.User.ID); !errors.Is(err, ErrPostNotFound) {
		t.Fatalf("GetPost() after delete error = %v, want ErrPostNotFound", err)
	}
}

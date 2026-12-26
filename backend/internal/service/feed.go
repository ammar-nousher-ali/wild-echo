package service

import (
	"context"
	"errors"
	"fmt"
	"strings"
	"time"
	"unicode/utf8"

	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/repository"
)

var (
	// ErrPostNotFound is returned when a requested feed post does not exist.
	ErrPostNotFound = errors.New("post not found")
	// ErrForbidden is returned when a user tries to delete another user's post.
	ErrForbidden = errors.New("you can only delete your own posts")
)

// FeedStore defines the persistence operations required by FeedService.
type FeedStore interface {
	CreatePost(ctx context.Context, post model.Post) error
	ListPosts(ctx context.Context, filter model.PostFilter) ([]model.Post, error)
	GetPostByID(ctx context.Context, postID, viewerUserID string) (model.Post, error)
	DeletePost(ctx context.Context, postID, authorID string) error
	ToggleLike(ctx context.Context, postID, userID string) (bool, int, error)
	ListComments(ctx context.Context, postID string) ([]model.Comment, error)
	CreateComment(ctx context.Context, comment model.Comment) error
	CountPosts(ctx context.Context) (int, error)
}

// FeedService implements the animal community feed workflows.
type FeedService struct {
	store FeedStore
	now   func() time.Time
}

// NewFeedService constructs a FeedService backed by store.
func NewFeedService(store FeedStore) *FeedService {
	return &FeedService{
		store: store,
		now:   func() time.Time { return time.Now().UTC() },
	}
}

// ListPosts returns newest-first posts matching optional category and search query filters.
func (s *FeedService) ListPosts(ctx context.Context, filter model.PostFilter) ([]model.Post, error) {
	category := strings.TrimSpace(filter.Category)
	if category != "" && !model.IsValidFeedCategory(category) {
		return nil, &ValidationError{Message: "invalid feed category"}
	}
	filter.Category = category
	filter.Query = strings.TrimSpace(filter.Query)

	posts, err := s.store.ListPosts(ctx, filter)
	if err != nil {
		return nil, fmt.Errorf("list posts: %w", err)
	}
	return posts, nil
}

// GetPost returns a single post by ID.
func (s *FeedService) GetPost(ctx context.Context, postID, viewerUserID string) (model.Post, error) {
	id := strings.TrimSpace(postID)
	if id == "" {
		return model.Post{}, ErrPostNotFound
	}
	post, err := s.store.GetPostByID(ctx, id, viewerUserID)
	if err != nil {
		if errors.Is(err, repository.ErrPostNotFound) {
			return model.Post{}, ErrPostNotFound
		}
		return model.Post{}, fmt.Errorf("get post: %w", err)
	}
	return post, nil
}

// CreatePost validates and stores a new animal community post authored by user.
func (s *FeedService) CreatePost(ctx context.Context, author model.User, req model.CreatePostRequest) (model.Post, error) {
	category := strings.TrimSpace(req.Category)
	animalName := strings.TrimSpace(req.AnimalName)
	petName := strings.TrimSpace(req.PetName)
	title := strings.TrimSpace(req.Title)
	body := strings.TrimSpace(req.Body)
	treatmentNotes := strings.TrimSpace(req.TreatmentNotes)

	if !model.IsValidFeedCategory(category) {
		return model.Post{}, &ValidationError{
			Message: "category must be one of pet_story, daily_routine, animal_fact, incident, or health_care",
		}
	}
	if err := validateLength("animal_name", animalName, 2, 50); err != nil {
		return model.Post{}, err
	}
	if petName != "" {
		if err := validateLength("pet_name", petName, 1, 40); err != nil {
			return model.Post{}, err
		}
	}
	if err := validateLength("title", title, 3, 120); err != nil {
		return model.Post{}, err
	}
	if err := validateLength("body", body, 10, 2000); err != nil {
		return model.Post{}, err
	}
	if treatmentNotes != "" {
		if err := validateLength("treatment_notes", treatmentNotes, 3, 1000); err != nil {
			return model.Post{}, err
		}
	}

	postID, err := generateHexID(16)
	if err != nil {
		return model.Post{}, fmt.Errorf("generate post ID: %w", err)
	}

	post := model.Post{
		ID:             postID,
		AuthorID:       author.ID,
		AuthorName:     author.Name,
		Category:       category,
		AnimalName:     animalName,
		PetName:        petName,
		Title:          title,
		Body:           body,
		TreatmentNotes: treatmentNotes,
		CreatedAt:      s.now(),
	}

	if err := s.store.CreatePost(ctx, post); err != nil {
		return model.Post{}, fmt.Errorf("create post: %w", err)
	}
	return post, nil
}

// DeletePost removes a post if author owns it.
func (s *FeedService) DeletePost(ctx context.Context, postID string, author model.User) error {
	id := strings.TrimSpace(postID)
	if id == "" {
		return ErrPostNotFound
	}
	err := s.store.DeletePost(ctx, id, author.ID)
	if err != nil {
		switch {
		case errors.Is(err, repository.ErrPostNotFound):
			return ErrPostNotFound
		case errors.Is(err, repository.ErrPostForbidden):
			return ErrForbidden
		default:
			return fmt.Errorf("delete post: %w", err)
		}
	}
	return nil
}

// ToggleLike toggles the authenticated user's like on postID.
func (s *FeedService) ToggleLike(ctx context.Context, postID string, user model.User) (bool, int, error) {
	id := strings.TrimSpace(postID)
	if id == "" {
		return false, 0, ErrPostNotFound
	}
	liked, count, err := s.store.ToggleLike(ctx, id, user.ID)
	if err != nil {
		if errors.Is(err, repository.ErrPostNotFound) {
			return false, 0, ErrPostNotFound
		}
		return false, 0, fmt.Errorf("toggle like: %w", err)
	}
	return liked, count, nil
}

// ListComments returns all comments for postID ordered oldest-first.
func (s *FeedService) ListComments(ctx context.Context, postID string) ([]model.Comment, error) {
	id := strings.TrimSpace(postID)
	if id == "" {
		return nil, ErrPostNotFound
	}
	comments, err := s.store.ListComments(ctx, id)
	if err != nil {
		if errors.Is(err, repository.ErrPostNotFound) {
			return nil, ErrPostNotFound
		}
		return nil, fmt.Errorf("list comments: %w", err)
	}
	return comments, nil
}

// AddComment validates and persists a comment authored by user on postID.
func (s *FeedService) AddComment(ctx context.Context, postID string, author model.User, req model.CreateCommentRequest) (model.Comment, error) {
	id := strings.TrimSpace(postID)
	if id == "" {
		return model.Comment{}, ErrPostNotFound
	}

	body := strings.TrimSpace(req.Body)
	if err := validateLength("comment", body, 1, 500); err != nil {
		return model.Comment{}, err
	}

	commentID, err := generateHexID(16)
	if err != nil {
		return model.Comment{}, fmt.Errorf("generate comment ID: %w", err)
	}

	comment := model.Comment{
		ID:         commentID,
		PostID:     id,
		AuthorID:   author.ID,
		AuthorName: author.Name,
		Body:       body,
		CreatedAt:  s.now(),
	}

	if err := s.store.CreateComment(ctx, comment); err != nil {
		if errors.Is(err, repository.ErrPostNotFound) {
			return model.Comment{}, ErrPostNotFound
		}
		return model.Comment{}, fmt.Errorf("create comment: %w", err)
	}

	return comment, nil
}

// SeedSamplePostsIfEmpty inserts starter animal community posts when the feed table has no rows.
func (s *FeedService) SeedSamplePostsIfEmpty(ctx context.Context, author model.User) (int, error) {
	count, err := s.store.CountPosts(ctx)
	if err != nil {
		return 0, err
	}
	if count > 0 {
		return 0, nil
	}

	baseTime := s.now()
	samples := []model.CreatePostRequest{
		{
			Category:   model.CategoryPetStory,
			AnimalName: "Dog",
			PetName:    "Milo",
			Title:      "Milo finally learned to wait by the garden gate",
			Body:       "Our golden retriever puppy used to sprint straight into the flower beds every morning. After three weeks of gentle sit-and-wait practice before breakfast, he now sits politely and listens for the backyard robins first.",
		},
		{
			Category:   model.CategoryDailyRoutine,
			AnimalName: "Cat",
			PetName:    "Olive",
			Title:      "Our calm evening wind-down schedule for an indoor cat",
			Body:       "6:30 PM feather-wand play for 15 minutes, 6:50 PM wet dinner, 7:15 PM brushing by the window, and lights dimmed by 8:30 PM. Sticking to the play-eat-groom rhythm cut down midnight zoomies almost completely.",
		},
		{
			Category:   model.CategoryAnimalFact,
			AnimalName: "Owl",
			Title:      "Why owls fly in near-total silence",
			Body:       "Owls have comb-like serrations along the leading edge of their primary feathers that break up air turbulence, plus velvety down on top of the wings that absorbs sound—letting them hear tiny rustles even in flight.",
		},
		{
			Category:       model.CategoryIncident,
			AnimalName:     "Hedgehog",
			Title:          "Spotted a dehydrated hedgehog near our patio—what helped",
			Body:           "During a warm afternoon we noticed a hedgehog wandering out in daylight near our garden hose. We placed a shallow dish of fresh water in the shade, kept pets indoors, and called a local wildlife rescue for guidance.",
			TreatmentNotes: "Offered plain fresh water in a shallow saucer (never milk) and a quiet shaded box while waiting for the wildlife rehabilitator to examine it.",
		},
		{
			Category:       model.CategoryHealthCare,
			AnimalName:     "Dog",
			PetName:        "Biscuit",
			Title:          "How we handled seasonal itchy paws and ear redness",
			Body:           "Biscuit started licking his front paws nonstop after grassy park walks in spring and began shaking his head. Our veterinarian diagnosed mild grass-pollen dermatitis and an early yeast ear irritation.",
			TreatmentNotes: "Vet prescribed a gentle ear cleanser twice weekly for 14 days and medicated paw wipes after every walk. Rinsing paws with lukewarm water after outdoor play stopped flare-ups within a week.",
		},
	}

	inserted := 0
	for i, req := range samples {
		postID, err := generateHexID(16)
		if err != nil {
			return inserted, fmt.Errorf("generate sample post ID: %w", err)
		}
		post := model.Post{
			ID:             postID,
			AuthorID:       author.ID,
			AuthorName:     author.Name,
			Category:       req.Category,
			AnimalName:     req.AnimalName,
			PetName:        req.PetName,
			Title:          req.Title,
			Body:           req.Body,
			TreatmentNotes: req.TreatmentNotes,
			CreatedAt:      baseTime.Add(-time.Duration(len(samples)-i) * time.Hour),
		}
		if err := s.store.CreatePost(ctx, post); err != nil {
			return inserted, fmt.Errorf("seed sample post %d: %w", i, err)
		}
		inserted++
	}

	return inserted, nil
}

func validateLength(field, value string, minLen, maxLen int) error {
	n := utf8.RuneCountInString(value)
	if n < minLen {
		return &ValidationError{Message: fmt.Sprintf("%s must be at least %d characters", field, minLen)}
	}
	if n > maxLen {
		return &ValidationError{Message: fmt.Sprintf("%s must be %d characters or fewer", field, maxLen)}
	}
	return nil
}

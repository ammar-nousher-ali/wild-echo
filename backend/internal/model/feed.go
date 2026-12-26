package model

import "time"

// Allowed feed post categories.
const (
	CategoryPetStory     = "pet_story"
	CategoryDailyRoutine = "daily_routine"
	CategoryAnimalFact   = "animal_fact"
	CategoryIncident     = "incident"
	CategoryHealthCare   = "health_care"
)

// IsValidFeedCategory reports whether category is a supported animal feed category.
func IsValidFeedCategory(category string) bool {
	switch category {
	case CategoryPetStory,
		CategoryDailyRoutine,
		CategoryAnimalFact,
		CategoryIncident,
		CategoryHealthCare:
		return true
	default:
		return false
	}
}

// Post represents an animal community feed entry with engagement counts.
type Post struct {
	ID             string    `json:"id"`
	AuthorID       string    `json:"author_id"`
	AuthorName     string    `json:"author_name"`
	Category       string    `json:"category"`
	AnimalName     string    `json:"animal_name"`
	PetName        string    `json:"pet_name,omitempty"`
	Title          string    `json:"title"`
	Body           string    `json:"body"`
	TreatmentNotes string    `json:"treatment_notes,omitempty"`
	LikeCount      int       `json:"like_count"`
	CommentCount   int       `json:"comment_count"`
	LikedByMe      bool      `json:"liked_by_me"`
	CreatedAt      time.Time `json:"created_at"`
}

// Comment represents a user comment on a community feed post.
type Comment struct {
	ID         string    `json:"id"`
	PostID     string    `json:"post_id"`
	AuthorID   string    `json:"author_id"`
	AuthorName string    `json:"author_name"`
	Body       string    `json:"body"`
	CreatedAt  time.Time `json:"created_at"`
}

// PostFilter defines query filters when listing feed posts.
type PostFilter struct {
	Category     string
	Query        string
	ViewerUserID string
	Limit        int
	Offset       int
}

// CreatePostRequest is the payload accepted by POST /api/v1/feed/posts.
type CreatePostRequest struct {
	Category       string `json:"category"`
	AnimalName     string `json:"animal_name"`
	PetName        string `json:"pet_name"`
	Title          string `json:"title"`
	Body           string `json:"body"`
	TreatmentNotes string `json:"treatment_notes"`
}

// CreateCommentRequest is the payload accepted by POST /api/v1/feed/posts/{id}/comments.
type CreateCommentRequest struct {
	Body string `json:"body"`
}

// FeedListResponse wraps a slice of feed posts.
type FeedListResponse struct {
	Posts []Post `json:"posts"`
}

// PostResponse wraps a single feed post.
type PostResponse struct {
	Post Post `json:"post"`
}

// LikeResponse reports the updated like state after toggling a like.
type LikeResponse struct {
	Liked     bool `json:"liked"`
	LikeCount int  `json:"like_count"`
}

// CommentsListResponse wraps a slice of post comments.
type CommentsListResponse struct {
	Comments []Comment `json:"comments"`
}

// CommentResponse wraps a newly created comment.
type CommentResponse struct {
	Comment Comment `json:"comment"`
}

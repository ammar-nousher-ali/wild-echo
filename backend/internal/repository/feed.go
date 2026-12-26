package repository

import (
	"context"
	"database/sql"
	"errors"
	"fmt"
	"strings"
	"time"

	"github.com/origo/wildecho-backend/internal/model"
)

var (
	// ErrPostNotFound indicates no feed post matched the requested ID.
	ErrPostNotFound = errors.New("post not found")
	// ErrPostForbidden indicates the user does not own the target post.
	ErrPostForbidden = errors.New("you can only modify your own posts")
)

// CreatePost inserts a new animal community post into SQLite.
func (s *SQLiteStore) CreatePost(ctx context.Context, post model.Post) error {
	const query = `
		INSERT INTO posts (id, author_id, category, animal_name, pet_name, title, body, treatment_notes, created_at)
		VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
	`
	_, err := s.db.ExecContext(
		ctx,
		query,
		post.ID,
		post.AuthorID,
		post.Category,
		post.AnimalName,
		post.PetName,
		post.Title,
		post.Body,
		post.TreatmentNotes,
		post.CreatedAt.UTC().Format(time.RFC3339Nano),
	)
	if err != nil {
		return fmt.Errorf("insert post: %w", err)
	}
	return nil
}

// ListPosts returns newest-first posts filtered by optional category and text search.
func (s *SQLiteStore) ListPosts(ctx context.Context, filter model.PostFilter) ([]model.Post, error) {
	limit := filter.Limit
	if limit <= 0 || limit > 100 {
		limit = 30
	}
	offset := filter.Offset
	if offset < 0 {
		offset = 0
	}

	var (
		clauses []string
		args    = []any{filter.ViewerUserID}
	)

	if filter.Category != "" {
		clauses = append(clauses, "p.category = ?")
		args = append(args, filter.Category)
	}

	if q := strings.TrimSpace(filter.Query); q != "" {
		pattern := "%" + strings.ToLower(q) + "%"
		clauses = append(
			clauses,
			"(LOWER(p.title) LIKE ? OR LOWER(p.body) LIKE ? OR LOWER(p.animal_name) LIKE ? OR LOWER(p.pet_name) LIKE ? OR LOWER(p.treatment_notes) LIKE ?)",
		)
		args = append(args, pattern, pattern, pattern, pattern, pattern)
	}

	whereSQL := ""
	if len(clauses) > 0 {
		whereSQL = "WHERE " + strings.Join(clauses, " AND ")
	}

	query := fmt.Sprintf(`
		SELECT
			p.id,
			p.author_id,
			u.name,
			p.category,
			p.animal_name,
			p.pet_name,
			p.title,
			p.body,
			p.treatment_notes,
			(SELECT COUNT(*) FROM post_likes pl WHERE pl.post_id = p.id) AS like_count,
			(SELECT COUNT(*) FROM post_comments pc WHERE pc.post_id = p.id) AS comment_count,
			CASE WHEN ? != '' AND EXISTS (
				SELECT 1 FROM post_likes pl WHERE pl.post_id = p.id AND pl.user_id = ?
			) THEN 1 ELSE 0 END AS liked_by_me,
			p.created_at
		FROM posts p
		INNER JOIN users u ON u.id = p.author_id
		%s
		ORDER BY p.created_at DESC
		LIMIT ? OFFSET ?
	`, whereSQL)

	finalArgs := make([]any, 0, len(args)+3)
	finalArgs = append(finalArgs, filter.ViewerUserID, filter.ViewerUserID)
	finalArgs = append(finalArgs, args[1:]...)
	finalArgs = append(finalArgs, limit, offset)

	rows, err := s.db.QueryContext(ctx, query, finalArgs...)
	if err != nil {
		return nil, fmt.Errorf("list posts: %w", err)
	}
	defer func() {
		_ = rows.Close()
	}()

	posts := make([]model.Post, 0)
	for rows.Next() {
		post, err := scanPost(rows)
		if err != nil {
			return nil, err
		}
		posts = append(posts, post)
	}
	if err := rows.Err(); err != nil {
		return nil, fmt.Errorf("iterate posts: %w", err)
	}

	return posts, nil
}

// GetPostByID fetches a single post along with counts and whether viewerUserID liked it.
func (s *SQLiteStore) GetPostByID(ctx context.Context, postID, viewerUserID string) (model.Post, error) {
	const query = `
		SELECT
			p.id,
			p.author_id,
			u.name,
			p.category,
			p.animal_name,
			p.pet_name,
			p.title,
			p.body,
			p.treatment_notes,
			(SELECT COUNT(*) FROM post_likes pl WHERE pl.post_id = p.id) AS like_count,
			(SELECT COUNT(*) FROM post_comments pc WHERE pc.post_id = p.id) AS comment_count,
			CASE WHEN ? != '' AND EXISTS (
				SELECT 1 FROM post_likes pl WHERE pl.post_id = p.id AND pl.user_id = ?
			) THEN 1 ELSE 0 END AS liked_by_me,
			p.created_at
		FROM posts p
		INNER JOIN users u ON u.id = p.author_id
		WHERE p.id = ?
	`
	row := s.db.QueryRowContext(ctx, query, viewerUserID, viewerUserID, postID)
	post, err := scanPost(row)
	if errors.Is(err, sql.ErrNoRows) {
		return model.Post{}, ErrPostNotFound
	}
	if err != nil {
		return model.Post{}, err
	}
	return post, nil
}

// DeletePost removes a post if it exists and is owned by authorID.
func (s *SQLiteStore) DeletePost(ctx context.Context, postID, authorID string) error {
	var ownerID string
	err := s.db.QueryRowContext(ctx, `SELECT author_id FROM posts WHERE id = ?`, postID).Scan(&ownerID)
	if errors.Is(err, sql.ErrNoRows) {
		return ErrPostNotFound
	}
	if err != nil {
		return fmt.Errorf("lookup post owner: %w", err)
	}
	if ownerID != authorID {
		return ErrPostForbidden
	}

	if _, err := s.db.ExecContext(ctx, `DELETE FROM posts WHERE id = ?`, postID); err != nil {
		return fmt.Errorf("delete post: %w", err)
	}
	return nil
}

// ToggleLike adds or removes a user's like on a post in a single transaction.
func (s *SQLiteStore) ToggleLike(ctx context.Context, postID, userID string) (bool, int, error) {
	tx, err := s.db.BeginTx(ctx, nil)
	if err != nil {
		return false, 0, fmt.Errorf("begin toggle like tx: %w", err)
	}
	defer func() {
		_ = tx.Rollback()
	}()

	var exists int
	if err := tx.QueryRowContext(ctx, `SELECT 1 FROM posts WHERE id = ?`, postID).Scan(&exists); err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			return false, 0, ErrPostNotFound
		}
		return false, 0, fmt.Errorf("verify post exists: %w", err)
	}

	var alreadyLiked int
	err = tx.QueryRowContext(
		ctx,
		`SELECT 1 FROM post_likes WHERE post_id = ? AND user_id = ?`,
		postID,
		userID,
	).Scan(&alreadyLiked)

	var liked bool
	switch {
	case err == nil:
		if _, err := tx.ExecContext(
			ctx,
			`DELETE FROM post_likes WHERE post_id = ? AND user_id = ?`,
			postID,
			userID,
		); err != nil {
			return false, 0, fmt.Errorf("delete like: %w", err)
		}
		liked = false
	case errors.Is(err, sql.ErrNoRows):
		if _, err := tx.ExecContext(
			ctx,
			`INSERT INTO post_likes (post_id, user_id, created_at) VALUES (?, ?, ?)`,
			postID,
			userID,
			time.Now().UTC().Format(time.RFC3339Nano),
		); err != nil {
			return false, 0, fmt.Errorf("insert like: %w", err)
		}
		liked = true
	default:
		return false, 0, fmt.Errorf("check existing like: %w", err)
	}

	var likeCount int
	if err := tx.QueryRowContext(ctx, `SELECT COUNT(*) FROM post_likes WHERE post_id = ?`, postID).Scan(&likeCount); err != nil {
		return false, 0, fmt.Errorf("count likes: %w", err)
	}

	if err := tx.Commit(); err != nil {
		return false, 0, fmt.Errorf("commit toggle like tx: %w", err)
	}

	return liked, likeCount, nil
}

// ListComments returns all comments on postID ordered oldest-first.
func (s *SQLiteStore) ListComments(ctx context.Context, postID string) ([]model.Comment, error) {
	var exists int
	if err := s.db.QueryRowContext(ctx, `SELECT 1 FROM posts WHERE id = ?`, postID).Scan(&exists); err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			return nil, ErrPostNotFound
		}
		return nil, fmt.Errorf("verify post exists: %w", err)
	}

	const query = `
		SELECT c.id, c.post_id, c.author_id, u.name, c.body, c.created_at
		FROM post_comments c
		INNER JOIN users u ON u.id = c.author_id
		WHERE c.post_id = ?
		ORDER BY c.created_at ASC
	`
	rows, err := s.db.QueryContext(ctx, query, postID)
	if err != nil {
		return nil, fmt.Errorf("list comments: %w", err)
	}
	defer func() {
		_ = rows.Close()
	}()

	comments := make([]model.Comment, 0)
	for rows.Next() {
		var (
			c             model.Comment
			createdAtText string
		)
		if err := rows.Scan(&c.ID, &c.PostID, &c.AuthorID, &c.AuthorName, &c.Body, &createdAtText); err != nil {
			return nil, fmt.Errorf("scan comment: %w", err)
		}
		c.CreatedAt, err = time.Parse(time.RFC3339Nano, createdAtText)
		if err != nil {
			return nil, fmt.Errorf("parse comment created_at: %w", err)
		}
		comments = append(comments, c)
	}
	if err := rows.Err(); err != nil {
		return nil, fmt.Errorf("iterate comments: %w", err)
	}

	return comments, nil
}

// CreateComment appends a new comment to an existing post.
func (s *SQLiteStore) CreateComment(ctx context.Context, comment model.Comment) error {
	var exists int
	if err := s.db.QueryRowContext(ctx, `SELECT 1 FROM posts WHERE id = ?`, comment.PostID).Scan(&exists); err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			return ErrPostNotFound
		}
		return fmt.Errorf("verify post exists: %w", err)
	}

	const query = `
		INSERT INTO post_comments (id, post_id, author_id, body, created_at)
		VALUES (?, ?, ?, ?, ?)
	`
	_, err := s.db.ExecContext(
		ctx,
		query,
		comment.ID,
		comment.PostID,
		comment.AuthorID,
		comment.Body,
		comment.CreatedAt.UTC().Format(time.RFC3339Nano),
	)
	if err != nil {
		return fmt.Errorf("insert comment: %w", err)
	}
	return nil
}

// CountPosts returns the total number of posts in SQLite (used for idempotent dev seeding).
func (s *SQLiteStore) CountPosts(ctx context.Context) (int, error) {
	var count int
	if err := s.db.QueryRowContext(ctx, `SELECT COUNT(*) FROM posts`).Scan(&count); err != nil {
		return 0, fmt.Errorf("count posts: %w", err)
	}
	return count, nil
}

type rowScanner interface {
	Scan(dest ...any) error
}

func scanPost(scanner rowScanner) (model.Post, error) {
	var (
		post          model.Post
		likedInt      int
		createdAtText string
	)
	err := scanner.Scan(
		&post.ID,
		&post.AuthorID,
		&post.AuthorName,
		&post.Category,
		&post.AnimalName,
		&post.PetName,
		&post.Title,
		&post.Body,
		&post.TreatmentNotes,
		&post.LikeCount,
		&post.CommentCount,
		&likedInt,
		&createdAtText,
	)
	if err != nil {
		return model.Post{}, err
	}
	post.LikedByMe = likedInt == 1
	post.CreatedAt, err = time.Parse(time.RFC3339Nano, createdAtText)
	if err != nil {
		return model.Post{}, fmt.Errorf("parse post created_at: %w", err)
	}
	return post, nil
}

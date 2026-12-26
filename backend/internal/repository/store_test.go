package repository

import (
	"context"
	"errors"
	"path/filepath"
	"testing"
	"time"

	"github.com/origo/wildecho-backend/internal/model"
)

func TestSQLiteStoreCreateAndReloadFromDisk(t *testing.T) {
	t.Parallel()

	ctx := context.Background()
	dbPath := filepath.Join(t.TempDir(), "wildecho.db")

	store, err := NewSQLiteStore(ctx, dbPath)
	if err != nil {
		t.Fatalf("NewSQLiteStore() error = %v", err)
	}

	user := model.User{
		ID:           "user-1",
		Name:         "Maya",
		Email:        "maya@example.com",
		PasswordHash: "pbkdf2_sha256$1000$salt$hash",
		CreatedAt:    time.Now().UTC().Truncate(time.Second),
	}
	if err := store.CreateUser(ctx, user); err != nil {
		t.Fatalf("CreateUser() error = %v", err)
	}

	if err := store.CreateUser(ctx, model.User{
		ID:           "user-2",
		Name:         "Maya 2",
		Email:        "MAYA@EXAMPLE.COM",
		PasswordHash: "other-hash",
		CreatedAt:    time.Now().UTC(),
	}); !errors.Is(err, ErrUserExists) {
		t.Fatalf("duplicate CreateUser() error = %v, want ErrUserExists", err)
	}

	session := model.Session{
		TokenHash: "hash-123",
		UserID:    user.ID,
		CreatedAt: time.Now().UTC().Truncate(time.Second),
		ExpiresAt: time.Now().UTC().Add(time.Hour).Truncate(time.Second),
	}
	if err := store.CreateSession(ctx, session); err != nil {
		t.Fatalf("CreateSession() error = %v", err)
	}

	if err := store.Close(); err != nil {
		t.Fatalf("Close() error = %v", err)
	}

	// Reopen the same SQLite database file to verify persistence and idempotent migrations.
	reloaded, err := NewSQLiteStore(ctx, dbPath)
	if err != nil {
		t.Fatalf("NewSQLiteStore(reload) error = %v", err)
	}
	t.Cleanup(func() {
		_ = reloaded.Close()
	})

	gotUser, err := reloaded.GetUserByEmail(ctx, "  MAYA@example.com ")
	if err != nil {
		t.Fatalf("GetUserByEmail() error = %v", err)
	}
	if gotUser.ID != user.ID || gotUser.PasswordHash != user.PasswordHash {
		t.Fatalf("reloaded user = %+v, want ID=%s and preserved password hash", gotUser, user.ID)
	}

	gotByID, err := reloaded.GetUserByID(ctx, user.ID)
	if err != nil {
		t.Fatalf("GetUserByID() error = %v", err)
	}
	if gotByID.Email != user.Email {
		t.Fatalf("GetUserByID() email = %q, want %q", gotByID.Email, user.Email)
	}

	gotSession, err := reloaded.GetSessionByTokenHash(ctx, session.TokenHash)
	if err != nil {
		t.Fatalf("GetSessionByTokenHash() error = %v", err)
	}
	if gotSession.UserID != user.ID {
		t.Fatalf("reloaded session UserID = %q, want %q", gotSession.UserID, user.ID)
	}

	if err := reloaded.DeleteSession(ctx, session.TokenHash); err != nil {
		t.Fatalf("DeleteSession() error = %v", err)
	}
	if _, err := reloaded.GetSessionByTokenHash(ctx, session.TokenHash); !errors.Is(err, ErrSessionNotFound) {
		t.Fatalf("GetSessionByTokenHash() after delete error = %v, want ErrSessionNotFound", err)
	}
}

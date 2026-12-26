package repository

import (
	"context"
	"database/sql"
	"errors"
	"fmt"
	"io/fs"
	"os"
	"path/filepath"
	"sort"
	"strings"
	"time"

	_ "modernc.org/sqlite"

	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/migrations"
)

var (
	// ErrUserExists indicates an account with the same email already exists.
	ErrUserExists = errors.New("user already exists")
	// ErrUserNotFound indicates no user matched the lookup key.
	ErrUserNotFound = errors.New("user not found")
	// ErrSessionNotFound indicates no active session matched the token hash.
	ErrSessionNotFound = errors.New("session not found")
)

const (
	sqliteConstraint           = 19
	sqliteConstraintPrimaryKey = 1555
	sqliteConstraintUnique     = 2067
)

// SQLiteStore implements user and session persistence using database/sql and SQLite.
type SQLiteStore struct {
	db *sql.DB
}

// NewSQLiteStore opens the SQLite database at dsn (use ":memory:" for an in-memory database),
// configures SQLite connection settings, and applies pending SQL migrations.
func NewSQLiteStore(ctx context.Context, dsn string) (*SQLiteStore, error) {
	if dsn == "" {
		dsn = ":memory:"
	}

	isMemory := dsn == ":memory:" || strings.HasPrefix(dsn, "file::memory:")
	if !isMemory {
		dir := filepath.Dir(dsn)
		if dir != "" && dir != "." {
			if err := os.MkdirAll(dir, 0o700); err != nil {
				return nil, fmt.Errorf("create database directory: %w", err)
			}
		}
	}

	db, err := sql.Open("sqlite", dsn)
	if err != nil {
		return nil, fmt.Errorf("open sqlite database: %w", err)
	}

	// SQLite serializes writes; a single pooled connection avoids SQLITE_BUSY errors
	// and keeps ":memory:" databases bound to one shared connection.
	db.SetMaxOpenConns(1)
	db.SetMaxIdleConns(1)

	if err := db.PingContext(ctx); err != nil {
		_ = db.Close()
		return nil, fmt.Errorf("ping sqlite database: %w", err)
	}

	store := &SQLiteStore{db: db}
	if err := store.configure(ctx, !isMemory); err != nil {
		_ = db.Close()
		return nil, err
	}
	if err := store.migrate(ctx); err != nil {
		_ = db.Close()
		return nil, err
	}

	return store, nil
}

// Close releases the underlying database connection pool.
func (s *SQLiteStore) Close() error {
	if s.db == nil {
		return nil
	}
	return s.db.Close()
}

// CreateUser inserts a new user record if the email is not already registered.
func (s *SQLiteStore) CreateUser(ctx context.Context, user model.User) error {
	const query = `
		INSERT INTO users (id, name, email, password_hash, created_at)
		VALUES (?, ?, ?, ?, ?)
	`
	_, err := s.db.ExecContext(
		ctx,
		query,
		user.ID,
		user.Name,
		normalizeEmailKey(user.Email),
		user.PasswordHash,
		user.CreatedAt.UTC().Format(time.RFC3339Nano),
	)
	if err != nil {
		if isUniqueConstraintError(err) {
			return ErrUserExists
		}
		return fmt.Errorf("insert user: %w", err)
	}
	return nil
}

// GetUserByEmail looks up a user by email address (case-insensitive).
func (s *SQLiteStore) GetUserByEmail(ctx context.Context, email string) (model.User, error) {
	const query = `
		SELECT id, name, email, password_hash, created_at
		FROM users
		WHERE email = ? COLLATE NOCASE
	`
	return s.scanUser(s.db.QueryRowContext(ctx, query, normalizeEmailKey(email)))
}

// GetUserByID looks up a user by its unique identifier.
func (s *SQLiteStore) GetUserByID(ctx context.Context, id string) (model.User, error) {
	const query = `
		SELECT id, name, email, password_hash, created_at
		FROM users
		WHERE id = ?
	`
	return s.scanUser(s.db.QueryRowContext(ctx, query, id))
}

// CreateSession inserts a new bearer session record keyed by its SHA-256 token hash.
func (s *SQLiteStore) CreateSession(ctx context.Context, session model.Session) error {
	const query = `
		INSERT INTO sessions (token_hash, user_id, created_at, expires_at)
		VALUES (?, ?, ?, ?)
	`
	_, err := s.db.ExecContext(
		ctx,
		query,
		session.TokenHash,
		session.UserID,
		session.CreatedAt.UTC().Format(time.RFC3339Nano),
		session.ExpiresAt.UTC().Format(time.RFC3339Nano),
	)
	if err != nil {
		return fmt.Errorf("insert session: %w", err)
	}
	return nil
}

// GetSessionByTokenHash retrieves a session by its SHA-256 token hash.
func (s *SQLiteStore) GetSessionByTokenHash(ctx context.Context, tokenHash string) (model.Session, error) {
	const query = `
		SELECT token_hash, user_id, created_at, expires_at
		FROM sessions
		WHERE token_hash = ?
	`
	var (
		session       model.Session
		createdAtText string
		expiresAtText string
	)
	err := s.db.QueryRowContext(ctx, query, tokenHash).Scan(
		&session.TokenHash,
		&session.UserID,
		&createdAtText,
		&expiresAtText,
	)
	if errors.Is(err, sql.ErrNoRows) {
		return model.Session{}, ErrSessionNotFound
	}
	if err != nil {
		return model.Session{}, fmt.Errorf("query session: %w", err)
	}

	session.CreatedAt, err = time.Parse(time.RFC3339Nano, createdAtText)
	if err != nil {
		return model.Session{}, fmt.Errorf("parse session created_at: %w", err)
	}
	session.ExpiresAt, err = time.Parse(time.RFC3339Nano, expiresAtText)
	if err != nil {
		return model.Session{}, fmt.Errorf("parse session expires_at: %w", err)
	}

	return session, nil
}

// DeleteSession revokes a session by its token hash. Deleting a missing session is a no-op.
func (s *SQLiteStore) DeleteSession(ctx context.Context, tokenHash string) error {
	const query = `DELETE FROM sessions WHERE token_hash = ?`
	if _, err := s.db.ExecContext(ctx, query, tokenHash); err != nil {
		return fmt.Errorf("delete session: %w", err)
	}
	return nil
}

func (s *SQLiteStore) scanUser(row *sql.Row) (model.User, error) {
	var (
		user          model.User
		createdAtText string
	)
	err := row.Scan(
		&user.ID,
		&user.Name,
		&user.Email,
		&user.PasswordHash,
		&createdAtText,
	)
	if errors.Is(err, sql.ErrNoRows) {
		return model.User{}, ErrUserNotFound
	}
	if err != nil {
		return model.User{}, fmt.Errorf("scan user: %w", err)
	}

	user.CreatedAt, err = time.Parse(time.RFC3339Nano, createdAtText)
	if err != nil {
		return model.User{}, fmt.Errorf("parse user created_at: %w", err)
	}

	return user, nil
}

func (s *SQLiteStore) configure(ctx context.Context, enableWAL bool) error {
	pragmas := []string{
		"PRAGMA foreign_keys = ON",
		"PRAGMA busy_timeout = 5000",
	}
	if enableWAL {
		pragmas = append(pragmas, "PRAGMA journal_mode = WAL")
	}

	for _, pragma := range pragmas {
		if _, err := s.db.ExecContext(ctx, pragma); err != nil {
			return fmt.Errorf("configure sqlite (%s): %w", pragma, err)
		}
	}
	return nil
}

func (s *SQLiteStore) migrate(ctx context.Context) error {
	const createMigrationsTable = `
		CREATE TABLE IF NOT EXISTS schema_migrations (
			version TEXT PRIMARY KEY,
			applied_at TEXT NOT NULL
		)
	`
	if _, err := s.db.ExecContext(ctx, createMigrationsTable); err != nil {
		return fmt.Errorf("create schema_migrations table: %w", err)
	}

	entries, err := fs.ReadDir(migrations.FS, ".")
	if err != nil {
		return fmt.Errorf("read migrations directory: %w", err)
	}

	var files []string
	for _, entry := range entries {
		if !entry.IsDir() && strings.HasSuffix(entry.Name(), ".sql") {
			files = append(files, entry.Name())
		}
	}
	sort.Strings(files)

	for _, name := range files {
		applied, err := s.isMigrationApplied(ctx, name)
		if err != nil {
			return err
		}
		if applied {
			continue
		}

		sqlBytes, err := migrations.FS.ReadFile(name)
		if err != nil {
			return fmt.Errorf("read migration %s: %w", name, err)
		}

		if err := s.applyMigration(ctx, name, string(sqlBytes)); err != nil {
			return err
		}
	}

	return nil
}

func (s *SQLiteStore) isMigrationApplied(ctx context.Context, version string) (bool, error) {
	const query = `SELECT version FROM schema_migrations WHERE version = ?`
	var found string
	err := s.db.QueryRowContext(ctx, query, version).Scan(&found)
	if errors.Is(err, sql.ErrNoRows) {
		return false, nil
	}
	if err != nil {
		return false, fmt.Errorf("check migration %s: %w", version, err)
	}
	return true, nil
}

func (s *SQLiteStore) applyMigration(ctx context.Context, version, script string) error {
	tx, err := s.db.BeginTx(ctx, nil)
	if err != nil {
		return fmt.Errorf("begin migration %s: %w", version, err)
	}
	defer func() {
		_ = tx.Rollback()
	}()

	if _, err := tx.ExecContext(ctx, script); err != nil {
		return fmt.Errorf("execute migration %s: %w", version, err)
	}
	if _, err := tx.ExecContext(
		ctx,
		`INSERT INTO schema_migrations (version, applied_at) VALUES (?, ?)`,
		version,
		time.Now().UTC().Format(time.RFC3339Nano),
	); err != nil {
		return fmt.Errorf("record migration %s: %w", version, err)
	}

	if err := tx.Commit(); err != nil {
		return fmt.Errorf("commit migration %s: %w", version, err)
	}
	return nil
}

func isUniqueConstraintError(err error) bool {
	var coded interface{ Code() int }
	if errors.As(err, &coded) {
		switch coded.Code() {
		case sqliteConstraintUnique, sqliteConstraintPrimaryKey, sqliteConstraint:
			return true
		}
	}
	return strings.Contains(err.Error(), "UNIQUE constraint failed")
}

func normalizeEmailKey(email string) string {
	return strings.ToLower(strings.TrimSpace(email))
}

package service

import (
	"context"
	"crypto/rand"
	"crypto/sha256"
	"encoding/base64"
	"encoding/hex"
	"errors"
	"fmt"
	"net/mail"
	"strings"
	"time"
	"unicode/utf8"

	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/repository"
)

var (
	// ErrEmailTaken is returned when signing up with an already registered email.
	ErrEmailTaken = errors.New("an account with this email already exists")
	// ErrInvalidCredentials is returned when sign-in email or password is incorrect.
	ErrInvalidCredentials = errors.New("invalid email or password")
	// ErrUnauthorized is returned when a session token is missing, invalid, or expired.
	ErrUnauthorized = errors.New("authentication required")
)

// ValidationError describes user-facing input validation failures.
type ValidationError struct {
	Message string
}

func (e *ValidationError) Error() string {
	return e.Message
}

// AuthStore defines the persistence operations required by AuthService.
type AuthStore interface {
	CreateUser(ctx context.Context, user model.User) error
	GetUserByEmail(ctx context.Context, email string) (model.User, error)
	GetUserByID(ctx context.Context, id string) (model.User, error)
	CreateSession(ctx context.Context, session model.Session) error
	GetSessionByTokenHash(ctx context.Context, tokenHash string) (model.Session, error)
	DeleteSession(ctx context.Context, tokenHash string) error
}

// AuthResult contains the authenticated user and newly issued bearer token.
type AuthResult struct {
	Token     string
	ExpiresAt time.Time
	User      model.User
}

// AuthService implements sign-up, sign-in, session lookup, and sign-out workflows.
type AuthService struct {
	store      AuthStore
	hasher     *PasswordHasher
	sessionTTL time.Duration
	now        func() time.Time
	dummyHash  string
}

// NewAuthService creates an AuthService with the provided store, password hasher, and session TTL.
func NewAuthService(store AuthStore, hasher *PasswordHasher, sessionTTL time.Duration) *AuthService {
	if hasher == nil {
		hasher = NewPasswordHasher(DefaultPBKDF2Iterations)
	}
	if sessionTTL <= 0 {
		sessionTTL = 7 * 24 * time.Hour
	}

	// Precompute a dummy hash so unknown-email sign-ins spend similar CPU time to real verifications.
	dummyHash, _ := hasher.Hash("wildecho-dummy-password")

	return &AuthService{
		store:      store,
		hasher:     hasher,
		sessionTTL: sessionTTL,
		now:        func() time.Time { return time.Now().UTC() },
		dummyHash:  dummyHash,
	}
}

// SignUp validates input, creates a new user account, and starts a session.
func (s *AuthService) SignUp(ctx context.Context, req model.SignUpRequest) (AuthResult, error) {
	name := strings.TrimSpace(req.Name)
	email := normalizeEmail(req.Email)
	password := req.Password

	if err := validateName(name); err != nil {
		return AuthResult{}, err
	}
	if err := validateEmail(email); err != nil {
		return AuthResult{}, err
	}
	if err := validatePassword(password); err != nil {
		return AuthResult{}, err
	}

	passwordHash, err := s.hasher.Hash(password)
	if err != nil {
		return AuthResult{}, fmt.Errorf("hash password: %w", err)
	}

	userID, err := generateHexID(16)
	if err != nil {
		return AuthResult{}, fmt.Errorf("generate user ID: %w", err)
	}

	user := model.User{
		ID:           userID,
		Name:         name,
		Email:        email,
		PasswordHash: passwordHash,
		CreatedAt:    s.now(),
	}

	if err := s.store.CreateUser(ctx, user); err != nil {
		if errors.Is(err, repository.ErrUserExists) {
			return AuthResult{}, ErrEmailTaken
		}
		return AuthResult{}, fmt.Errorf("create user: %w", err)
	}

	return s.issueSession(ctx, user)
}

// SignIn verifies credentials and starts a new session.
func (s *AuthService) SignIn(ctx context.Context, req model.SignInRequest) (AuthResult, error) {
	email := normalizeEmail(req.Email)
	password := req.Password

	if email == "" || password == "" {
		return AuthResult{}, &ValidationError{Message: "email and password are required"}
	}

	user, err := s.store.GetUserByEmail(ctx, email)
	if err != nil {
		if errors.Is(err, repository.ErrUserNotFound) {
			_ = s.hasher.Verify(password, s.dummyHash)
			return AuthResult{}, ErrInvalidCredentials
		}
		return AuthResult{}, fmt.Errorf("get user by email: %w", err)
	}

	if !s.hasher.Verify(password, user.PasswordHash) {
		return AuthResult{}, ErrInvalidCredentials
	}

	return s.issueSession(ctx, user)
}

// Authenticate validates a raw bearer token and returns the associated user.
func (s *AuthService) Authenticate(ctx context.Context, rawToken string) (model.User, error) {
	token := strings.TrimSpace(rawToken)
	if token == "" {
		return model.User{}, ErrUnauthorized
	}

	tokenHash := hashToken(token)
	session, err := s.store.GetSessionByTokenHash(ctx, tokenHash)
	if err != nil {
		if errors.Is(err, repository.ErrSessionNotFound) {
			return model.User{}, ErrUnauthorized
		}
		return model.User{}, fmt.Errorf("get session: %w", err)
	}

	if !session.ExpiresAt.After(s.now()) {
		_ = s.store.DeleteSession(ctx, tokenHash)
		return model.User{}, ErrUnauthorized
	}

	user, err := s.store.GetUserByID(ctx, session.UserID)
	if err != nil {
		if errors.Is(err, repository.ErrUserNotFound) {
			return model.User{}, ErrUnauthorized
		}
		return model.User{}, fmt.Errorf("get user for session: %w", err)
	}

	return user, nil
}

// SignOut revokes the session associated with rawToken.
func (s *AuthService) SignOut(ctx context.Context, rawToken string) error {
	token := strings.TrimSpace(rawToken)
	if token == "" {
		return ErrUnauthorized
	}

	if err := s.store.DeleteSession(ctx, hashToken(token)); err != nil {
		return fmt.Errorf("delete session: %w", err)
	}
	return nil
}

func (s *AuthService) issueSession(ctx context.Context, user model.User) (AuthResult, error) {
	rawToken, err := generateToken(32)
	if err != nil {
		return AuthResult{}, fmt.Errorf("generate session token: %w", err)
	}

	now := s.now()
	expiresAt := now.Add(s.sessionTTL)
	session := model.Session{
		TokenHash: hashToken(rawToken),
		UserID:    user.ID,
		CreatedAt: now,
		ExpiresAt: expiresAt,
	}

	if err := s.store.CreateSession(ctx, session); err != nil {
		return AuthResult{}, fmt.Errorf("create session: %w", err)
	}

	return AuthResult{
		Token:     rawToken,
		ExpiresAt: expiresAt,
		User:      user,
	}, nil
}

func validateName(name string) error {
	length := utf8.RuneCountInString(name)
	if length < 2 {
		return &ValidationError{Message: "name must be at least 2 characters"}
	}
	if length > 60 {
		return &ValidationError{Message: "name must be 60 characters or fewer"}
	}
	return nil
}

func validateEmail(email string) error {
	if email == "" || len(email) > 254 || strings.ContainsAny(email, " \t\r\n") {
		return &ValidationError{Message: "please enter a valid email address"}
	}
	addr, err := mail.ParseAddress(email)
	if err != nil || addr.Address != email {
		return &ValidationError{Message: "please enter a valid email address"}
	}
	at := strings.LastIndex(email, "@")
	if at <= 0 || at >= len(email)-1 {
		return &ValidationError{Message: "please enter a valid email address"}
	}
	domain := email[at+1:]
	if !strings.Contains(domain, ".") || strings.HasPrefix(domain, ".") || strings.HasSuffix(domain, ".") {
		return &ValidationError{Message: "please enter a valid email address"}
	}
	return nil
}

func validatePassword(password string) error {
	length := utf8.RuneCountInString(password)
	if length < 8 {
		return &ValidationError{Message: "password must be at least 8 characters"}
	}
	if length > 128 {
		return &ValidationError{Message: "password must be 128 characters or fewer"}
	}
	return nil
}

func normalizeEmail(email string) string {
	return strings.ToLower(strings.TrimSpace(email))
}

func hashToken(rawToken string) string {
	sum := sha256.Sum256([]byte(rawToken))
	return hex.EncodeToString(sum[:])
}

func generateHexID(byteLen int) (string, error) {
	b := make([]byte, byteLen)
	if _, err := rand.Read(b); err != nil {
		return "", err
	}
	return hex.EncodeToString(b), nil
}

func generateToken(byteLen int) (string, error) {
	b := make([]byte, byteLen)
	if _, err := rand.Read(b); err != nil {
		return "", err
	}
	return base64.RawURLEncoding.EncodeToString(b), nil
}

package service

import (
	"context"
	"errors"
	"testing"
	"time"

	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/repository"
)

func newTestAuthService(t *testing.T, ttl time.Duration) *AuthService {
	t.Helper()
	store, err := repository.NewSQLiteStore(context.Background(), ":memory:")
	if err != nil {
		t.Fatalf("NewSQLiteStore() error = %v", err)
	}
	t.Cleanup(func() {
		_ = store.Close()
	})
	// Use a lower PBKDF2 iteration count in tests so table-driven suites remain fast.
	hasher := NewPasswordHasher(10_000)
	return NewAuthService(store, hasher, ttl)
}

func TestPasswordHasherRoundTrip(t *testing.T) {
	t.Parallel()

	hasher := NewPasswordHasher(10_000)
	hash, err := hasher.Hash("forest-lullaby-99")
	if err != nil {
		t.Fatalf("Hash() error = %v", err)
	}

	if !hasher.Verify("forest-lullaby-99", hash) {
		t.Fatal("Verify() = false for valid password, want true")
	}
	if hasher.Verify("wrong-password", hash) {
		t.Fatal("Verify() = true for wrong password, want false")
	}
	if hasher.Verify("forest-lullaby-99", "malformed-hash") {
		t.Fatal("Verify() = true for malformed hash, want false")
	}
}

func TestAuthServiceSignUpValidation(t *testing.T) {
	t.Parallel()

	tests := []struct {
		name string
		req  model.SignUpRequest
	}{
		{
			name: "short name",
			req:  model.SignUpRequest{Name: "A", Email: "parent@example.com", Password: "password123"},
		},
		{
			name: "invalid email without domain dot",
			req:  model.SignUpRequest{Name: "Parent", Email: "parent@localhost", Password: "password123"},
		},
		{
			name: "invalid email with display name",
			req:  model.SignUpRequest{Name: "Parent", Email: "Parent <parent@example.com>", Password: "password123"},
		},
		{
			name: "short password",
			req:  model.SignUpRequest{Name: "Parent", Email: "parent@example.com", Password: "short"},
		},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			t.Parallel()
			svc := newTestAuthService(t, time.Hour)

			_, err := svc.SignUp(context.Background(), tt.req)
			var validationErr *ValidationError
			if !errors.As(err, &validationErr) {
				t.Fatalf("SignUp() error = %v, want *ValidationError", err)
			}
		})
	}
}

func TestAuthServiceSignUpSignInAuthenticateSignOut(t *testing.T) {
	t.Parallel()

	ctx := context.Background()
	svc := newTestAuthService(t, time.Hour)

	signUpRes, err := svc.SignUp(ctx, model.SignUpRequest{
		Name:     "  Nadia Khan ",
		Email:    "Nadia@Example.com",
		Password: "wild-echo-password",
	})
	if err != nil {
		t.Fatalf("SignUp() error = %v", err)
	}
	if signUpRes.Token == "" {
		t.Fatal("SignUp() returned empty token")
	}
	if signUpRes.User.Name != "Nadia Khan" {
		t.Fatalf("User.Name = %q, want %q", signUpRes.User.Name, "Nadia Khan")
	}
	if signUpRes.User.Email != "nadia@example.com" {
		t.Fatalf("User.Email = %q, want %q", signUpRes.User.Email, "nadia@example.com")
	}

	// Duplicate email (different casing) must fail with ErrEmailTaken.
	_, err = svc.SignUp(ctx, model.SignUpRequest{
		Name:     "Another Person",
		Email:    "NADIA@example.com",
		Password: "another-password",
	})
	if !errors.Is(err, ErrEmailTaken) {
		t.Fatalf("duplicate SignUp() error = %v, want ErrEmailTaken", err)
	}

	// Valid sign-in.
	signInRes, err := svc.SignIn(ctx, model.SignInRequest{
		Email:    "nadia@example.com",
		Password: "wild-echo-password",
	})
	if err != nil {
		t.Fatalf("SignIn() error = %v", err)
	}
	if signInRes.User.ID != signUpRes.User.ID {
		t.Fatalf("SignIn() user ID = %q, want %q", signInRes.User.ID, signUpRes.User.ID)
	}

	// Wrong password and unknown email both return ErrInvalidCredentials.
	if _, err := svc.SignIn(ctx, model.SignInRequest{Email: "nadia@example.com", Password: "wrong-password"}); !errors.Is(err, ErrInvalidCredentials) {
		t.Fatalf("wrong password SignIn() error = %v, want ErrInvalidCredentials", err)
	}
	if _, err := svc.SignIn(ctx, model.SignInRequest{Email: "missing@example.com", Password: "wild-echo-password"}); !errors.Is(err, ErrInvalidCredentials) {
		t.Fatalf("unknown email SignIn() error = %v, want ErrInvalidCredentials", err)
	}

	// Authenticate with issued token.
	gotUser, err := svc.Authenticate(ctx, signInRes.Token)
	if err != nil {
		t.Fatalf("Authenticate() error = %v", err)
	}
	if gotUser.Email != "nadia@example.com" {
		t.Fatalf("Authenticate() email = %q, want %q", gotUser.Email, "nadia@example.com")
	}

	// SignOut invalidates token.
	if err := svc.SignOut(ctx, signInRes.Token); err != nil {
		t.Fatalf("SignOut() error = %v", err)
	}
	if _, err := svc.Authenticate(ctx, signInRes.Token); !errors.Is(err, ErrUnauthorized) {
		t.Fatalf("Authenticate() after SignOut error = %v, want ErrUnauthorized", err)
	}
}

func TestAuthServiceExpiredSession(t *testing.T) {
	t.Parallel()

	ctx := context.Background()
	svc := newTestAuthService(t, 5*time.Minute)

	baseTime := time.Date(2026, 12, 25, 12, 0, 0, 0, time.UTC)
	svc.now = func() time.Time { return baseTime }

	res, err := svc.SignUp(ctx, model.SignUpRequest{
		Name:     "Omar",
		Email:    "omar@example.com",
		Password: "secret-password",
	})
	if err != nil {
		t.Fatalf("SignUp() error = %v", err)
	}

	svc.now = func() time.Time { return baseTime.Add(6 * time.Minute) }
	if _, err := svc.Authenticate(ctx, res.Token); !errors.Is(err, ErrUnauthorized) {
		t.Fatalf("Authenticate() on expired session error = %v, want ErrUnauthorized", err)
	}
}

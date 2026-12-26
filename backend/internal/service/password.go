package service

import (
	"crypto/pbkdf2"
	"crypto/rand"
	"crypto/sha256"
	"crypto/subtle"
	"encoding/base64"
	"fmt"
	"strconv"
	"strings"
)

const (
	// DefaultPBKDF2Iterations follows OWASP guidance for PBKDF2-HMAC-SHA256.
	DefaultPBKDF2Iterations = 600_000
	passwordSaltBytes       = 16
	passwordKeyBytes        = 32
	passwordHashPrefix      = "pbkdf2_sha256"
)

// PasswordHasher hashes and verifies passwords using PBKDF2-HMAC-SHA256 from Go's standard library.
type PasswordHasher struct {
	iterations int
}

// NewPasswordHasher creates a PasswordHasher with the given iteration count.
// Non-positive values default to DefaultPBKDF2Iterations.
func NewPasswordHasher(iterations int) *PasswordHasher {
	if iterations <= 0 {
		iterations = DefaultPBKDF2Iterations
	}
	return &PasswordHasher{iterations: iterations}
}

// Hash derives a salted PBKDF2-HMAC-SHA256 representation of password.
func (h *PasswordHasher) Hash(password string) (string, error) {
	salt := make([]byte, passwordSaltBytes)
	if _, err := rand.Read(salt); err != nil {
		return "", fmt.Errorf("generate password salt: %w", err)
	}

	key, err := pbkdf2.Key(sha256.New, password, salt, h.iterations, passwordKeyBytes)
	if err != nil {
		return "", fmt.Errorf("derive password key: %w", err)
	}

	return fmt.Sprintf(
		"%s$%d$%s$%s",
		passwordHashPrefix,
		h.iterations,
		base64.RawStdEncoding.EncodeToString(salt),
		base64.RawStdEncoding.EncodeToString(key),
	), nil
}

// Verify checks whether password matches the encoded PBKDF2 hash in constant time.
func (h *PasswordHasher) Verify(password, encoded string) bool {
	parts := strings.Split(encoded, "$")
	if len(parts) != 4 || parts[0] != passwordHashPrefix {
		return false
	}

	iterations, err := strconv.Atoi(parts[1])
	if err != nil || iterations <= 0 {
		return false
	}

	salt, err := base64.RawStdEncoding.DecodeString(parts[2])
	if err != nil || len(salt) == 0 {
		return false
	}

	expectedKey, err := base64.RawStdEncoding.DecodeString(parts[3])
	if err != nil || len(expectedKey) == 0 {
		return false
	}

	derived, err := pbkdf2.Key(sha256.New, password, salt, iterations, len(expectedKey))
	if err != nil {
		return false
	}

	return subtle.ConstantTimeCompare(derived, expectedKey) == 1
}

package config

import (
	"fmt"
	"os"
	"time"
)

// Config holds runtime settings loaded from environment variables.
type Config struct {
	Addr             string
	DatabasePath     string
	SessionTTL       time.Duration
	ReadTimeout      time.Duration
	WriteTimeout     time.Duration
	IdleTimeout      time.Duration
	SeedDemoName     string
	SeedDemoEmail    string
	SeedDemoPassword string
}

// Load reads configuration from environment variables with safe local defaults.
func Load() (Config, error) {
	cfg := Config{
		Addr:             envOrDefault("ADDR", ":8080"),
		DatabasePath:     envOrDefault("DATABASE_PATH", "data/wildecho.db"),
		SessionTTL:       7 * 24 * time.Hour,
		ReadTimeout:      10 * time.Second,
		WriteTimeout:     10 * time.Second,
		IdleTimeout:      60 * time.Second,
		SeedDemoName:     os.Getenv("SEED_DEMO_NAME"),
		SeedDemoEmail:    os.Getenv("SEED_DEMO_EMAIL"),
		SeedDemoPassword: os.Getenv("SEED_DEMO_PASSWORD"),
	}

	if raw := os.Getenv("SESSION_TTL"); raw != "" {
		d, err := time.ParseDuration(raw)
		if err != nil || d <= 0 {
			return Config{}, fmt.Errorf("invalid SESSION_TTL %q: must be a positive duration", raw)
		}
		cfg.SessionTTL = d
	}

	return cfg, nil
}

func envOrDefault(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}

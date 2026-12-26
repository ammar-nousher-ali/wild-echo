package main

import (
	"context"
	"errors"
	"log/slog"
	"net/http"
	"os"
	"os/signal"
	"syscall"
	"time"

	"github.com/origo/wildecho-backend/internal/config"
	"github.com/origo/wildecho-backend/internal/handler"
	"github.com/origo/wildecho-backend/internal/middleware"
	"github.com/origo/wildecho-backend/internal/model"
	"github.com/origo/wildecho-backend/internal/repository"
	"github.com/origo/wildecho-backend/internal/service"
)

func main() {
	logger := slog.New(slog.NewJSONHandler(os.Stdout, &slog.HandlerOptions{Level: slog.LevelInfo}))

	if err := run(logger); err != nil {
		logger.Error("server exited with error", "error", err)
		os.Exit(1)
	}
}

func run(logger *slog.Logger) error {
	cfg, err := config.Load()
	if err != nil {
		return err
	}

	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt, syscall.SIGTERM)
	defer stop()

	store, err := repository.NewSQLiteStore(ctx, cfg.DatabasePath)
	if err != nil {
		return err
	}
	defer func() {
		if closeErr := store.Close(); closeErr != nil {
			logger.Error("failed to close sqlite store", "error", closeErr)
		}
	}()

	hasher := service.NewPasswordHasher(service.DefaultPBKDF2Iterations)
	authService := service.NewAuthService(store, hasher, cfg.SessionTTL)
	feedService := service.NewFeedService(store)
	if cfg.SeedDemoEmail != "" && cfg.SeedDemoPassword != "" {
		if demoUser, ok := seedDemoUser(ctx, store, authService, logger, cfg.SeedDemoName, cfg.SeedDemoEmail, cfg.SeedDemoPassword); ok {
			if seeded, err := feedService.SeedSamplePostsIfEmpty(ctx, demoUser); err != nil {
				logger.Warn("failed to seed sample feed posts", "error", err)
			} else if seeded > 0 {
				logger.Info("seeded sample feed posts", "count", seeded)
			}
		}
	}
	authHandler := handler.NewAuthHandler(authService, logger)
	feedHandler := handler.NewFeedHandler(feedService, authService, logger)

	mux := http.NewServeMux()
	authHandler.RegisterRoutes(mux)
	feedHandler.RegisterRoutes(mux)

	var root http.Handler = mux
	root = middleware.RequestLogger(logger)(root)
	root = middleware.RecoverPanic(logger)(root)

	server := &http.Server{
		Addr:              cfg.Addr,
		Handler:           root,
		ReadHeaderTimeout: 5 * time.Second,
		ReadTimeout:       cfg.ReadTimeout,
		WriteTimeout:      cfg.WriteTimeout,
		IdleTimeout:       cfg.IdleTimeout,
	}

	errCh := make(chan error, 1)
	go func() {
		logger.Info("starting wild echo auth api", "addr", cfg.Addr, "database_path", cfg.DatabasePath)
		if err := server.ListenAndServe(); err != nil && !errors.Is(err, http.ErrServerClosed) {
			errCh <- err
		}
		close(errCh)
	}()

	select {
	case err := <-errCh:
		return err
	case <-ctx.Done():
		logger.Info("shutting down server")
		shutdownCtx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
		defer cancel()
		return server.Shutdown(shutdownCtx)
	}
}

func seedDemoUser(
	ctx context.Context,
	store *repository.SQLiteStore,
	authService *service.AuthService,
	logger *slog.Logger,
	name, email, password string,
) (model.User, bool) {
	if name == "" {
		name = "Maya Explorer"
	}
	result, err := authService.SignUp(ctx, model.SignUpRequest{
		Name:     name,
		Email:    email,
		Password: password,
	})
	if err != nil {
		if errors.Is(err, service.ErrEmailTaken) {
			logger.Info("demo user already seeded", "email", email)
			user, lookupErr := store.GetUserByEmail(ctx, email)
			if lookupErr != nil {
				return model.User{}, false
			}
			return user, true
		}
		logger.Warn("failed to seed demo user", "error", err)
		return model.User{}, false
	}
	logger.Info("seeded demo user", "user_id", result.User.ID, "email", result.User.Email)
	return result.User, true
}

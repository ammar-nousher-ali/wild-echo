.PHONY: run run-dev test test-race vet fmt build

run:
	go run ./cmd/api

run-dev:
	SEED_DEMO_NAME="Maya Explorer" SEED_DEMO_EMAIL="parent@wildecho.dev" SEED_DEMO_PASSWORD="wildecho123" go run ./cmd/api

build:
	go build -o bin/wildecho-api ./cmd/api

test:
	go test ./...

test-race:
	go test -race -cover ./...

vet:
	go vet ./...

fmt:
	gofmt -w .

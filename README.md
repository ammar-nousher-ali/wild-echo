# Wild Echo

Monorepo for the **Wild Echo** Android app and Go + SQLite backend.

## Structure

- [`android/`](android/) — Kotlin / Jetpack Compose Android app (offline animal sounds, bedtime stories, kids mini-games, parent auth, and Animal Community Feed).
- [`backend/`](backend/) — Go + SQLite HTTP API for parent authentication and the Animal Community Feed (with embedded SQL migrations and Postman collection).

## Local Quick Start

### 1. Run the Go Backend
```sh
cd backend
make run-dev
```
Runs on `http://localhost:8080`, creates `backend/data/wildecho.db`, applies migrations, and seeds the demo parent account + starter animal feed posts.

### 2. Run the Android App
Open `android/` in Android Studio (or run `./gradlew :app:installDebug` inside `android/`). For a USB-connected physical Android device:
```sh
adb reverse tcp:8080 tcp:8080
```

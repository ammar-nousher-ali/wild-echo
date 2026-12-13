# AGENTS.md — Wild Echo (Android)

## 1. Project Overview
- **App Name:** Wild Echo (ensure all user-facing strings use `Wild Echo`, never legacy placeholder names like `ZooSounds`).
- **Target Audience:** Kids (toddlers & early readers) and parents.
- **Core Features:**
  - Offline Animal Sound Explorer (58+ animals, birds, sea creatures, and labeled dinosaur fantasy effects with alternate vocalizations).
  - Kids Audio Quiz Mode.
  - Bedtime Stories (divided into **Sleepy Little Tales** [2–4 min] and **Long Tales** [10–15 min chaptered stories]).
  - Kid-Friendly Mini-Games (*Sound Memory Match*, *Habitat Sorter*, *Animal Band*, *Who's Hiding?*).
  - Monetization via **RevenueCat SDK** (`wild_echo_pro` entitlement).

---

## 2. Tech Stack & Architecture Rules
- **Language:** Kotlin (100% Kotlin for all new code).
- **UI Toolkit:** XML layouts with Material Components and View Binding (do not introduce Jetpack Compose unless explicitly requested).
- **Architecture:** Clean, pragmatic **MVVM**:
  - `ui/` (Activities, Fragments, Adapters, custom Views — UI logic and observers only).
  - `viewmodel/` (`ViewModel` exposing `LiveData` or `StateFlow` — zero Android `Context` or `View` references).
  - `data/` (`Repository` singletons, local JSON/asset parsers, `SharedPreferences` / DataStore persistence).
  - `audio/` (Dedicated audio controllers using `MediaPlayer`, `SoundPool`, `TextToSpeech` fallback, and AndroidX `Media3` for background long-form story playback).
- **Modern Android Standards:**
  - Target Android SDK 34/35 with proper edge-to-edge `WindowInsets` handling.
  - Use Android string plurals (`res/values/plurals.xml`) for dynamic counts (e.g., `1 animal` vs. `58 animals`).
- **Lean MVP Testing Policy:**
  - **Do NOT write unit tests, Robolectric tests, or Espresso/UI tests** unless explicitly asked. Keep the codebase focused, clean, and fast to iterate on.

---

## 3. UI, Visual Style & Audio Guidelines
- **Sensory-Friendly Aesthetic:**
  - Maintain the calm, earth-toned palette: warm off-white/cream backgrounds, deep forest green primary accents (`#2E5A36`), soft pastel cards, generous rounded corners (`16dp`–`24dp`), and serif display headings with comfortable line height (`lineSpacingExtra`).
  - Use our existing **eyeless flat vector illustrations**—never introduce photorealistic stock images or jarring neon UI elements.
  - For bedtime screens (Long Tales / Sleep Mode), support a low-glare dark forest palette (`#121A14`) so screens do not disturb dark bedrooms.
- **Offline-First & Audio Lifecycle:**
  - All core sounds, UI assets, and starter stories must work completely offline.
  - When adding narrated stories without bundled `.mp3` files yet, wire an automatic `TextToSpeech` fallback (tuned to a slow, calm pitch/rate) so every story is immediately playable.
  - Always manage `AudioFocus` and cleanly release `MediaPlayer`, `SoundPool`, and `TextToSpeech` resources in lifecycle callbacks (`onStop` / `onDestroyView`) to prevent audio leaks or overlapping sounds.
  - Never expose internal developer notes (e.g., missing audio counts or asset status) in user-facing UI strings.

---

## 4. Monetization & Google Play Families Compliance (CRITICAL)
- **RevenueCat SDK:**
  - Gate all Pro content (Pro Sleepy Little Tales, Pro Long Tales, advanced Mini-Game modes/decks, and locked sound packs) behind the single entitlement ID: `wild_echo_pro`.
  - Resolve entitlement checks inside the Repository/ViewModel layer using `Purchases.sharedInstance.getCustomerInfo()`, gracefully honoring offline cached customer info.
- **Mandatory Parental Gate:**
  - **Never** open a paywall screen or call `Purchases.sharedInstance.purchase()` directly from a child tap.
  - Always display a randomized two-digit math **Parental Gate** dialog (e.g., *"Parents only: What is 16 + 9?"*) before launching any purchase flow or external link.
- **COPPA & Families Policy:**
  - Always initialize RevenueCat with anonymous app user IDs (`Purchases.configure()` without custom user emails, names, or advertising IDs).
  - Never show pop-up paywalls that interrupt active gameplay, quizzes, or bedtime story playback.

---

## 5. Agent Workflow Rules
1. **Inspect Before Coding:** Always scan existing packages, `strings.xml`, theme attributes, and raw/asset audio mappings before creating new files so new features reuse existing utilities and illustrations.
2. **Keep Code Simple & Direct:** Prefer straightforward, readable Kotlin classes over heavy abstractions or over-engineered patterns.
3. **No Breaking Changes:** When extending existing models (such as `stories.json` or animal entities), add optional fields with sensible defaults so existing screens and data continue working seamlessly.
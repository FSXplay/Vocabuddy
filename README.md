# Vocabuddy

A native Android vocabulary-learning app built with Jetpack Compose. Learn new words through topic-based flashcard sessions, look up live dictionary definitions, and track your progress with daily streaks and statistics.

## Features

- **Home** – Swipe through a deck of words and rate them as *known* or *still learning*.
- **Learning** – Pick a topic (Travel, Food & Cooking, Business & Work, and more) and start a focused flashcard session.
- **Live definitions** – Fetch definitions, phonetics, and audio pronunciation from the [Free Dictionary API](https://dictionaryapi.dev/) via Retrofit.
- **Statistics** – Daily activity stats and study-streak tracking.
- **Settings** – Light / dark / system theme, and preferences persisted with DataStore.
- **Offline-first** – All words, progress, and stats are stored locally with Room; the dictionary API is only used to enrich word details.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM (ViewModels + StateFlow / Compose State) |
| Local storage | Room (KSP-generated DAOs and entities) |
| Networking | Retrofit, OkHttp, kotlinx.serialization |
| Dependency injection | Hilt (Dagger) |
| Preferences | Jetpack DataStore Preferences |
| Navigation | Jetpack Navigation Compose |
| Testing | JUnit 4, MockK, Turbine, Robolectric, Compose UI Test |

## Prerequisites

- **JDK 17+** (Android Studio's bundled JBR works)
- **Android SDK** – Vocabuddy targets `compileSdk` 37 and requires a min SDK of 24 (Android 7.0+)
- **Android Studio** (Ladybug or newer recommended)

## Building the Project

### From Android Studio

1. Open the project directory (open `settings.gradle.kts` or the root folder).
2. Let Gradle sync complete (it will download the wrapper, dependencies, and SDK components automatically).
3. Select the `app` run configuration and an emulator or connected device.
4. Press **Run** (Shift+F10).

### From the command line

```bash
# Build a debug APK
./gradlew assembleDebug

# Build a release APK
./gradlew assembleRelease

# Install the debug build on a connected device/emulator
./gradlew installDebug
```

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk` (or the `release/` folder for release builds).

### Running tests

```bash
# Unit tests (JVM: ViewModels, repositories, mappers, streak logic)
./gradlew test

# Instrumented / UI tests (requires a device or emulator)
./gradlew connectedAndroidTest
```

> **Note:** `local.properties` (contains your `sdk.dir`) is machine-specific and must not be committed. On a fresh clone, set `sdk.dir` yourself or open the project in Android Studio so it generates the file for you.

## Usage

1. On first launch the app is seeded with starter topics and words.
2. **Home** – swipe cards to mark words as known or still learning; words you're still learning will be re-shown.
3. **Learning** – tap a topic to open a flashcard session, then flip cards to reveal the definition.
4. **Statistics** – review your daily word counts and current streak.
5. **Settings** – switch between light, dark, and system theme.

## Project Structure

```
app/src/main/java/com/jcu/vocabuddy/
├── MainActivity.kt              # Single-activity Compose entry point
├── VocabuddyApplication.kt      # Hilt application class
├── data/
│   ├── local/                   # Room database, DAOs, entities, seed data
│   ├── remote/                  # Retrofit API service, DTOs, mappers
│   ├── preferences/             # DataStore-backed settings
│   └── repository/              # Repositories + streak logic
├── di/                          # Hilt modules (network, database, repositories)
├── ui/
│   ├── home/                    # Word-swipe home screen
│   ├── learning/                # Topic select + flashcard session
│   ├── statistics/              # Stats and streaks
│   ├── settings/                # App settings
│   ├── navigation/              # Nav graph, destinations, bottom bar
│   ├── theme/                   # Material 3 theme, colors, shapes, type
│   └── components/              # Shared composables
└── util/                        # Helpers (audio playback, date utils)
```

## License

Add your license here.

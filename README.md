# ReminDO — Native Android Reminder & Automation App

A 100% Kotlin & Jetpack Compose Material 3 Android application for managing scheduled voice reminders, daily routines (tablets with meal timing, hydration reminders, weekday/daily automations, and weather briefings), a to-do task list with calendar and progress tracking, and Dropbuy product price tracking with full offline core functionality.

## Architecture

- **Core & Design System** (`core/`): Warm paper & espresso Material 3 theme, Compose `Canvas` dot-matrix clock, soft pill date display, progress charts, wavy quote banner, haptic swipe bars, Open-Meteo JSON parsing helpers, and `NetworkMonitor` connectivity observer.
- **Domain Layer** (`domain/`): Immutable domain models, repository & scheduler interfaces, scheduling/recurrence/calendar-status policies, validation policies, spoken announcement script builders, and progress analytics.
- **Data Layer** (`data/`): Room database v2 (`RemindoDatabase` with `MIGRATION_1_2` from legacy `remindo_native.db` SQLiteOpenHelper), Jetpack DataStore Preferences (`SharedPreferencesMigration` from `remindo_prefs`), local profile photo file storage, Retrofit/OkHttp weather & registration APIs, Dropbuy link extractor, and repository implementations.
- **Platform Integrations** (`system/`): `AlarmManager` exact scheduling with tracked alarm registry (`remindo_alarm_registry`) and stale alarm cancellation, `BOOT_COMPLETED` / `TIME_SET` / `TIMEZONE_CHANGED` / `MY_PACKAGE_REPLACED` / `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` restoration, `@HiltWorker` `WorkManager` jobs (`WeatherRefreshWorker`, `WeatherAlarmWorker`, `TodoDigestWorker`, `DropbuyPriceMonitorWorker`), high-priority notifications with conditional `FullScreenIntent` fallback, queued `TextToSpeech` + lifecycle-safe `RingtonePlayer` alert activity, runtime permission manager, and `LocationManager` + `Geocoder` city detection.
- **Presentation Layer** (`feature/`): Feature-scoped Hilt `ViewModel`s, immutable UI states, and Navigation Compose routes.

## Build & Verify

- `./gradlew testDebugUnitTest` — Run JVM unit tests
- `./gradlew assembleDebug` — Build debug APK
- `./gradlew assembleRelease` — Build minified R8 release APK (signed via `keystore.properties` or `REMINDO_KEYSTORE_*` env vars when provided)
- `./gradlew lintDebug` — Run Android Lint

# Weather Forecast App

An Android weather forecast app built for the ON Android homework assignment. It shows the
current-day forecast, a one-week forecast, and a city list from which any city can be opened
to view its forecast. Built with Kotlin, Coroutines, Jetpack Compose and a modularised Clean
Architecture.

## Features

- **Current-day weather** — fetched for the device's current GPS location (with a graceful
  fallback state when permission is denied or no fix is available).
- **One-week forecast** — 7 daily rows aggregated on-device from OpenWeatherMap's 5-day /
  3-hour endpoint (min/max temperature, max precipitation probability, representative
  daytime condition).
- **City list** — cities grouped by region; tapping a city opens its full forecast detail.
- **Settings** — theme mode (system / light / dark) and a user-supplied API key, both
  persisted with DataStore. The API key field includes a **Reset** action that clears the
  user key and falls back to the built-in one.

## Tech Stack

- **Language / async**: Kotlin 2.2.10, Coroutines, Flow / StateFlow
- **UI**: Jetpack Compose, Material 3
- **DI**: Hilt
- **Networking**: Retrofit, OkHttp, kotlinx.serialization
- **Persistence**: DataStore (Preferences)
- **Navigation**: Navigation Compose (type-safe destinations)
- **Location**: Play Services `FusedLocationProvider`
- **Build**: Gradle convention plugins (`build-logic/`), version catalog
- **Testing**: JUnit 5, MockK, Turbine
- **API**: [OpenWeatherMap](https://openweathermap.org/api) — Current Weather + 5-day / 3-hour Forecast

Target: `compileSdk 36`, `minSdk 24`, JDK 17.

## Architecture

The project follows Clean Architecture with **MVVM + StateFlow** in the presentation layer.
The dependency rule points inward: every layer may depend on `:core:domain`, and `:core:domain`
depends on nothing Android-specific (it is a pure Kotlin module).

```mermaid
flowchart TD
    subgraph presentation["Presentation (MVVM + StateFlow)"]
        app[":app"]
        forecast[":feature:forecast"]
        cities[":feature:cities"]
        settings[":feature:settings"]
    end

    domain[":core:domain<br/>(pure Kotlin: models,<br/>repository interfaces, use cases)"]

    subgraph data["Data"]
        dataMod[":core:data"]
        network[":core:network"]
        location[":core:location"]
    end

    app --> domain
    forecast --> domain
    cities --> domain
    settings --> domain

    dataMod -- implements --> domain
    network -- implements --> domain
    location -- implements --> domain
```

Presentation modules depend on `:core:domain`, while the data modules implement the interfaces
it defines — so every arrow points inward to the domain.

Hilt bindings are aggregated in `:app` (the `@HiltAndroidApp` root), so a module only needs to
compile against the domain interface it uses — the concrete implementation is supplied at the
app level at runtime.

### Modules

| Module | Responsibility |
|---|---|
| `:app` | Composition root, navigation host, theme wiring |
| `:core:domain` | Pure-Kotlin models, repository interfaces, use cases |
| `:core:data` | Repository implementations, mappers, DataStore |
| `:core:network` | Retrofit API, DTOs, API-key interceptor |
| `:core:location` | `FusedLocationProvider` location source |
| `:core:navigation` | Type-safe destinations + `Navigator` event channel |
| `:core:designsystem` | Theme (`AppTheme`), brand-able colour/typography contract |
| `:core:ui` | Shared Compose helpers (error messages, location permission) |
| `:core:testing` | Shared test deps + `MainDispatcherExtension` |
| `:feature:forecast` | Current-day + weekly forecast screen |
| `:feature:cities` | City list screen |
| `:feature:settings` | Theme + API-key settings screen |

`build-logic/` holds the Gradle convention plugins (`weather.android.*`, `weather.jvm.library`,
`weather.hilt`, `weather.android.room`) so shared build configuration lives in one place rather
than being copy-pasted across modules.

## Getting Started

### Prerequisites
- Android Studio (latest stable) with **JDK 17**
- An OpenWeatherMap API key ([sign up free](https://home.openweathermap.org/users/sign_up))

### Configure the API key
The OkHttp interceptor sends a key with every request, preferring a **user-supplied** key over a
**built-in** one. You can provide the built-in key two ways:

1. Add it to `local.properties` (kept out of version control):
   ```properties
   OWM_API_KEY=your_api_key_here
   ```
   It is exposed via `BuildConfig.OWM_API_KEY` and used as the default.

2. Or enter a key at runtime in the **Settings** tab — it is stored in DataStore and takes
   priority over the built-in key on the next request. **Reset** clears it and falls back to the
   built-in key.

### Build & run
```bash
./gradlew :app:assembleDebug
```
Then run the `app` configuration from Android Studio (the app requests location permission on
first use to show local weather).

## Testing

Unit tests use JUnit 5 + MockK + Turbine and run on the JVM:
```bash
./gradlew test
```
Covered areas include the ViewModels, the daily-forecast aggregator, the use cases, the
repository mappers and the API-key interceptor's key-priority logic.

## Notes on scope

The three required PRD features and the mandated tech stack (Kotlin, Coroutines, Compose, Clean
Architecture, at least one feature module) are all implemented. The city list uses a curated
default catalogue, which satisfies "a city list where users can select a city"; persisted
search history (Room) and geocoding search were intentionally left out as they are beyond the
assignment's requirements.

> Repository: _add the public GitHub URL here before submitting._

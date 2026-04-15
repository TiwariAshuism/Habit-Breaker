# Habit Breaker

A **Kotlin Multiplatform** app that helps users track how long they have stayed clean from a bad
habit. The core loop is simple: show the streak, allow a reset when they slip, and celebrate
milestones. Shared business logic lives in **`commonMain`**; **Android** uses Jetpack Compose (via
Compose Multiplatform in `composeApp`); **iOS** uses the shared module from a native shell and can
add SwiftUI in `iosApp`.

---

## Table of contents

1. [Features and product goals](#features-and-product-goals)
2. [Tech stack](#tech-stack)
3. [Project structure](#project-structure)
4. [Gradle modules](#gradle-modules)
5. [Package layout (`com.habitbreaker`)](#package-layout-comhabitbreaker)
6. [Architecture: MVI](#architecture-mvi)
7. [Domain layer](#domain-layer)
8. [Data and persistence](#data-and-persistence)
9. [Dependency injection (Koin)](#dependency-injection-koin)
10. [Dependencies (versions catalog)](#dependencies-versions-catalog)
11. [RevenueCat API keys (public repos)](#revenuecat-api-keys-public-repos)
12. [Prerequisites](#prerequisites)
13. [Build and run](#build-and-run)
14. [SQLDelight](#sqldelight)
15. [Roadmap and integration notes](#roadmap-and-integration-notes)

---

## Features and product goals

- **Onboarding** (first launch): choose a habit preset (Smoking, Nail Biting, Screen Addiction) or *
  *Custom** name, then start. Persists the habit and sets the streak anchor to “now.”
- **Home**: large streak display, status line, next milestone with progress, **I SLIPPED** flow with
  confirmation, post-slip screen, optional milestone celebration.
- **Stats**: current streak, longest streak, total relapses, last five relapse events.
- **Subscriptions (infrastructure)**: RevenueCat dependency is included; a stub repository exists
  until you wire real billing.
- **Streak ticker**: home screen updates on a **60-second** interval while active (not every
  second).

Emotional design (copy, friction on slip, post-relapse moment) is treated as first-class;
engineering supports that with explicit UI states in MVI.

---

## Tech stack

| Concern             | Choice                                      | Notes                                                                |
|---------------------|---------------------------------------------|----------------------------------------------------------------------|
| Multiplatform       | Kotlin Multiplatform                        | Shared logic in `shared`                                             |
| Android UI          | Jetpack Compose + Compose Multiplatform     | `composeApp`                                                         |
| Persistence         | **SQLDelight**                              | Type-safe SQL; same model on Android and iOS                         |
| Time in shared code | **kotlinx-datetime**                        | Store **epoch milliseconds UTC** in the DB; format for display in UI |
| DI                  | **Koin**                                    | Multiplatform-friendly; Hilt is Android-only                         |
| Subscriptions       | **RevenueCat** (`purchases-kmp-core`)       | Wire early; gate features when ready                                 |
| Async / UI state    | **Coroutines**, **StateFlow**, **Channels** | ViewModels use `viewModelScope` from JetBrains Lifecycle (KMP)       |

---

## Project structure

```
Habit Breaker/
├── composeApp/                 # Compose Multiplatform app (Android + iOS entry for CMP)
│   └── src/
│       ├── commonMain/         # Shared Compose UI (optional; can thin later)
│       ├── androidMain/        # MainActivity, Android manifest, resources
│       └── iosMain/            # iOS Compose bridge
├── shared/                     # KMP library: domain + data + presentation (MVI)
│   └── src/
│       ├── commonMain/         # Kotlin shared across all targets
│       ├── androidMain/        # Android-specific (e.g. WorkManager later)
│       ├── iosMain/            # iOS-specific (e.g. UNUserNotificationCenter later)
│       └── commonTest/
├── iosApp/                     # Xcode project / SwiftUI shell
├── gradle/
│   └── libs.versions.toml      # Centralized dependency versions
├── local.properties.example    # Template for secret keys (copy to local.properties)
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Gradle modules

| Module            | Role                                                                                                                       |
|-------------------|----------------------------------------------------------------------------------------------------------------------------|
| **`:shared`**     | Kotlin Multiplatform **library**: SQLDelight, repositories (stubs → real), domain helpers, **MVI ViewModels**, Koin module |
| **`:composeApp`** | Android application + Compose Multiplatform; depends on **`projects.shared`**                                              |
| **`iosApp`**      | Native iOS app; consumes the shared Kotlin framework exported by the KMP setup (open in Xcode)                             |

`settings.gradle.kts` includes:

- `include(":shared")`
- `include(":composeApp")`

---

## Package layout (`com.habitbreaker`)

Shared Kotlin code uses the **`com.habitbreaker`** base package (the `composeApp` sample code may
still use `com.example.habitbreaker` until you align namespaces).

| Area                   | Packages / purpose                                                                                                                                      |
|------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Presentation (MVI)** | `presentation.mvi`, `presentation.app`, `presentation.onboarding`, `presentation.home`, `presentation.stats`, `presentation.paywall`, `presentation.di` |
| **Domain**             | `domain.clock`, `domain.model`, `domain.repository`, `domain.engine`, `domain.milestone`                                                                |
| **Data**               | `data.repository` — in-memory stubs; replace with SQLDelight-backed implementations                                                                     |

---

## Architecture: MVI

Presentation follows **Model–View–Intent** with one-off **effects** for navigation, notifications,
and messages.

### Base type

- **`BaseMviViewModel<State, Intent, Effect>`** (`presentation.mvi`)
    - Exposes **`StateFlow<State>`** for the UI to render.
    - Exposes **`Flow<Effect>`** for one-shot events (navigation, snackbars, scheduling
      notifications).
    - **`dispatch(Intent)`** is the single entry point for user actions.

### Per-screen types

| Screen         | State                                                                                                    | Intent             | Effect                                                     |
|----------------|----------------------------------------------------------------------------------------------------------|--------------------|------------------------------------------------------------|
| **Onboarding** | `OnboardingUiState`                                                                                      | `OnboardingIntent` | `OnboardingEffect` (navigate home, errors)                 |
| **Home**       | `HomeUiState` (sealed: Loading, NeedsOnboarding, Active, ConfirmingSlip, PostSlip, MilestoneCelebration) | `HomeIntent`       | `HomeEffect` (notification reschedule / cancel / recovery) |
| **Stats**      | `StatsUiState`                                                                                           | `StatsIntent`      | `Unit` (no separate effect type in MVP)                    |
| **Paywall**    | `PaywallUiState`                                                                                         | `PaywallIntent`    | `PaywallEffect`                                            |

### App-wide navigation (optional)

- **`NavigationEffect`**: cross-screen navigation hints consumed by the Android/iOS shell.
- **`AppUiState`**: placeholder for a future root coordinator.

### UI rules

- **Compose (Android)**: collect `state` with lifecycle-aware collection; collect `effects` in
  `LaunchedEffect` and route to `NavController` / `Toast` / system services.
- **iOS**: bridge `StateFlow` to `ObservableObject` / `@Published` and forward intents from SwiftUI.

---

## Domain layer

- **`TimeProvider`**: abstraction over “now” in epoch milliseconds — inject **`SystemTimeProvider`**
  in production and fakes in tests (critical for streak and milestone tests).
- **`StreakFormatter`**: formats streak duration for the home screen (no seconds; days/hours/minutes
  hierarchy).
- **`MilestoneHelper`**: ordered milestones (1h → 1y), next milestone, progress 0–1, and “crossed
  milestone” between two streak samples.
- **Repositories (interfaces)**:
    - **`HabitRepository`**: observe primary habit, onboarding start, record relapse, recent
      relapses, stats snapshot.
    - **`SubscriptionRepository`**: observe Pro, purchase, restore.

---

## Data and persistence

- **`InMemoryHabitRepository`**: development stub; safe to replace with **SQLDelight**
  implementations without changing ViewModels if interfaces stay stable.
- **`StubSubscriptionRepository`**: toggles Pro for development; replace with **RevenueCat**-backed
  implementation.
- **SQLDelight**: schema under `shared/src/commonMain/sqldelight/`; database name **`HabitDatabase`
  **, generated package **`com.habitbreaker.db`**. A minimal placeholder `.sq` file exists so code
  generation succeeds — replace with your full habit + relapse history schema.

**Time storage**: use **epoch milliseconds UTC** in the database; convert to local strings only in
the UI.

---

## Dependency injection (Koin)

- **`sharedPresentationModule`** (`presentation.di.SharedPresentationModule`):
    - Binds **`TimeProvider`**, **`HabitRepository`**, **`SubscriptionRepository`**.
    - Registers **`HomeViewModel`**, **`OnboardingViewModel`**, **`StatsViewModel`**, *
      *`PaywallViewModel`** as factories.

**You must start Koin in the Android `Application` or `MainActivity` (and equivalent on iOS)** with
something like:

```kotlin
startKoin {
    androidContext(this@HabitBreakerApp)
    modules(sharedPresentationModule)
}
```

(Exact API depends on whether you use `koin-android`; add the Android context module as
per [Koin docs](https://insert-koin.io/).)

`composeApp` already depends on **Koin** (`koin-android`, `koin-androidx-compose`,
`koin-compose-viewmodel`) for Compose integration.

---

## Dependencies (versions catalog)

Versions and coordinates live in **`gradle/libs.versions.toml`**. Notable entries:

| Library                                           | Purpose                                         |
|---------------------------------------------------|-------------------------------------------------|
| Kotlin, AGP                                       | Toolchain and Android build                     |
| Compose Multiplatform + Material3                 | UI                                              |
| JetBrains Lifecycle (runtime, viewmodel, compose) | ViewModels and `viewModelScope` in KMP          |
| kotlinx-coroutines                                | Flow, channels, tests                           |
| kotlinx-datetime                                  | Time in shared code                             |
| SQLDelight                                        | Database                                        |
| Koin                                              | DI                                              |
| RevenueCat `purchases-kmp-core`                   | Subscriptions                                   |
| AndroidX Work                                     | Background work (e.g. notifications on Android) |

To add a library, define it in **`libs.versions.toml`**, reference it in **`shared/build.gradle.kts`
** or **`composeApp/build.gradle.kts`**, and sync Gradle.

---

## RevenueCat API keys (public repos)

RevenueCat **public** SDK keys are still worth keeping out of Git so random forks cannot attach to
your project or burn API quota. This repo uses a standard pattern:

1. **`local.properties`** (at the project root) is **gitignored**. Put your real keys only there.
2. **`local.properties.example`** is **committed** with placeholder values — copy it to
   `local.properties` and replace the placeholders.
3. **Android**: `composeApp/build.gradle.kts` reads `REVENUECAT_API_KEY_ANDROID` from
   `local.properties` and injects it into **`BuildConfig.REVENUECAT_API_KEY`**. *
   *`HabitBreakerApplication`** calls `Purchases.configure(...)` on startup. If the key is missing,
   the app logs a warning and skips configuration (subscriptions stay inert until you add a key).
4. **Native Android SDK**: `composeApp` also depends on `com.revenuecat.purchases:purchases` (see
   `libs.versions.toml`) so `Purchases` / `PurchasesConfiguration` resolve at compile time; the
   version is aligned with the `purchases-hybrid-common` chain pulled in by `purchases-kmp-core`.
5. **CI / teammates**: each machine needs its own `local.properties` or inject the property via
   environment (e.g. write `REVENUECAT_API_KEY_ANDROID=...` into `local.properties` in CI from a *
   *secret** store — never echo keys in logs).
6. **iOS (Xcode does not read `local.properties`)**: Gradle task *
   *`syncIosSecretsFromLocalProperties`** reads **`REVENUECAT_API_KEY_IOS`** from the root
   `local.properties` and writes **`iosApp/Configuration/Secrets.xcconfig`** (gitignored).
   `Config.xcconfig` includes it with `#include?`. The value is exposed to the app as *
   *`RevenueCatPublicAPIKey`** in `Info.plist` via `$(REVENUECAT_API_KEY_IOS)`. The Xcode **Compile
   Kotlin Framework** build phase runs `./gradlew syncIosSecretsFromLocalProperties` before
   embedding the framework, and **`embedAndSignAppleFrameworkForXcode`** also depends on that task.
   Add the **RevenueCat Swift package** in Xcode (`https://github.com/RevenueCat/purchases-ios-spm`)
   so `RevenueCatBootstrap.swift` can call `Purchases.configure`; without the package, the key is
   still loaded but you will see a log telling you to add SPM. See *
   *`iosApp/Configuration/Secrets.xcconfig.example`** for a manual template.

**Never commit**: `local.properties`, real `.xcconfig` secrets, keystores, or **RevenueCat secret**
API keys (server-side only — those must never ship in an app).

---

## Prerequisites

- **JDK 17+** (Android Gradle Plugin 8.x expects a modern JDK).
- **Android Studio** or IntelliJ with KMP and Android plugins.
- For **iOS**: **Xcode** on macOS; Kotlin/Native toolchain downloads on first build.
- **Windows**: Android builds work locally; iOS builds require a Mac with Xcode.

---

## Build and run

### Android (debug APK)

**Windows**

```shell
.\gradlew.bat :composeApp:assembleDebug
```

**macOS / Linux**

```shell
./gradlew :composeApp:assembleDebug
```

Install the generated APK from `composeApp/build/outputs/apk/debug/` or run from Android Studio.

### Compile shared only (CI / sanity check)

```shell
.\gradlew.bat :shared:compileDebugKotlinAndroid
.\gradlew.bat :shared:compileKotlinIosSimulatorArm64
```

### iOS

Open **`iosApp/iosApp.xcodeproj`** (or the workspace) in Xcode and run on a simulator or device.
Ensure the shared framework is built and linked according to your KMP iOS setup (Compose
Multiplatform template usually wires this).

---

## SQLDelight

- **Plugin**: `app.cash.sqldelight` (see root `build.gradle.kts` `plugins` block and
  `shared/build.gradle.kts`).
- **Configuration**:
  `sqldelight { databases { create("HabitDatabase") { packageName.set("com.habitbreaker.db") } } }`
- **Drivers**: Android (`android-driver`), iOS (`native-driver`), common runtime + coroutines
  extensions.

After changing `.sq` files, rebuild so generated Kotlin is updated.

---

## Roadmap and integration notes

Recommended order (from product spec):

1. **Data layer**: finalize SQLDelight schema and repository implementations; unit-test *
   *`MilestoneHelper`** and streak math with a fake **`TimeProvider`**.
2. **Home UI**: drive Compose from **`HomeViewModel`** state and effects.
3. **End-to-end slip flow** on a device.
4. **Onboarding** then **Stats**.
5. **Notifications**: implement **`NotificationScheduler`** in `commonMain` (interface) + *
   *WorkManager** (Android) / **UNUserNotificationCenter** (iOS).
6. **iOS UI**: SwiftUI + bridge to shared ViewModels.
7. **RevenueCat**: replace **`StubSubscriptionRepository`**, gate “second habit” behind *
   *`SubscriptionRepository.observeIsPro()`**.

### Free vs Pro (product)

- **Free**: one habit, full core loop and stats.
- **Pro** (e.g. ₹299/year): multiple habits, insights, custom milestones, widget, themes — show
  paywall when a free user adds a second habit (no nag banners in MVP).

---

## License

Add your license here.

---

## Further reading

- [Kotlin Multiplatform](https://www.jetbrains.com/kotlin-multiplatform/)
- [SQLDelight](https://cashapp.github.io/sqldelight/)
- [Koin](https://insert-koin.io/)
- [RevenueCat Kotlin Multiplatform](https://www.revenuecat.com/docs/getting-started/installation/kotlin-multiplatform)

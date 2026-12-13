# 1. Core Architecture And Layout

Strong architecture is strongest where it stays strict about boundaries.

### 1.1 Principles

- package by feature, not by technical layer alone
- split each feature into `domain`, `data`, `api`, and `impl`
- keep domain pure Kotlin
- make data implement domain contracts
- keep UI dependent on domain, not on data internals
- centralize cross-cutting concerns in `shared/core-*`
- use physical modules (one `build.gradle.kts` each) to enforce dependency direction

Canonical dependency rule:

```text
Presentation -> Domain <- Data
```

"Presentation" is `feature/<name>-impl` (screens, ViewModels, UI models, Koin module). `feature/<name>-api` holds only public navigation contracts (`NavKey` route types).

Why: features evolve independently, builds stay manageable, shared logic stays portable to iOS, and mistakes surface at module boundaries.

### 1.2 Repository layout

```text
androidApp/                 Android host only (thin); sets Android-only flags such as testTagsAsResourceId
iosApp/                     iOS host only (thin, native SwiftUI)
shared/                     plain Kotlin, no UI: every platform, Swift-exported to iOS
  core-domain               Result, AppError (TimeProvider is added by the first feature that needs time, 10.1)
  umbrella-core             Swift export entry point for iOS
compose/                    Compose Multiplatform UI: every platform except iOS (SwiftUI)
  core-presentation         small MVI base
  core-strings              Compose Resources strings
  designsystem              Compose tokens and components
  navigation                app shell and Navigator
  umbrella-ui               composition root, Koin startup, Navigation 3 entry aggregation
feature/<name>-domain|-data plain Kotlin, like shared/
feature/<name>-api|-impl    Compose, like compose/
build-logic/                convention plugins; module list in settings.gradle.kts
```

There is no `core-data`: Room, Ktor and DataStore are added per feature (12.4, 13.1, 14.3), and a `shared/core-data` module is created once two features share that setup.

`compose/` builds only the Android target today. Its code (and feature `-impl` code) stays in `commonMain` with no Android-only API (archtest P1), so a desktop or web app can later add `jvm()` / `wasmJs()` to `dream.compose` and a host next to `androidApp/` without moving anything. Android-only code goes in `androidMain` or `androidApp`.

### 1.3 Split shared core by responsibility and dependency weight

Shared core is several modules, not one giant `core`: pure modules do not pull in heavy runtime dependencies, domain stays portable, data depends only on the runtime tools it needs, and presentation helpers are isolated from data and database code.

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
androidApp/          Android host only (thin)
iosApp/              iOS host only (thin, native SwiftUI)
shared/core-domain   pure Kotlin: Result, AppError (TimeProvider is added by the first feature that needs time, 10.1)
                     (no core-data: Room, Ktor and DataStore are added per feature, 12.4, 13.1, 14.3;
                     a shared/core-data module is created once 2+ features share that setup)
shared/core-presentation  small MVI base
shared/core-strings  Compose Resources strings
shared/designsystem  Compose tokens and components (Android-only)
shared/navigation    Compose app shell and Navigator (Android-only)
shared/umbrella-core Swift-exported non-Compose logic for SwiftUI
shared/umbrella-ui   Android Compose composition root, Koin startup, Navigation 3 entry aggregation
feature/*            all product behavior
build-logic/         convention plugins; module list in settings.gradle.kts
```

### 1.3 Split shared core by responsibility and dependency weight

Shared core is several modules, not one giant `core`: pure modules do not pull in heavy runtime dependencies, domain stays portable, data depends only on the runtime tools it needs, and presentation helpers are isolated from data and database code.

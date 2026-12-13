---
paths:
  - "feature/*-data/**"
  - "shared/core-data/**"
---

# Data rules

Full rules: `.claude/best-practices/12-data-layer-practices.md` (13 offline-first storage, 14 preferences; errors in 09). Enforced by archtest D4, W4, I4.

- Repositories implement the domain interfaces, map DTO/entity to domain, and turn failures into `AppError` with `runSuspendCatching` or specific catches (`[dat-1]`); never swallow `CancellationException` (`[dom-3]`)
- Feature mappers live in `feature/<name>-data/mapper/`, never in `shared/core-data/mapper/` (`[dat-6]`, `[anti-21]`)
- The starter has no database, HTTP client or DataStore: a feature adds Room (13.1), Ktor (12.4) or DataStore (14.3) to its own `-data` module and owns them
- No dependency on `-impl`, `core-presentation`, `designsystem`, `navigation` or Compose (D4)
- The Koin `*Module()` function goes in `appModules` in `compose/umbrella-ui` (W4; `KoinGraphTest` verifies it)
- iOS: the feature's `*OrThrow` helpers and `ios<Feature>Repository()` factory live here (`src/iosMain`), exported with `api(...)` + `configure(...)` in `shared/umbrella-core` (`[ios-2]`, `[ios-bridge-2]`, I4)
- Data tests cover mapping and repository behavior (`[test-6]`, T1)

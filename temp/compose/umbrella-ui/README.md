# :compose:umbrella-ui

Compose composition root: starts Koin with every module and hosts `DreamApp`. Each feature's `-api` and `-impl` are added here.

## Contents

- `app/DreamApp` — root composable; shows `AppShell`
- `di/appModules()` — the whole Koin graph: `navigatorModule` and every feature's data and UI modules
- `di/initKoin()` — starts Koin once with `appModules()`
- Tests: `KoinGraphTest` verifies every definition in `appModules()` has its dependencies
- `home/PlaceholderHome` — `HomeRoute`, `PlaceholderHomeScreen`, `placeholderHomeModule`; replaced by the first real feature

## Uses

- `:shared:umbrella-core` — `:shared:core-domain` through its `api`
- `:compose:core-presentation`
- `:compose:core-strings`
- `:compose:designsystem` (exported)
- `:compose:navigation` (exported)
- Libraries: Compose, Material 3, Koin core and Navigation 3, koin-test (tests)

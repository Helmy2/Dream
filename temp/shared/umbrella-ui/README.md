# :shared:umbrella-ui

Compose composition root: starts Koin with every module and hosts `DreamApp`. Each feature's `-api` and `-impl` are added here.

## Contents

- `app/DreamApp` — root composable; shows `AppShell`
- `di/initKoin()` — starts Koin with `coreModule`, `navigatorModule` and every feature's data and UI modules
- `home/PlaceholderHome` — `HomeRoute`, `PlaceholderHomeScreen`, `placeholderHomeModule`; replaced by the first real feature

## Uses

- `:shared:umbrella-core` — `coreModule`
- `:shared:core-presentation`
- `:shared:core-strings`
- `:shared:designsystem` (exported)
- `:shared:navigation` (exported)
- Libraries: Compose, Material 3, Koin core / Compose / Navigation 3 / ViewModel

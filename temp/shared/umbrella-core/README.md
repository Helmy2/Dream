# :shared:umbrella-core

Aggregates the non-UI shared and feature modules, provides the core Koin module, and is the Kotlin Swift export entry point for iOS.

## Contents

- `di/coreModule(appContext)` — Koin module with `TimeProvider`, Preferences DataStore, `SessionStorage`, `HttpClientFactory`
- Swift export config: exports `:shared:core-domain` and `:shared:core-data` (and every feature `-data` / `-domain` added with `api(...)`) as Swift modules
- Tests: `coreModule` resolves its definitions

## Uses

- `:shared:core-data` (exported)
- `:shared:core-domain` (exported)
- Libraries: Koin core, kotlinx-coroutines

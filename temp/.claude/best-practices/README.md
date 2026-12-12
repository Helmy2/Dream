# Dream Best Practices

Dream's architecture rules. Every agent loads this file; it holds the key rules, one line each with an ID, and the number in brackets after a heading is the file with the full rule, rationale, and examples. Load a full file only for the layers the task touches.

When a rule changes, edit its file and its line here together.

## Files

| # | Topic |
|---|---|
| 01 | [Core Architectural Philosophy](01-core-architectural-philosophy.md) |
| 02 | [Repository Layout Strategy](02-repository-layout-strategy.md) |
| 03 | [Dependency Rules To Keep](03-dependency-rules-to-keep.md) |
| 04 | [Feature Module Template](04-feature-module-template.md) |
| 05 | [Feature Boundary And Reuse Practices](05-feature-boundary-and-reuse-practices.md) |
| 06 | [Shared Core Splitting](06-shared-core-splitting.md) |
| 07 | [Build System Practices](07-build-system-practices.md) |
| 08 | [Package And App Identity Practices](08-package-and-app-identity-practices.md) |
| 09 | [Domain Layer Practices](09-domain-layer-practices.md) |
| 10 | [Time And Logical Date Practices](10-time-and-logical-date-practices.md) |
| 11 | [Error Handling And Fallback Practices](11-error-handling-and-fallback-practices.md) |
| 12 | [Data Layer Practices](12-data-layer-practices.md) |
| 13 | [Offline-First Storage Practices](13-offline-first-storage-practices.md) |
| 14 | [Settings And Preference Storage](14-settings-and-preference-storage.md) |
| 15 | [Dependency Injection Practices](15-dependency-injection-practices.md) |
| 16 | [Stable Composition Root Practices](16-stable-composition-root-practices.md) |
| 17 | [Presentation Layer Practices](17-presentation-layer-practices.md) |
| 18 | [Screen Composition Practices](18-screen-composition-practices.md) |
| 19 | [UI Quality And State Design Practices](19-ui-quality-and-state-design-practices.md) |
| 20 | [Responsive Form And IME Practices](20-responsive-form-and-ime-practices.md) |
| 21 | [Design System Practices](21-design-system-practices.md) |
| 22 | [Navigation Practices](22-navigation-practices.md) |
| 23 | [Resource And Localization Practices](23-resource-and-localization-practices.md) |
| 24 | [Android And iOS Boundary Practices](24-android-and-ios-boundary-practices.md) |
| 25 | [Platform-Specific Capability Patterns](25-platform-specific-capability-patterns.md) |
| 26 | [iOS Project Structure Practices](26-ios-project-structure-practices.md) |
| 27 | [iOS KMP Bridge Practices](27-ios-kmp-bridge-practices.md) |
| 28 | [iOS Xcode Configuration Practices](28-ios-xcode-configuration-practices.md) |
| 29 | [iOS String Localization Practices](29-ios-string-localization-practices.md) |
| 30 | [Testing-Oriented Practices To Reuse](30-testing-oriented-practices-to-reuse.md) |
| 31 | [iOS Testing Practices](31-ios-testing-practices.md) |
| 32 | [Maestro Smoke Verification Practices](32-maestro-smoke-verification-practices.md) |
| 33 | [Documentation Practices](33-documentation-practices.md) |
| 34 | [First Feature and Gate Practices](34-feature-workflow-practices.md) |

## Architecture [01]

- [arch-1] Package by feature, not by technical layer alone
- [arch-2] Split features into `domain`, `data`, `api`, `impl`
- [arch-3] Enforce `Presentation -> Domain <- Data`
- [arch-4] Keep domain pure Kotlin — no platform dependencies
- [arch-5] Use physical modules (one `build.gradle.kts` each) to enforce dependency direction

## Feature Module [04]

- [feat-1] `domain`: entities, repository interfaces, use cases (failures use the shared `AppError`)
- [feat-2] `data`: repository implementations, DAOs, DTOs, mappers, remote/local sources
- [feat-3] `api`: NavKey route types only — no screens, ViewModels, Koin definitions
- [feat-4] `impl`: screens, ViewModels, UI models, mappers, Koin module with navigation entries
- [feat-5] Multi-word features: consistent naming across module names (= directory names, unique), packages
- [feat-6] PresentationMapper: inject via Koin `factory` into ViewModel, not in composables
- [feat-7] UI state must hold UI models, never domain types

## Dependency Rules [03]

- [dep-1] `:feature:x-domain` depends only on `shared/core-domain`
- [dep-2] `:feature:x-data` depends on its own `domain` + shared runtime
- [dep-3] `:feature:x-api` depends only on the KMP Navigation 3 runtime (`libs.navigation3.runtime`, for `NavKey`) — not on `shared/navigation`, which is Compose
- [dep-4] `:feature:x-impl` depends on its own `api`, `domain`, `shared/navigation`, `core-presentation`, `designsystem`, `core-strings`
- [dep-5] No module outside a feature depends on `:feature:x-impl`
- [dep-6] Other features navigate via `:feature:x-api` only
- [dep-7] Aggregator exception: dashboard may depend on other features' `domain` only, never `impl`
- [dep-8] Cross-feature data coupling is an exception, not standard

## Domain [09]

- [dom-1] Domain models describe business meaning, not storage shape
- [dom-2] Return `Result<T>` from `shared/core-domain` (`Result.Success(value)` / `Result.Failure(error: AppError)`) for expected failures
- [dom-3] Always rethrow `CancellationException` in suspend helpers
- [dom-4] Name use cases after business intent: `ObserveX`, `SetX`, `ToggleX`, `MarkX`
- [dom-5] Time access through `TimeProvider` only — no direct `Clock.System.now()`

## Data [12]

- [dat-1] Repositories: map DTOs→domain, convert failures→domain errors
- [dat-2] Always rethrow `CancellationException` — never swallow coroutine cancellation
- [dat-3] Prefer cache-first reads for offline-first/low-churn features
- [dat-4] Per-feature `HttpClient` instances when service behavior differs
- [dat-5] Mappers at boundaries: DTO↔entity↔domain in data, domain→UI in presentation
- [dat-6] Feature mappers belong in `feature/<name>-data/mapper/`, not `shared/core-data/mapper/`

## Presentation [17]

- [pres-1] Separate: `UiState` (long-lived), `UiAction` (user inputs), `UiEvent` (one-off effects)
- [pres-2] Keep MVI base small — provide only primitives teams actually use
- [pres-3] Prefer lifecycle-backed `ViewModel` over plain classes
- [pres-4] Queue actions sequentially through one channel — avoid one coroutine per action
- [pres-5] Split screens: `XxxScreen` (smart container) + `XxxContent` (pure presentation)
- [pres-6] `XxxContent` accepts only state, event callback, modifier — no ViewModel dependency
- [pres-7] UiState must hold UI models, not domain types

## Navigation [22]

- [nav-1] Central app shell owns navigation, theme, safe-area handling
- [nav-2] Routes as typed `NavKey` values in `feature/<name>-api`
- [nav-3] `Navigator` owns mutable back stack with `goTo()` and `goBack()`
- [nav-4] Koin navigation entries in `feature/<name>-impl`, not shared core or app shell
- [nav-5] Other modules → `feature/<name>-api` (routes) → `feature/<name>-impl` (entries) → `shared/umbrella-ui` (aggregates)

## Resources [23]

- [res-1] All shared user-visible strings from `shared/core-strings` Compose Resources
- [res-2] No hardcoded strings in shared UI composables
- [res-3] Strings-first workflow: define ALL strings in `strings.xml` before writing UI
- [res-4] Naming: `<feature>_<purpose>` (e.g., `expense_title`, `expense_add_button`)

## Internationalization [23]

- [i18n-1] No hardcoded locale-specific symbols (currency, date separators, AM/PM) in shared code — use locale-aware formatting
- [i18n-2] Currency formatting must accept a locale parameter or use a platform locale provider
- [i18n-3] Date/time formatting goes through `TimeProvider.formatDate`/`formatDateTime`, which is English-only (fixed English month names); locale-aware formatting needs a platform formatter behind a shared interface

## Dependency Injection [15]

- [di-1] Start Koin only through the guarded `initKoin`, called once from the host app (the starter calls it in `MainActivity.onCreate`)
- [di-2] Koin compiler plugin DSL — no `@KoinViewModel`, `@Module`, `@ComponentScan`
- [di-3] ViewModels: `viewModel<T>()` imported from `org.koin.plugin.module.dsl.viewModel` (constructor resolved at compile time) — not a `viewModel { }` lambda
- [di-4] `factory { }` for stateless helpers (mappers), `single { }` for repositories
- [di-5] Feature `impl` Koin modules install Navigation 3 entry providers
- [di-6] `shared/umbrella-ui` aggregates all feature Koin modules before `NavDisplay` renders
- [di-7] Every feature Koin module goes in `appModules` (shared/umbrella-ui); `KoinGraphTest` (`./gradlew :shared:umbrella-ui:testAndroidHostTest`) verifies the whole graph

## Composition Root [16]

- [comp-1] Do not instantiate repositories/ViewModels inside recomposing composables
- [comp-2] Root composables retrieve DI-managed ViewModels, don't build them
- [comp-3] Trigger initial loading from stable lifecycle-aware entry point

## Testing [30]

- [test-1] Inject `TimeProvider` — use `FakeTimeProvider` in tests
- [test-2] Keep domain pure for easy unit testing
- [test-3] Typed results and repository interfaces reduce mocking complexity
- [test-4] Keep shared test utilities in `shared/core-testing`
- [test-5] Use Mokkery for KMP-native mocking (test-only, applied by the `dream.kmp.android` convention plugin)
- [test-6] Domain tests + data tests required for every feature (not just presentation)

## iOS Project Structure [26]

- [ios-1] Native SwiftUI: group by feature bucket (`<Feature>/Views/`, `<Feature>/ViewModels/`, `<Feature>/Bridge/`)
- [ios-2] Each feature's bridge lives in `iosApp/src/<Feature>/Bridge/`; its Kotlin `*OrThrow` helpers and `ios<Feature>Repository()` factory live in `feature/<name>-data`; `Core/` keeps only generic bridge types such as `BridgeError`
- [ios-3] No Compose on iOS: iOS UI is native SwiftUI only; Compose modules are Android-only

## iOS KMP Bridge [27]

- [ios-bridge-1] One dedicated bridge per native host surface
- [ios-bridge-2] Wrap Kotlin `Result` APIs with Kotlin `*OrThrow` suspend functions; Swift sees `async throws` (exceptions catchable, cancellation propagates); non-suspend throwing functions need `@Throws`
- [ios-bridge-3] Kotlin Swift export (no SKIE, no ObjC): `import SharedCoreDomain` per module; enums are native Swift enums (no `default:`); sealed types switch on `.sealedType()`; objects via `.shared`; top-level functions have no `<File>Kt` class; no default arguments (add overloads); `description`/`hash` properties lose their Swift getter
- [ios-bridge-4] Shared types reach Swift only as `api(...)` project dependencies of `shared/umbrella-core`, each its own Swift module with a `configure(...) { rootPackage = ... }` line; use `api` where public signatures expose them
- [ios-bridge-5] Keep Swift-facing API non-generic: generics are erased (`Result<T>` needs `as!` casts); return concrete types
- [ios-bridge-6] New `.swift` files in `iosApp/src` and `iosApp/test` are picked up automatically (file-system-synchronized folders); no pbxproj edits
- [ios-bridge-7] Flows: `for try await x in flow.asAsyncSequence()`; `StateFlow` is `KotlinTypedStateFlow` with `.value`; observe in an `@Observable @MainActor` class collecting in a `Task` / `.task {}`

## iOS String Localization [29]

- [ios-str-1] xcstrings keys must match `strings.xml` names; English values must match
- [ios-str-2] Format specifiers: `%1$s` (XML) → `%@` (xcstrings)
- [ios-str-3] iOS-only strings use `ios_` infix in key
- [ios-str-4] No hardcoded user-visible strings in SwiftUI views

## First Feature and Gate [34]

- [arch-6] The starter has no features; the first feature replaces the placeholder home (New Feature Checklist, First Feature)
- [arch-7] Run the Gate (Structure Checks in the New Feature Checklist, Gradle builds and tests, `xcodebuild test`, launch on both platforms) before reporting a feature complete; any failed or unrun check blocks success

## Anti-Patterns

- [anti-1] No cross-feature data-module coupling (move to shared core)
- [anti-2] No raw preference parsing in UI/domain (map at repository boundary)
- [anti-3] No direct `Clock.System.now()` (use `TimeProvider`)
- [anti-4] No hardcoded shared UI strings (use `shared/core-strings`)
- [anti-5] No route leakage into features (keep in `api` only)
- [anti-6] No dependency assembly in recomposing composables
- [anti-7] No giant convention plugins (keep narrow)
- [anti-8] No overbuilt MVI framework (keep base small)
- [anti-9] No `String.format`/`java.text.*`/`java.util.*` in `src/commonMain`
- [anti-10] No `viewModel { }` lambda in Koin compiler plugin DSL
- [anti-11] No hardcoded `SystemTimeProvider` in composables — inject via Koin
- [anti-12] No `menuAnchor()` on `ExposedDropdownMenuBox` (deprecated; use `MenuAnchorType`)
- [anti-13] No dead code in shared core (unused classes, unused expect/actual)
- [anti-14] No comment that restates the code: names and types carry the meaning; a comment only says why something non-obvious is so (a platform quirk, a workaround, a documented exception) [33]
- [anti-14] No docs (READMEs, AGENTS.md) naming modules that no longer exist
- [anti-15] No presentation-only feature tests; domain and data tests are required too
- [anti-16] No feature-local date formatting in common code (use `TimeProvider.formatDate`/`formatDateTime`; English-only, see [i18n-3])
- [anti-17] No annotation-based Koin (`@KoinViewModel`, `@Module`, `@ComponentScan`)
- [anti-18] No SwiftUI use of Kotlin types hidden behind `implementation(...)`; Swift sees only `umbrella-core` and its `api(...)` deps
- [anti-19] No Kotlin-to-Swift mapping spread across SwiftUI views (keep it in the bridge)
- [anti-20] No guessed Swift export names (enums are native, sealed types use `.sealedType()`, objects `.shared`, no default args, `@Throws` for throwing non-suspend)
- [anti-21] No feature mappers in `shared/core-data/mapper/` (they belong in `feature/<name>-data`)

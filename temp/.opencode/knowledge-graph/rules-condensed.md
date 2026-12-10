# Dream Rules (Condensed)

Quick-reference rules for Dream agents. Load specific files for details.

## Architecture [file:03]

- [arch-1] Package by feature, not by technical layer alone
- [arch-2] Split features into `domain`, `data`, `api`, `impl`
- [arch-3] Enforce `Presentation -> Domain <- Data`
- [arch-4] Keep domain pure Kotlin — no platform dependencies
- [arch-5] Use physical modules (one `build.gradle.kts` each) to enforce dependency direction

## Feature Module [file:05]

- [feat-1] `domain`: entities, repository interfaces, use cases, domain errors
- [feat-2] `data`: repository implementations, DAOs, DTOs, mappers, remote/local sources
- [feat-3] `api`: NavKey route types only — no screens, ViewModels, Koin definitions
- [feat-4] `impl`: screens, ViewModels, UI models, mappers, Koin module with navigation entries
- [feat-5] Multi-word features: consistent naming across module names (= directory names, unique), packages
- [feat-6] PresentationMapper: inject via Koin `factory` into ViewModel, not in composables
- [feat-7] UI state must hold UI models, never domain types

## Dependency Rules [file:06]

- [dep-1] `feature/x-domain` depends only on `shared/core-domain`
- [dep-2] `feature:x:data` depends on its own `domain` + shared runtime
- [dep-3] `feature:x:api` depends only on shared navigation (NavKey)
- [dep-4] `feature:x:impl` depends on its own `api`, `domain`, shared presentation, design system
- [dep-5] No module outside a feature depends on `feature:x:impl`
- [dep-6] Other features navigate via `feature:x:api` only
- [dep-7] Aggregator exception: dashboard may depend on other features' `domain` only, never `impl`
- [dep-8] Cross-feature data coupling is an exception, not standard

## Domain [file:09]

- [dom-1] Domain models describe business meaning, not storage shape
- [dom-2] Use typed result wrappers: `sealed interface Result<out D, out E : DomainError>`
- [dom-3] Always rethrow `CancellationException` in suspend helpers
- [dom-4] Name use cases after business intent: `ObserveX`, `SetX`, `ToggleX`, `MarkX`
- [dom-5] Time access through `TimeProvider` only — no direct `Clock.System.now()`

## Data [file:10]

- [dat-1] Repositories: map DTOs→domain, convert failures→domain errors
- [dat-2] Always rethrow `CancellationException` — never swallow coroutine cancellation
- [dat-3] Prefer cache-first reads for offline-first/low-churn features
- [dat-4] Per-feature `HttpClient` instances when service behavior differs
- [dat-5] Mappers at boundaries: DTO↔entity↔domain in data, domain→UI in presentation
- [dat-6] Feature mappers belong in `feature/<name>-data/mapper/`, not `shared/core-data/mapper/`

## Presentation [file:14]

- [pres-1] Separate: `UiState` (long-lived), `UiAction` (user inputs), `UiEvent` (one-off effects)
- [pres-2] Keep MVI base small — provide only primitives teams actually use
- [pres-3] Prefer lifecycle-backed `ViewModel` over plain classes
- [pres-4] Queue actions sequentially through one channel — avoid one coroutine per action
- [pres-5] Split screens: `XxxScreen` (smart container) + `XxxContent` (pure presentation)
- [pres-6] `XxxContent` accepts only state, event callback, modifier — no ViewModel dependency
- [pres-7] UiState must hold UI models, not domain types

## Navigation [file:15]

- [nav-1] Central app shell owns navigation, theme, safe-area handling
- [nav-2] Routes as typed `NavKey` values in `feature/<name>-api`
- [nav-3] `Navigator` owns mutable back stack with `goTo()` and `goBack()`
- [nav-4] Koin navigation entries in `feature/<name>-impl`, not shared core or app shell
- [nav-5] Other modules → `feature/<name>-api` (routes) → `feature/<name>-impl` (entries) → `shared/umbrella-ui` (aggregates)

## Resources [file:17]

- [res-1] All shared user-visible strings from `shared/core-strings` Compose Resources
- [res-2] No hardcoded strings in shared UI composables
- [res-3] Strings-first workflow: define ALL strings in `strings.xml` before writing UI
- [res-4] Naming: `<feature>_<purpose>` (e.g., `expense_title`, `expense_add_button`)

## Internationalization [file:17]

- [i18n-1] No hardcoded locale-specific symbols (currency, date separators, AM/PM) in shared code — use locale-aware formatting
- [i18n-2] Currency formatting must accept a locale parameter or use a platform locale provider
- [i18n-3] Date/time formatting must use locale-aware patterns, not hardcoded separators

## Dependency Injection [file:18]

- [di-1] `startKoin` only from top-level app init (Android: `Application.onCreate()`)
- [di-2] Koin compiler plugin DSL — no `@KoinViewModel`, `@Module`, `@ComponentScan`
- [di-3] `viewModel<T>()` syntax — not `viewModel { }` lambda (unsupported by compiler plugin)
- [di-4] `factory { }` for stateless helpers (mappers), `single { }` for repositories
- [di-5] Feature `impl` Koin modules install Navigation 3 entry providers
- [di-6] `shared/umbrella-ui` aggregates all feature Koin modules before `NavDisplay` renders
- [di-7] Verify DI graph: `./gradlew :shared:umbrella-ui:testAndroidHostTest`

## Composition Root [file:30]

- [comp-1] Do not instantiate repositories/ViewModels inside recomposing composables
- [comp-2] Root composables retrieve DI-managed ViewModels, don't build them
- [comp-3] Trigger initial loading from stable lifecycle-aware entry point

## Testing [file:23]

- [test-1] Inject `TimeProvider` — use `FakeTimeProvider` in tests
- [test-2] Keep domain pure for easy unit testing
- [test-3] Typed results and repository interfaces reduce mocking complexity
- [test-4] Keep shared test utilities in `shared/core-testing`
- [test-5] Use Mokkery for KMP-native mocking (test-only, applied by the `dream.kmp.android` convention plugin)
- [test-6] Domain tests + data tests required for every feature (not just presentation)

## iOS Project Structure [file:35]

- [ios-1] Native SwiftUI: group by feature bucket (`Sample/Views/`, `Sample/ViewModels/`)
- [ios-2] `Core/` for bridge code and app-level dependency assembly only
- [ios-3] No Compose on iOS: iOS UI is native SwiftUI only; Compose modules are Android-only

## iOS KMP Bridge [file:36]

- [ios-bridge-1] One dedicated bridge per native host surface
- [ios-bridge-2] Wrap Kotlin `Result` APIs with Kotlin `*OrThrow` suspend functions; Swift sees `async throws` (exceptions catchable, cancellation propagates); non-suspend throwing functions need `@Throws`
- [ios-bridge-3] Kotlin Swift export (no SKIE, no ObjC): `import SharedCoreDomain` per module; enums are native Swift enums (no `default:`); sealed types switch on `.sealedType()`; objects via `.shared`; top-level functions have no `<File>Kt` class; no default arguments (add overloads); `description`/`hash` properties lose their Swift getter
- [ios-bridge-4] Shared types reach Swift only as `api(...)` project dependencies of `shared/umbrella-core`, each its own Swift module with a `configure(...) { rootPackage = ... }` line; use `api` where public signatures expose them
- [ios-bridge-5] Keep Swift-facing API non-generic: generics are erased (`Result<T>` needs `as!` casts); return concrete types
- [ios-bridge-6] New `.swift` files in `iosApp/src` and `iosApp/test` are picked up automatically (file-system-synchronized folders); no pbxproj edits
- [ios-bridge-7] Flows: `for try await x in flow.asAsyncSequence()`; `StateFlow` is `KotlinTypedStateFlow` with `.value`; observe in an `@Observable @MainActor` class collecting in a `Task` / `.task {}`

## iOS String Localization [file:39]

- [ios-str-1] xcstrings keys must match `strings.xml` names; English values must match
- [ios-str-2] Format specifiers: `%1$s` (XML) → `%@` (xcstrings)
- [ios-str-3] iOS-only strings use `ios_` infix in key
- [ios-str-4] No hardcoded user-visible strings in SwiftUI views

## First Feature and Gate [file:40]

- [arc-3] The starter has no features; the first feature replaces the placeholder home (New Feature Checklist, First Feature)
- [arc-4] Run the Gate (Structure Checks in the New Feature Checklist, Gradle builds and tests, `xcodebuild test`, launch on both platforms) before reporting a feature complete; any failed or unrun check blocks success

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
- [anti-11] No hardcoded `SystemTimeProvider()` in composables — inject via Koin
- [anti-12] No `menuAnchor()` on `ExposedDropdownMenuBox` (deprecated; use `MenuAnchorType`)
- [anti-13] No dead code in shared core (unused classes, unused expect/actual)
- [anti-14] No docs (READMEs, AGENTS.md) naming modules that no longer exist
- [anti-15] No presentation-only feature tests; domain and data tests are required too
- [anti-16] No feature-local date formatting in common code (use `TimeProvider.formatDate`/`formatDateTime`)
- [anti-17] No annotation-based Koin (`@KoinViewModel`, `@Module`, `@ComponentScan`)
- [anti-18] No SwiftUI use of Kotlin types hidden behind `implementation(...)`; Swift sees only `umbrella-core` and its `api(...)` deps
- [anti-19] No Kotlin-to-Swift mapping spread across SwiftUI views (keep it in the bridge)
- [anti-20] No guessed Swift export names (enums are native, sealed types use `.sealedType()`, objects `.shared`, no default args, `@Throws` for throwing non-suspend)
- [anti-21] No feature mappers in `shared/core-data/mapper/` (they belong in `feature/<name>-data`)

## Git & Workflow

### Branching

- [git-1] Create a feature branch after the plan is confirmed in the chat, before any code changes
- [git-2] Branch naming: `dream/feature/<name>`, `dream/fix/<desc>`, `dream/repair/<desc>`; small fixes may commit on the current branch
- [git-3] All commits go to the feature branch, never directly to main
- [git-4] After verification + review are green, present merge summary to user
- [git-5] User must explicitly confirm merge before merging to main
- [git-6] On merge: squash merge to main, delete feature branch
- [git-7] On deny: keep branch for manual review

### Slice Commits

- [ckpt-1] Each green slice is committed on the feature branch (`<feature>: slice N - <title>`); the commits are the checkpoints
- [ckpt-2] If a later slice fails, offer to roll back to the last green slice's commit

### State Handoff

- [ctx-5] Each repair round uses a fresh subagent; its brief carries the iteration, what failed, and what was tried

### Commit Workflow

- [cmt-1] Run `git status`, `git diff`, `git log --oneline -10` before committing
- [cmt-2] Stage only intended files — never commit unrelated changes
- [cmt-3] Do not commit when: the Gate is not green, review is not approved, or the user has not approved
- [cmt-4] Use conventional commit format: `feat:`, `fix:`, `chore:`, `docs:`
- [cmt-5] Commit green slices on the feature branch without asking; present the merge summary and get explicit approval before merging to main

### Review Repair Loop

- [insp-1] When the `dream-checker` review returns defects, present them with severity (critical/warning/info)
- [insp-2] If the user confirms, delegate the fixes to `dream-implementer`
- [insp-3] Re-run the review after the repair
- [insp-4] Max 2 review repair rounds before escalating to the user
- [insp-5] If user declines repair, list the open defects in the merge summary and proceed

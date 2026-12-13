# New Feature Checklist

Use this checklist when adding or changing a Dream feature, and when finishing a fix that touched a feature.

Sections are tagged by condition:
- **Always** — apply to every feature
- **iOS** — apply when the feature has an iOS (SwiftUI) screen
- **Forms** — apply only when feature has editable text inputs
- **Time** — apply only when feature uses dates, timestamps, or time-sensitive logic
- **First Feature** — apply only when adding the first real feature to the empty starter

For detailed rules, see `.claude/best-practices/README.md`.

---

## Structure Checks (Always)

The checks are tests in `archtest/`: run `./gradlew :archtest:test`. Each failure starts with the ID, the module, and the fix; `warning` checks print `WARNING <ID> …` in the output and never fail the build. `./gradlew :archtest:fastArchTest` runs the subset that holds mid-feature (module graph, READMEs); it is the gate `implementer`'s Stop hook runs. `<f>` is the feature name (`expense-details`), `<F>` its accessor stem (`expenseDetails`), `<Dir>` its iOS folder (`ExpenseDetails`). Report each by ID as `passed`, `FAILED`, `warning`, or `not applicable`. Any `FAILED` fails the Gate; a `warning` must be fixed or explained. R3 needs judgment and is checked in the `checker` review. A genuine exception goes in `archtest/.../Exceptions.kt` with its reason, recorded by `general` with the user; never weaken a check to make it pass.

| ID | Check | Test |
|---|---|---|
| M1 | `feature/<f>-domain`, `-api`, `-impl` exist with `build.gradle.kts`; `-data` only if the feature persists or calls the network | `FeatureCompletenessTest` |
| M2 | each of them is `include(":feature:<f>-<layer>")`d in `settings.gradle.kts` | `ModuleGraphTest` |
| M3 | leaf module names are unique across `settings.gradle.kts` | `ModuleGraphTest` |
| R1 | every included module (and `iosApp`) has `README.md` with `## Contents` and `## Uses` | `ReadmeTest` |
| R2 | each README names every `projects.*` dependency of its `build.gradle.kts` by Gradle path (`projects.shared.coreDomain` → `` `:shared:core-domain` ``) | `ReadmeTest` |
| R3 | each changed module's `## Contents` matches its code (entities and fields, actions, screens and states, tests) | review only |
| D1 | domain is pure Kotlin: no Compose, Room, Ktor, Koin, Android imports, and no dependency on `-data`, `-impl`, `-api`, `core-data`, `designsystem`, `navigation`, `core-presentation`, `umbrella-*` | `ModuleGraphTest` |
| D2 | api has no feature, Compose, Koin, or Room dependency and no `org.koin` import | `ModuleGraphTest` |
| D3 | api declares a `NavKey` route type | `ModuleGraphTest` |
| D4 | data does not depend on `-impl`, `core-presentation`, `designsystem`, `navigation`, or Compose | `ModuleGraphTest` |
| D5 | impl depends on its own `-api` and `-domain`, never on its own `-data` | `ModuleGraphTest` |
| P1 | `compose/*` and feature `-impl` `commonMain` import no Android-only API (`android.*`, `java.*`, `androidx.activity`, `androidx.core`, `LocalContext`, `testTagsAsResourceId`, `androidx.compose.ui.res`); that code goes in `androidMain` or `androidApp`, so the Compose code can later add desktop and web targets | `ModuleGraphTest` |
| X1 | no module other than the feature itself and `compose/umbrella-ui` depends on `<F>Impl` | `ModuleGraphTest` |
| X2 | (warning) no other feature or shell module depends on `<F>Data`; cross-feature data reuse is an MVP exception to record in `archtest` `Exceptions.kt` | `ModuleGraphTest` |
| W1 | `compose/umbrella-ui/build.gradle.kts` depends on `<F>Impl` and `<F>Api` | `WiringTest` |
| W2 | every top-level `val xxx = module { }` in impl is referenced in `compose/umbrella-ui/src/commonMain` | `WiringTest` |
| W3 | impl installs Navigation 3 entry providers (`navigation<Route> { }`) | `WiringTest` |
| W4 | every `fun xxxModule()` in data is referenced in `compose/umbrella-ui/src` or `shared/umbrella-core/src` | `WiringTest` |
| T1 | domain, data, and impl each have `*Test.kt` in a test source set | `FeatureCompletenessTest` |
| S1 | (warning) no hardcoded `Text("...")` in impl; text comes from `compose/core-strings` | `StringsTest` |
| S2 | (warning) no raw `androidx.compose.material3` imports in impl unless the exception is documented | `StringsTest` |
| S3 | (warning) Android string keys use the feature prefix (`<f with _>_`) | `StringsTest` |
| S4 | every Android key exists in `iosApp/src/Localizable.xcstrings` with the same English value (`%1$s` ↔ `%@`); iOS-only keys use an `ios_` infix | `StringsTest` |
| I1 | `iosApp/src/<Dir>/Views` and `ViewModels` exist (iOS features) | `FeatureCompletenessTest` |
| I2 | `iosApp/src/<Dir>/Bridge` has Swift files when the feature has `-data` | `FeatureCompletenessTest` |
| I3 | `iosApp/test` has Swift tests that reference the feature | `FeatureCompletenessTest` |
| I4 | `shared/umbrella-core/build.gradle.kts` declares `api(projects.feature.<F>Data)` (and a `configure(...)` line) so Swift export exposes it | `WiringTest` |
| E1 | `maestro/features/<f>/android.yaml` exists with `appId:` equal to `applicationId` in `androidApp/build.gradle.kts` | `FeatureCompletenessTest` |
| E2 | `maestro/features/<f>/ios.yaml` exists when the feature has an iOS screen | `FeatureCompletenessTest` |

The builds, tests, and device launches that follow these checks are listed under "Gate" in `.claude/agents/general.md`.

## Module READMEs First (Always)

- [ ] Write or update each feature module's `README.md` before its code (`.claude/guidance/templates/module-readme-template.md`).
- [ ] List entity fields, actions, screen states, design expectations, and tests in the layer they belong to.
- [ ] Use meaningful timestamp field names with units (e.g., `createdAtMillis`).
- [ ] Note time-sensitive behavior and the `TimeProvider` method it uses in the domain README (see Time section).
- [ ] Add the feature's modules to the `## Uses` list of `shared/umbrella-core/README.md` and `compose/umbrella-ui/README.md` when wiring them.

## Feature Modules (Always)

- [ ] Add `feature/<feature-name>-domain/build.gradle.kts` (`dream.kmp.library`, pure Kotlin).
- [ ] Add `feature/<feature-name>-data/build.gradle.kts` (`dream.kmp.library`) when persistence or network is needed.
- [ ] Add `feature/<feature-name>-api/build.gradle.kts` (`dream.kmp.library`) with `NavKey` route types only; no Koin definitions.
- [ ] Add `feature/<feature-name>-impl/build.gradle.kts` (`dream.feature.impl`, Android-only Compose) with screens, ViewModels, UI state, and Koin module.
- [ ] Leaf directory names must be unique across the project (e.g. `<feature-name>-domain`, never a bare `domain`).
- [ ] For multi-word features, keep folder names, module names, and packages aligned.
- [ ] Add each new module to `settings.gradle.kts` (create dir + `build.gradle.kts` + `include(":feature:<feature-name>-<layer>")`), and add `api(projects.feature.<x>Domain)` / `implementation(...)` dependencies in the consuming `build.gradle.kts` files.
- [ ] Keep repository interfaces in domain, implementations in data.
- [ ] Inject PresentationMapper into ViewModels via Koin `factory` — not in composables.
- [ ] Expose UI models (not domain types) in ViewModel state.
- [ ] Add unit tests for PresentationMapper.
- [ ] No module outside this feature should depend on `feature/<name>-impl`; callers use `api` only.

## Wiring (Always)

- [ ] Add `NavKey` route types in `feature/<feature-name>-api`.
- [ ] Install Navigation 3 entry providers in `feature/<feature-name>-impl` Koin module.
- [ ] Keep shared navigation centralized in `compose/navigation`.
- [ ] Import feature `impl` Koin modules in `compose/umbrella-ui`.
- [ ] Add the feature's data `*Module()` and UI module to `appModules` in `compose/umbrella-ui` (`KoinGraphTest` then verifies them); for Swift, add `api(...)` and a `configure(...)` line in `shared/umbrella-core/build.gradle.kts` (I4).
- [ ] Use Koin compiler plugin DSL; no `@KoinViewModel`, `@Module`, or `@ComponentScan`.
- [ ] Apply the Koin compiler plugin (`alias(libs.plugins.koin.compiler)`) in `build.gradle.kts` of modules using compiler DSL.
- [ ] Add all user-visible strings to `compose/core-strings` before writing UI text.
- [ ] Cross-feature navigation goes through target feature's `api` only.

## Design System (Always)

- [ ] Use `compose/designsystem` components before raw Material3.
- [ ] Use `DreamTheme` tokens for spacing, shape, size, and color.
- [ ] Document any raw Material3 exception with the reason.

## Tests (Always)

- [ ] Add domain tests for model construction, value rules, and repository contracts.
- [ ] Add data tests for entity/domain mapping and repository behavior.
- [ ] Add presentation tests for loading, empty, content, error, action handling, and event emission.
- [ ] Ensure required `commonTest.dependencies` are declared in each module's `build.gradle.kts` before writing tests.

## Git Branching (Always)

- [ ] After the user confirms the plan in the chat, create `feature/<name>` from main.
- [ ] Commit each green slice on the feature branch (`<feature>: slice N - <title>`); never commit to main.
- [ ] After the Gate and the `checker` review are green, present the merge summary in the chat (slices, commit hashes, checks with status) and get explicit approval.
- [ ] On confirm: `git switch main`, `git merge --squash <branch>`, `git commit -m "feat: <feature>"`, `git branch -D <branch>` (`-D`, because git does not see a squash-merged branch as merged). On deny: keep the branch.

## Slice Loop (Always)

- [ ] Update the module READMEs for the slice before implementing it; record changes to earlier-slice definitions under `## Changes`.
- [ ] Iterate with focused module tests; run the full Gate once per slice when those pass, including install and launch on Android and iOS if the slice changed UI. Android-only does not count.
- [ ] Continue to the next slice without asking the user; stop and report only on failure. A failed slice can be rolled back to the previous slice's commit.

## Verification And Commit (Always)

- [ ] Run the full Gate (`.claude/agents/checker.md`) and fix every failure, or record a precise environment blocker.
- [ ] Report each check as `passed`, `FAILED`, `blocked by environment`, `not run`, or `not applicable`; never report an unrun check as passed.
- [ ] Run the reviewers `python3 .claude/hooks/review-gate.py --which` names (`checker` review mode, plus `ui-reviewer` / `security-reviewer` when the diff needs them), fix their defects, and record them with `.claude/hooks/record-review.sh`.
- [ ] Run `git status` and `git diff --cached --stat`; stage only intended files.

---

## iOS SwiftUI Host (iOS)

Apply when the feature has an iOS screen:

- [ ] Create SwiftUI views in `iosApp/src/<FeatureName>/Views/`.
- [ ] Create `@Observable` ViewModels in `iosApp/src/<FeatureName>/ViewModels/`.
- [ ] Create Swift models in `iosApp/src/<FeatureName>/Models/` when needed.
- [ ] Add the feature's own bridge under `iosApp/src/<FeatureName>/Bridge/` (`import FeatureXData`, Swift export). The Kotlin side (`*OrThrow` helpers and the `ios<Feature>Repository()` factory) lives in `feature/<name>-data` (`src/iosMain/kotlin` for the factory), not in `umbrella-core`. Expose it with `api(projects.feature.<x>Data)` (+ domain) and a `configure(projects.feature.<x>Data) { rootPackage = "<pkg>.feature.<x>.data" }` line in `shared/umbrella-core/build.gradle.kts`. Generic bridge types such as `BridgeError` stay in `iosApp/src/Core/`.
- [ ] Add string keys to `iosApp/src/Localizable.xcstrings` matching `strings.xml`.
- [ ] New `.swift` files in `iosApp/src` are picked up automatically (no project sync script).
- [ ] Build, install, and launch with the iOS commands in Gate step 4 of `.claude/agents/checker.md` (`-derivedDataPath build/xcode`).
- [ ] Run the Swift unit tests: `xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<an available simulator>' CODE_SIGNING_ALLOWED=NO` (tests in `iosApp/test`, target `appTests`; list simulators with `xcrun simctl list devices available`). The tests also build the app.

## Responsive Forms And IME (Forms)

Apply only when feature has editable text inputs:

- [ ] Keep primary action reachable while keyboard is open.
- [ ] Use compact single-column form layout on narrow screens.
- [ ] Use adaptive wrapping for chips, tags, and filters.
- [ ] Verify success by outcome state, not keyboard-hidden assertions.

## Storage And Time (Time)

Apply only when feature uses dates, timestamps, or time-sensitive logic:

- [ ] Add Room per `13-offline-first-storage-practices.md` 13.1 Ktor per `12-data-layer-practices.md` 12.4 and DataStore per `14-settings-and-preference-storage.md` 14.3, only in the feature that needs them.
- [ ] Each feature owns its Room database, DAOs, entities, and schema export in its `-data` module.
- [ ] Add `TimeProvider` to `shared/core-domain` per `10-time-and-logical-date-practices.md` 10.1 if it is not there yet.
- [ ] Inject `TimeProvider` — use `nowMillis()`, `today()`, `currentYearMonth()`, `formatDate(...)`, `formatDateTime(...)`.
- [ ] Use a fake `TimeProvider` in time-sensitive tests.
- [ ] Do not add feature-local date formatting helpers in common code.

## First Feature (First Feature)

Apply only when adding the first real feature to the empty starter. The starter ships a placeholder home screen that the first feature replaces:

- [ ] Point `navigatorModule` in `compose/umbrella-ui/src/**/di/UiModule.kt` at the feature's route (`Navigator(startDestination = <FeatureRoute>)`) and add the feature's data and UI Koin modules to `appModules`, passing any platform factories they need.
- [ ] Delete `compose/umbrella-ui/src/**/home/PlaceholderHome.kt` and remove `placeholderHomeModule` from `appModules`.
- [ ] Remove the `placeholder_*` keys from `compose/core-strings` and `iosApp/src/Localizable.xcstrings`.
- [ ] iOS: replace the body of `iosApp/src/ContentView.swift` with the feature's root view (the placeholder uses `DreamEmptyStateView`).
- [ ] Keep `iosApp/test/BridgeErrorTests.swift`; it covers generic bridge code and keeps the `appTests` bundle non-empty.
- [ ] Update `AGENTS.md` (replace the starter's placeholder-home wording with the app and its first feature) and `maestro/README.md` (list the feature's flows).
- [ ] Run the Structure Checks and the full Gate.


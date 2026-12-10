# 40. First Feature and Gate Practices

The starter has no feature modules. Features are built from the architecture rules in this handbook (module shape in 05, layers in 02-04, iOS bridge in 36) and finished with the Gate.

### 40.1 The placeholder home and the first feature

- The starter ships a placeholder home screen: `HomeRoute` and `placeholderHomeModule` in `shared/umbrella-ui` on Android, and an empty state in `ContentView.swift` on iOS.
- The first real feature replaces the placeholder: point `navigatorModule` at the feature's route, add the feature's Koin modules to `initKoin`, delete `PlaceholderHome.kt`, and remove the `placeholder_*` strings on both platforms.
- The "First Feature" section of `.opencode/guidance/new-feature-checklist.md` lists every step.

### 40.2 Finish with the Gate

- Before reporting a feature complete, the agent runs the Gate itself (there is no check script): the Structure Checks in `.opencode/guidance/new-feature-checklist.md`, then the Gradle builds and tests, `xcodebuild test`, and install and launch on both platforms.
- The Structure Checks cover module structure, module READMEs, layer rules, Koin wiring, tests per layer, strings, iOS files, and Maestro flows; each is reported by its ID.
- A failed check blocks success. A check that could not run is reported as `not run` or `blocked by environment`, never as passed.
- Focused module tests are for iteration only; they are not a verification result.

### 40.3 Anti-pattern: keeping placeholder content

- Keeping `HomeRoute`, `PlaceholderHome.kt`, or `placeholder_*` strings after the first real feature counts as a defect.
- Replacement: remove the placeholder per 40.1 before review.

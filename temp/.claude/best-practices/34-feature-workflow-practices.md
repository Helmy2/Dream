# 34. First Feature, Gate And Documentation Practices

The starter has no feature modules. Features are built from the architecture rules in this handbook (module shape in 04, layers in 09-23, iOS bridge in 27) and finished with the Gate.

### 34.1 The placeholder home and the first feature

- The starter ships a placeholder home screen: `HomeRoute` and `placeholderHomeModule` in `compose/umbrella-ui` on Android, and an empty state in `ContentView.swift` on iOS.
- The first real feature replaces the placeholder: point `navigatorModule` at the feature's route, add the feature's Koin modules to `appModules`, delete `PlaceholderHome.kt`, and remove the `placeholder_*` strings on both platforms.
- The "First Feature" section of `.claude/guidance/new-feature-checklist.md` lists every step.

### 34.2 Finish with the Gate

- Before reporting a feature complete, the agent runs the Gate: the Structure Checks (`./gradlew :archtest:test`, IDs in `.claude/guidance/new-feature-checklist.md`), then the Gradle builds and tests, `xcodebuild test`, and install and launch on both platforms.
- The Structure Checks cover module structure, module READMEs, layer rules, Koin wiring, tests per layer, strings, iOS files, and Maestro flows; each is reported by its ID.
- A failed check blocks success. A check that could not run is reported as `not run` or `blocked by environment`, never as passed.
- Focused module tests are for iteration only; they are not a verification result.

### 34.3 Anti-pattern: keeping placeholder content

- Keeping `HomeRoute`, `PlaceholderHome.kt`, or `placeholder_*` strings after the first real feature counts as a defect.
- Replacement: remove the placeholder per 34.1 before review.

### 34.4 Documentation and comments

- every module has a `README.md` (`## Contents`, `## Uses`) kept in step with each change; docs never name modules that no longer exist
- name types, functions and values so the code reads without comments
- comment only what the code cannot say: a platform quirk, a workaround with its upgrade path, a rule exception (a raw Material3 use, S2)
- no KDoc that repeats a signature, no section banners, no commented-out code

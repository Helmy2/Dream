# 40. First Feature and Verification Gate Practices

The starter has no feature modules. Features are built from the architecture rules in this handbook (module shape in 05, layers in 02-04, iOS bridge in 36) and finished with the verification gate.

### 40.1 The placeholder home and the first feature

- The starter ships a placeholder home screen: `HomeRoute` and `placeholderHomeModule` in `shared/umbrella-ui` on Android, and an empty state in `ContentView.swift` on iOS.
- The first real feature replaces the placeholder: point `navigatorModule` at the feature's route, add the feature's Koin modules to `initKoin`, delete `PlaceholderHome.kt`, and remove the `placeholder_*` strings on both platforms.
- The "First Feature" section of `.opencode/guidance/new-feature-checklist.md` lists every step.

### 40.2 Finish with the verification gate

- Run `.opencode/scripts/verify-feature.sh <feature-name>` before reporting a feature complete. It checks module structure, layer rules, Koin wiring, tests per layer, strings, iOS files, and Maestro flows, then runs the build and test ladder.
- A `FAILED` line blocks success. A full run with checks left `not run` is `INCOMPLETE` and exits 1; carry those lines into the verification report as `not run`, never as passed.
- `--quick` runs the structural checks only and is not a verification result.
- `.opencode/scripts/test-verify-feature.sh` breaks a scratch copy in many ways and checks the gate catches each one; run it after editing the gate.

### 40.3 Anti-pattern: keeping placeholder content

- Keeping `HomeRoute`, `PlaceholderHome.kt`, or `placeholder_*` strings after the first real feature counts as a defect.
- Replacement: remove the placeholder per 40.1 before review.

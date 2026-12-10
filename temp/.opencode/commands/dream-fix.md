---
description: Fix a bug, crash, visual or layout problem, or make a small change, in any layer
agent: dream-general
---

Use Dream's fix flow to repair a bug, crash, build failure, or visual/layout problem, or to make a small change, in the current project.

Treat `$ARGUMENTS` as the issue: description, crash log, stack trace, reproduction steps, or screenshot.

Read:
- `.opencode/knowledge-graph/PRODUCT.md`
- `.opencode/guidance/new-feature-checklist.md`
- `specs/decisions.yaml`
- the `README.md` of each module involved

## 1. Size the fix

- **Small** (1-3 files, under ~50 lines, no new module, screen, or dependency; e.g. a typo, a string, spacing, one-line logic): state the issue and the fix in two lines, then go straight to step 3. No branch question: commit on the current branch.
- **Normal** (anything larger): continue with step 2.

If a small fix turns out bigger, switch to normal. If it needs a new module or screen, stop and suggest `/dream-feature`.

## 2. Plan in the conversation (normal fixes)

- Use `dream-research` (deep mode) to find the affected feature, layers, and modules.
- Clarify only what you cannot infer: the exact symptom, platform(s) affected, reproduction steps, whether a log or screenshot exists.
- **Crash log or stack trace given:** skip the plan; diagnose first (step 3), then present the root cause and the fix in one message and continue unless the user objects.
- **Otherwise:** present the suspected root-cause layer, the files to change, and how you will verify. Ask: **questions? edits? confirm? deny?** Do not change code until confirmed.
- On confirm: create the branch `dream/fix/<short-description>` from main.

## 3. Diagnose

Pick what fits the issue (commands: `.opencode/guidance/reference/verification-commands.md`):

- **Crash**: `adb logcat -b crash -d` / `adb logcat` for `FATAL EXCEPTION`; iOS crash reports in `~/Library/Logs/DiagnosticReports/` and `xcrun simctl spawn booted log stream --level error`. Reproduce if no steps were given.
- **Logic, data, state, navigation**: run the affected modules' tests (`./gradlew :feature:<name>-<layer>:testAndroidHostTest`); if they pass but behavior is wrong, compare the behavior with the module READMEs and trace the data flow.
- **Build**: `./gradlew :androidApp:assembleDebug` or the `xcodebuild build` command; capture the first error. Use `dream-research` (external mode) for unfamiliar errors.
- **Visual or layout**: have `dream-tester` capture a screenshot and the `maestro hierarchy` element tree (before). Compare with the states and components the impl README lists. No device? Ask the user for a screenshot.

Map the error to a layer; if it could be several, start with the innermost:

| Error pattern | Likely layer |
|---|---|
| SQL, DAO, entity mapping, network | `data` |
| Model validation, use case logic | `domain` |
| `NavKey`, navigation setup | `api` |
| ViewModel state, Compose rendering | `impl` (Android) |
| SwiftUI view, bridge, `@Observable` | `iosApp` |
| DI resolution, missing module | `umbrella-*` |

## 4. Fix

Delegate to `dream-implementer` with: the issue, the diagnostic output, the root cause, the files to change, and the scope (fix the bug, do not refactor). Pass `platform: android` or `platform: ios` for a one-platform UI fix; run both in parallel when both platforms need the same visual fix. If the fix changes what a module holds or uses, its README is updated in the same change.

## 5. Verify

Run targeted checks for the layer fixed, then the acceptance check:

| Fixed layer | Checks |
|---|---|
| domain / data / api | `./gradlew :feature:<name>-<layer>:testAndroidHostTest` |
| impl (Android) | `./gradlew :feature:<name>-impl:testAndroidHostTest` + `./gradlew :androidApp:assembleDebug` + launch |
| iosApp | `xcodebuild test` + `xcrun simctl` install and launch |
| umbrella / wiring / shared | the full Gate in `.opencode/agents/dream-general.md` |

- **Crash**: relaunch, repeat the original steps, confirm no new crash in the logs.
- **Logic**: the previously wrong behavior now produces the right result; add a test that would have caught it.
- **Visual**: capture the after screenshot and element tree, show before and after, and ask the user whether it is fixed.
- **Normal fixes** also run the full Gate before the merge summary.

Repair until green or a skip condition triggers (`.opencode/guidance/reference/skip-conditions.md`). If the fix breaks another layer, include it in the next round.

## 6. Finish

- Run `git status` and `git diff --stat`; stage only intended files.
- `dream-inspector` reviews the change when more than 2 files changed or a shared module changed.
- **Small fix**: commit on the current branch after the checks pass and report the commit.
- **Normal fix**: commit on the fix branch, present the summary in the chat (root cause, files changed, checks with status), and ask before squash-merging to main. On deny, keep the branch.

Never commit a red, partial, or unreviewed state.

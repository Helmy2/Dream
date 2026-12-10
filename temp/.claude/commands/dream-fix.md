---
description: "Fix a bug, crash, visual or layout problem, or make a small change, in any layer"
argument-hint: "<issue, crash log, or change>"
disable-model-invocation: true
allowed-tools: Bash(git branch:*), Bash(git status:*), Bash(git log:*)
---

Use Dream's fix flow to repair a bug, crash, build failure, or visual/layout problem, or to make a small change, in the current project.

Treat `$ARGUMENTS` as the issue: description, crash log, stack trace, reproduction steps, or screenshot.

## Current state

- Branch: !`git branch --show-current`
- Uncommitted: !`git status --short`
- Recent commits: !`git log --oneline -5`

Read:
- `.claude/guidance/new-feature-checklist.md`
- `specs/decisions.yaml`
- the `README.md` of each module involved

## 1. Size the fix

- **Small** (1-3 files, under ~50 lines, no new module, screen, or dependency; e.g. a typo, a string, spacing, one-line logic): state the issue and the fix in two lines, then go straight to step 3. No branch question: commit on the current branch, unless it is `main`; on `main`, create `dream/fix/<short-description>` first.
- **Normal** (anything larger): continue with step 2.

If a small fix turns out bigger, switch to normal. If it needs a new module or screen, stop and suggest `/dream-feature`.

## 2. Plan in the conversation (normal fixes)

- Use `dream-research` (deep mode) to find the affected feature, layers, and modules.
- Clarify only what you cannot infer: the exact symptom, platform(s) affected, reproduction steps, whether a log or screenshot exists.
- **Crash log or stack trace given:** skip the plan; diagnose first (step 3), then present the root cause and the fix in one message, create `dream/fix/<short-description>` from main, and continue unless the user objects.
- **Otherwise:** present the suspected root-cause layer, the files to change, and how you will verify. Ask: **questions? edits? confirm? deny?** Do not change code until confirmed.
- On confirm: create the branch `dream/fix/<short-description>` from main.

## 3. Diagnose

Have `dream-checker` (run mode) run what fits the issue and report the output; you read it, you do not run builds or device commands yourself:

- **Crash**: check `adb devices` lists a device first (without one, `adb logcat` hangs); `adb logcat -b crash -d` / `adb logcat -d | grep -A30 'FATAL EXCEPTION'`; iOS crash reports in `~/Library/Logs/DiagnosticReports/` and `xcrun simctl spawn booted log show --last 5m --predicate 'messageType == error'`. Never use a log command that does not exit (`adb logcat` without `-d`, `log stream`). Reproduce if no steps were given.
- **Logic, data, state, navigation**: run the affected modules' tests (`./gradlew :feature:<name>-<layer>:testAndroidHostTest`); if they pass but behavior is wrong, compare the behavior with the module READMEs and trace the data flow.
- **Build**: `./gradlew :androidApp:assembleDebug` or the `xcodebuild build` command; capture the first error. Use `dream-research` (external mode) for unfamiliar errors.
- **Visual or layout**: have `dream-checker` capture a screenshot and the `maestro hierarchy` element tree (before). Compare with the states and components the impl README lists. No device? Ask the user for a screenshot.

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

Before any change, state the root cause in one sentence (what is wrong, in which layer, and why). If you cannot, diagnose further; do not fix a symptom.

- **Logic or data bug**: first have `dream-implementer` write a regression test that reproduces it, and have `dream-checker` (run mode) confirm the test fails for the reported reason. Then fix until it passes.
- **Visible change** (layout, copy, colors, a new state) that neither the impl README nor a design the user gave describes: stop and ask what it should look like.

Delegate to `dream-implementer` with: the issue, the diagnostic output, the root cause, the files to change, and the scope (fix the bug, do not refactor). Pass `platform: android` or `platform: ios` for a one-platform UI fix; run both in parallel when both platforms need the same visual fix. If the fix changes what a module holds or uses, its README is updated in the same change.

## 5. Verify

Have `dream-checker` run the targeted checks for the layer fixed (run mode) plus the Structure Checks, then the acceptance check. That is the whole check for a small fix; a normal fix also needs the full Gate (gate mode):

| Fixed layer | Checks |
|---|---|
| domain / data / api | `./gradlew :feature:<name>-<layer>:testAndroidHostTest` + `:iosSimulatorArm64Test`, + `xcodebuild test` when the module is exported to Swift |
| impl (Android) | `./gradlew :feature:<name>-impl:testAndroidHostTest` + `./gradlew :androidApp:assembleDebug` + launch |
| iosApp | `xcodebuild test` + `xcrun simctl` install and launch |
| umbrella / wiring / shared | the full Gate in `.claude/agents/dream-general.md` |

- **Crash**: relaunch, repeat the original steps, confirm no new crash in the logs.
- **Logic**: the regression test written in step 4 now passes, along with the module's other tests.
- **Visual**: capture the after screenshot and element tree, show before and after, and ask the user whether it is fixed.

Repair until green or a repair limit is hit ("Repair Limits" in `.claude/agents/dream-general.md`). If the fix breaks another layer, include it in the next round.

## 6. Finish

- Run `git status` and `git diff --stat`; stage only intended files.
- Before the merge, run the reviewers `python3 .claude/hooks/review-gate.py --which` names for the branch (`dream-checker` review mode for any code change; the UI and security reviewers when the diff needs them), in parallel. Their `critical` and `warning` defects go back to `dream-implementer` without asking, max 2 rounds, then to the user. When green, `.claude/hooks/record-review.sh <reviewers>` on the branch; the review-gate hook blocks the merge without it.
- **Small fix**: commit on the current branch (never `main`; see step 1) after the checks pass and report the commit.
- **Normal fix**: commit on the fix branch, present the summary in the chat (root cause, files changed, checks with status), and ask before squash-merging to main (the merge steps in "After the last slice" in `.claude/agents/dream-general.md`). On deny, keep the branch.

Never commit a red or partial state, and never merge an unreviewed one.

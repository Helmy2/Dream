---
description: "Check a Dream project (Gate, Maestro flows, and review) and repair what fails"
argument-hint: "[review|e2e] [features...]"
---

Check the current Dream project and repair what fails.

`$ARGUMENTS` may start with a mode, followed by feature names (blank = every feature in `settings.gradle.kts`):
- *(no mode)*: the full Gate, Maestro flows, and the review
- `review`: the review only; read-only, no repair
- `e2e`: the Maestro flows only

Read `specs/decisions.yaml`, `.claude/guidance/new-feature-checklist.md`, and the `README.md` of each module involved.

## 1. Check

Have `dream-checker` run in review mode for the features in scope (gate mode for `e2e`, limited to the Maestro step). It reports every check with `passed`, `blocked by environment`, `not run`, or `not applicable`, then `APPROVED` or the defects.

**Maestro flows** (full and `e2e`): if a feature has no flow, have `dream-implementer` write `maestro/features/<feature>/android.yaml` and `ios.yaml` from the impl README's screens and states (`clearState` before `launchApp`, stable selectors such as accessibility labels or text, never indexes; template: `.claude/guidance/templates/maestro-smoke-checklist-template.md`). If Maestro's `launchApp` fails on a physical Android device while `adb install` and `adb shell am start` work, record a Maestro driver blocker and use an emulator when one is available.

## 2. Report

In the chat: every check with its status, the defects by severity, and the blockers with their exact cause. For `review`, stop here.

## 3. Repair (on approval)

Ask before repairing. On yes, create `dream/repair/<desc>` from main and, for each failure or defect, delegate to `dream-implementer` with the failure, what was tried, and the round number (`platform: android` or `ios` for one-platform UI failures). Re-run the failed checks after each round, within the "Repair Limits" in `.claude/agents/dream-general.md`. When green, run `dream-checker` in review mode if the repairs changed more than 2 files or a shared module, commit, show the summary, and ask before squash-merging to main.

Never commit a red, partial, or unreviewed state, and never report a `not run` or `blocked` check as passed.

---
description: "Check a Dream project (Gate, Maestro flows, and review) and repair what fails"
argument-hint: "[review|e2e] [features...]"
disable-model-invocation: true
allowed-tools: Bash(git branch:*), Bash(git status:*), Bash(git log:*)
---

Check the current Dream project and repair what fails.

## Current state

- Branch: !`git branch --show-current`
- Uncommitted: !`git status --short`
- Recent commits: !`git log --oneline -5`

`$ARGUMENTS` may start with a mode, followed by feature names (blank = every feature in `settings.gradle.kts`):
- *(no mode)*: the full Gate, Maestro flows, and the review
- `review`: the code review only (no builds or devices); read-only, no repair
- `e2e`: install, launch, and the Maestro flows only

Read `specs/decisions.yaml`, `.claude/guidance/new-feature-checklist.md`, and the `README.md` of each module involved.

## 1. Check

Have `dream-checker` run for the features in scope: gate mode then review mode (no mode), review mode (`review`), or e2e mode (`e2e`). It reports every check with its status, then `APPROVED` or the defects. With no mode or `review`, also run `dream-ui-reviewer` and `dream-security-reviewer` over the same scope, in parallel with the checker's review.

**Maestro flows** (full and `e2e`): a feature with no flow fails Structure Checks E1/E2 (`FAILED`). Writing it is part of the repair: on approval, `dream-implementer` writes `maestro/features/<feature>/android.yaml` and `ios.yaml` from the impl README's screens and states (`clearState` before `launchApp`, stable selectors such as accessibility labels or text, never indexes; template: `.claude/guidance/templates/maestro-smoke-checklist-template.md`). If Maestro's `launchApp` fails on a physical Android device while `adb install` and `adb shell am start` work, record a Maestro driver blocker and use an emulator when one is available.

## 2. Report

In the chat: every check with its status, the defects by severity, and the blockers with their exact cause. For `review`, stop here.

## 3. Repair (on approval)

Ask before repairing. On yes, create `dream/repair/<desc>` from main and, for each failure or defect, delegate to `dream-implementer` with the failure, what was tried, and the round number (`platform: android` or `ios` for one-platform UI failures). Re-run the failed checks after each round, within the "Repair Limits" in `.claude/agents/dream-general.md`. When green, commit, run the reviewers `python3 .claude/hooks/review-gate.py --which` names for the repair branch and record them (`.claude/hooks/record-review.sh`), show the summary, and ask before squash-merging to main (merge steps: "After the last slice" in `.claude/agents/dream-general.md`).

Never commit a red or partial state, never merge an unreviewed one, and never report a `not run` or `blocked` check as passed.

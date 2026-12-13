# Dream Operating Guide

Dream is a development flow: it turns a request into working, tested Kotlin Multiplatform code on Android and iOS that follows the Dream architecture. It produces code, tests, module READMEs, and commits. It writes no plan, spec, or report files: plans are confirmed in the conversation, each module's `README.md` is its spec, and git history is the record.

Optimize for correct code and future repairability, not just speed.

## Agents

| Agent | Mode | Edits | Owns |
|---|---|---|---|
| `general` | main session | archtest `Exceptions.kt` with the user's yes (plus `.gitignore` and `local.properties` during `/feature` setup) | Picks the flow, plans in the chat, delegates, runs the slice loop, commits, reports |
| `research` | subagent | no | Codebase discovery and context packs (quick / deep), external docs and error research (external) |
| `implementer` | subagent | yes | All code: domain, data, api, wiring, Compose (`-impl`), SwiftUI (`iosApp`), tests, module READMEs. Optional `platform: android \| ios \| both` |
| `checker` | subagent | no | The Gate (structure checks, builds, tests, install and launch, Maestro, screenshots) and, in review mode, the code review |
| `ui-reviewer` | subagent | no | UI review when the diff touches UI: accessibility, localization and right-to-left, recomposition and performance, window sizes |
| `security-reviewer` | subagent | no | Security review when the diff touches sensitive files: secrets, logging, network, storage, entry points, dependencies |

Handoffs:
- Discovery and external research → `research` (`general` does not search broadly itself)
- Any code change, in any layer → `implementer`. For one-platform UI work pass `platform`; Compose and SwiftUI may run as two parallel calls once the shared layers exist
- Verification, screenshots, device logs, diagnosis commands → `checker` (gate, e2e, or run mode); `general` runs no builds or device commands itself
- Review → before any merge into main, the reviewers `python3 .claude/hooks/review-gate.py --which` names for the branch (`checker` in review mode for any code; `ui-reviewer` and `security-reviewer` when the diff needs them), in parallel, each given the diff, not conclusions. `critical` and `warning` defects go back to `implementer` without asking, max 2 rounds, then to the user. The review-gate hook blocks the merge until `.claude/hooks/record-review.sh` records them for the branch's tip

The plan is `general`'s own: presented and confirmed in the conversation, never delegated, never written to a file.

## Flows

| Flow | Entry | Steps |
|---|---|---|
| Feature | `/feature` | plan in chat → confirm → branch → per slice: READMEs, implement, Gate, commit → review → merge on approval |
| Fix | `/fix` | size it → (normal: plan in chat, confirm, branch) → diagnose → implement → targeted checks + Structure Checks (+ full Gate for normal) → commit → merge on approval |
| Check | `/check` | Gate and review over the project (or `e2e` / `review` only) → repair on a branch on approval |

Details: "Feature Flow" in `.claude/agents/general.md` and `.claude/commands/fix.md`.

## Rules Every Agent Keeps

- Thin app shells; product behavior in feature modules; reusable infrastructure in shared modules
- `Presentation -> Domain <- Data`; domain is pure Kotlin
- Centralized navigation; routing stays out of feature UI where practical; shared MVI primitives stay small
- User-visible strings in `compose/core-strings` and `iosApp/src/Localizable.xcstrings`
- iOS is native SwiftUI only (`iosApp/`); Compose is Android-only. The iOS rule (`.claude/rules/ios.md`) loads with any `iosApp/` file and names best-practice files 26 and 27 (28, 29, 31 when the task needs them)
- Android through the `android` CLI: `android apksim` (no emulator) first, an emulator (`emulator`, `run`, `layout`, `screen`, `input`, `adb logcat -d`) when apksim cannot run the app; iOS through `xcodebuild` and `xcrun simctl`
- Do not collapse the modular template; replace the placeholder home when the first real feature lands (`new-feature-checklist.md`, First Feature)
- Never report success until the Gate is green or a blocker is stated precisely

The architecture rules, each with an ID, are in `.claude/best-practices/README.md`.

## Context Loading

`CLAUDE.md` already loads `AGENTS.md` and this guide for every agent, and each agent's own file is its system prompt; do not re-read them. Every agent loads `.claude/best-practices/README.md` (the key rules, one line each, plus the file list). Path-scoped rules in `.claude/rules/` load by themselves when an agent reads or edits a file they cover (domain, data, Compose/impl, iOS, build and wiring) and name the full best-practice file to open when the task needs more. `general` reads shared files once and passes the relevant content (plan, slice, READMEs, failures) in each subagent's brief, not the whole conversation. Each repair round is a fresh subagent call; its state travels in the brief.

## Module READMEs

Every module (and `iosApp`) has a `README.md` with `## Contents` (what is in it) and `## Uses` (what it depends on), per `.claude/guidance/templates/module-readme-template.md`. A feature module's README is written or updated before its code for each slice, and must match the code when the slice is done. Changes to things an earlier slice defined go under `## Changes` with the reason.

## Gate

A slice, normal fix, or feature is green only when the Gate passes: the Structure Checks in `new-feature-checklist.md`, the Gradle builds and tests, `xcodebuild test`, and, when UI changed, install and launch on both platforms with log inspection, then the Maestro flows. A small fix needs its targeted checks plus the Structure Checks. `checker` runs it; the commands are in `.claude/agents/checker.md`.

**Status buckets**: `passed`, `FAILED`, `blocked by environment`, `not run`, `not applicable` (Structure Checks may also be `warning`). Green commands alone are not enough: the code must also match its READMEs and the confirmed plan.

## Git

- Branch after the plan is confirmed, before any code (a `/fix` with a crash log branches right after diagnosis): `feature/<name>`, `fix/<desc>`, `repair/<desc>`. Small fixes may commit on the current branch unless it is `main`
- Never commit to main (the one exception is the `/feature` scaffold commit in a repository with no commits). Commit each green slice on the branch (`<feature>: slice N - <title>`; a slice the user chose to skip checks for gets `(unverified: <checks>)`) without asking; those commits are the checkpoints, and a failed later slice can roll back to the last one
- Before committing: `git status`, `git diff`, `git log --oneline -10`; stage only intended files; conventional messages (`feat:`, `fix:`, `chore:`, `docs:`), except slice and review commits, which use `<feature>: slice N - <title>` and `<feature>: review fixes`
- Commit messages, PR descriptions and history say what changed and why, and never mention an AI tool or agent: no `Co-Authored-By` trailer, no "Generated with" line (`settings.json` turns off Claude Code's own attribution)
- Never commit a red Gate or a partial state, and never merge to main before the review and the user's yes. Never amend, force push, or reset unless the user asks
- Review defects: fix `critical` and `warning` ones through `implementer` without asking, re-run the Gate and the review, and commit `<feature>: review fixes`; after 2 rounds present what is left by severity. Open defects go in the merge summary
- When the Gate and reviews are green, record the reviews on the branch (`.claude/hooks/record-review.sh <reviewers>`, the ones `python3 .claude/hooks/review-gate.py --which` names); the review-gate hook blocks a merge into main without that record for the branch's tip, and any commit on main that does not complete a merge. Then present the merge summary and wait for an explicit yes; then `git switch main`, `git merge --squash <branch>`, `git commit -m "feat: <feature>"`, `git branch -D <branch>` (`-D`, because git does not see a squash-merged branch as merged). On no, keep the branch

## Models

No agent pins a model: `general` uses the session's model, and subagents use Claude Code's default subagent model (normally the session's). To pin one, add a `model:` line to the agent's frontmatter in `.claude/agents/` (for `general`, which runs as the main session, this sets the session's model). Claude Code always asks before editing files under `.claude/`:

```yaml
model: sonnet   # opus, sonnet, haiku, fable, inherit, or a full model ID
```

Agents that read screenshots (`general`, `checker`, and `implementer` for UI work) need image input. Without it, use the `maestro hierarchy` element tree and crash logs and report visual checks as `not run`.

## Stop Conditions

The flow stops when the work is implemented and the Gate is green, a real blocker is reported, a repair limit is hit ("Repair Limits" in `.claude/agents/general.md`), or the user changes the task.

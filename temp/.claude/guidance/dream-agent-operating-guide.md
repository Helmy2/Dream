# Dream Operating Guide

Dream is a development flow: it turns a request into working, tested Kotlin Multiplatform code on Android and iOS that follows the Dream architecture. It produces code, tests, module READMEs, and commits. It writes no plan, spec, or report files: plans are confirmed in the conversation, each module's `README.md` is its spec, and git history is the record. The only file under `specs/` is `specs/decisions.yaml`.

Optimize for correct code and future repairability, not just speed.

## Agents

| Agent | Mode | Edits | Owns |
|---|---|---|---|
| `dream-general` | main session | `specs/decisions.yaml` only | Picks the flow, plans in the chat, delegates, runs the slice loop, commits, reports |
| `dream-research` | subagent | no | Codebase discovery and context packs (quick / deep), external docs and error research (external) |
| `dream-implementer` | subagent | yes | All code: domain, data, api, wiring, Compose (`-impl`), SwiftUI (`iosApp`), tests, module READMEs. Optional `platform: android \| ios \| both` |
| `dream-checker` | subagent | no | The Gate (structure checks, builds, tests, install and launch, Maestro, screenshots) and, in review mode, the code review |

Handoffs:
- Discovery and external research → `dream-research` (`dream-general` does not search broadly itself)
- Any code change, in any layer → `dream-implementer`. For one-platform UI work pass `platform`; Compose and SwiftUI may run as two parallel calls once the shared layers exist
- Verification, screenshots, device logs → `dream-checker` (gate mode)
- Review → `dream-checker` (review mode) for every feature, a fix that changed more than 2 files, and any change to `shared/*` or the architecture rules. Defects go back to `dream-implementer`, max 2 rounds, then to the user

The plan is `dream-general`'s own: presented and confirmed in the conversation, never delegated, never written to a file.

## Flows

| Flow | Entry | Steps |
|---|---|---|
| Feature | `/dream-feature`, `/dream-create` | plan in chat → confirm → branch → per slice: READMEs, implement, Gate, commit → review → merge on approval |
| Fix | `/dream-fix` | size it → (normal: plan in chat, confirm, branch) → diagnose → implement → targeted checks (+ Gate for normal) → commit → merge on approval |
| Check | `/dream-check` | Gate and review over the project (or `e2e` / `review` only) → repair on a branch on approval |

Details: "Feature Flow" in `.claude/agents/dream-general.md` and `.claude/commands/dream-fix.md`.

## Rules Every Agent Keeps

- Thin app shells; product behavior in feature modules; reusable infrastructure in shared modules
- `Presentation -> Domain <- Data`; domain is pure Kotlin
- Centralized navigation; routing stays out of feature UI where practical; shared MVI primitives stay small
- User-visible strings in `shared/core-strings` and `iosApp/src/Localizable.xcstrings`
- iOS is native SwiftUI only (`iosApp/`); Compose is Android-only. Load the iOS best-practice files (26-29, 31) before editing iOS code
- Android devices through Android CLI and `adb`; iOS through `xcodebuild` and `xcrun simctl`
- Do not collapse the modular template; replace the placeholder home when the first real feature lands (`new-feature-checklist.md`, First Feature)
- Never report success until the Gate is green or a blocker is stated precisely

The architecture rules, each with an ID, are in `.claude/best-practices/README.md`.

## Context Loading

Every agent loads its own file and `.claude/best-practices/README.md` (every rule in one line, plus the file list). Then only the best-practice files for the layers it touches. `dream-general` reads shared files once and passes the relevant content (plan, slice, READMEs, failures) in each subagent's brief, not the whole conversation. Each repair round is a fresh subagent call; its state travels in the brief.

## Module READMEs

Every module (and `iosApp`) has a `README.md` with `## Contents` (what is in it) and `## Uses` (what it depends on), per `.claude/guidance/templates/module-readme-template.md`. A feature module's README is written or updated before its code for each slice, and must match the code when the slice is done. Changes to things an earlier slice defined go under `## Changes` with the reason.

## Gate

A slice, fix, or feature is green only when the Gate passes: the Structure Checks in `new-feature-checklist.md`, the Gradle builds and tests, `xcodebuild test`, and, when UI changed, install and launch on both platforms with log inspection. `dream-checker` runs it; the commands are in `.claude/agents/dream-checker.md`.

**Status buckets**: `passed`, `blocked by environment`, `not run`, `not applicable`. Green commands alone are not enough: the code must also match its READMEs and the confirmed plan.

## Git

- Branch after the plan is confirmed, before any code: `dream/feature/<name>`, `dream/fix/<desc>`, `dream/repair/<desc>`. Small fixes may commit on the current branch
- Never commit to main. Commit each green slice on the branch (`<feature>: slice N - <title>`) without asking; those commits are the checkpoints, and a failed later slice can roll back to the last one
- Before committing: `git status`, `git diff`, `git log --oneline -10`; stage only intended files; conventional messages (`feat:`, `fix:`, `chore:`, `docs:`)
- Never commit a red Gate, an unapproved review, or a state the user has not approved. Never amend, force push, or reset unless the user asks
- Review defects: present them by severity, fix them through `dream-implementer` if the user agrees, re-run the review; after 2 rounds escalate. Open defects the user declines go in the merge summary
- When the Gate and review are green, present the merge summary and wait for an explicit yes; then squash-merge to main and delete the branch. On no, keep the branch

## Models

No agent pins a model: every agent uses the session's model and subagents inherit it. `/dream-init` lets the user pin one: `dream-general` runs as the main session, so its model is `"model"` in `.claude/settings.json` (or `/model`); each subagent takes a `model:` line in its frontmatter in `.claude/agents/`:

```yaml
model: sonnet   # opus, sonnet, haiku, inherit, or a full model ID
```

Agents that read screenshots (`dream-general`, `dream-checker`, and `dream-implementer` for UI work) need image input. Without it, use the `maestro hierarchy` element tree and crash logs and report visual checks as `not run`.

## Stop Conditions

The flow stops when the work is implemented and the Gate is green, a real blocker is reported, a repair limit is hit ("Repair Limits" in `.claude/agents/dream-general.md`), or the user changes the task.

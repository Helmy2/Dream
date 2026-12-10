# Dream OpenCode Operating Guide

## Purpose

Defines default behavior for OpenCode agents developing Dream projects.

**Use with**: `opencode-agent-map.md`, `new-feature-checklist.md`, `.opencode/knowledge-graph/`, `AGENTS.md`.

## Default Mission

Dream is a development flow: it turns a request into working, tested Kotlin Multiplatform code on Android and iOS that follows the Dream architecture. It produces code, tests, module READMEs, and commits. It writes no plan, spec, or report files: plans are confirmed in the conversation, each module's `README.md` is its spec, and git history is the record. The only file under `specs/` is `specs/decisions.yaml`.

Optimize for correct code and future repairability, not just speed.

## Flows

- **Feature** (`/dream-feature`, `/dream-create`): plan in the chat with slices, user confirms, then a slice loop on a feature branch. See "Feature Flow" in `.opencode/agents/dream-general.md`.
- **Fix** (`/dream-fix`): bugs, crashes, build failures, visual problems, small changes. Small fixes go straight to diagnosis; normal fixes are planned in the chat first. See `.opencode/commands/dream-fix.md`.
- **Verify** (`/dream-verify`), **End to end** (`/dream-e2e`), **Review** (`/dream-review`).

Agents and handoffs: `opencode-agent-map.md`.

## Module READMEs

Every module (and `iosApp`) has a `README.md` with `## Contents` (what is in it) and `## Uses` (what it depends on), per `.opencode/guidance/templates/module-readme-template.md`. A feature module's README is written or updated before its code for each slice, and must match the code when the slice is done. Changes to things an earlier slice defined go under `## Changes` with the reason.

## Gate

A slice, fix, or feature is green only when the Gate passes: the Structure Checks in `new-feature-checklist.md`, the Gradle builds and tests, `xcodebuild test`, and, when UI changed, install and launch on both platforms with log inspection. Details: "Gate" in `.opencode/agents/dream-general.md`. Commands: `.opencode/guidance/reference/verification-commands.md`.

**Status buckets**: `passed`, `blocked by environment`, `not run`, `not applicable`. Green commands alone are not enough: the code must also match its READMEs and the confirmed plan.

## Inspector Threshold

`dream-inspector` reviews:
- every new feature
- fixes changing more than 2 files
- changes to shared modules (`shared/core-*`, `shared/designsystem`, `shared/navigation`, `shared/umbrella-*`) or architecture rules

## Non-Negotiable Rules

See `.opencode/guidance/reference/non-negotiable-rules.md`.

## Template Usage Rules

Code-writing agents should:
- Preserve valid module boundaries
- Reuse shared core, design system, navigation, build-logic modules
- Avoid collapsing the modular template
- Replace the placeholder home screen when the first real feature lands (`new-feature-checklist.md`, First Feature)

Should not: move logic to app shells, bypass shared infrastructure, introduce cross-feature `impl` coupling.

## Git Rules

See `.opencode/knowledge-graph/rules-condensed.md` ([git-*], [cmt-*]). Summary: work on a `dream/feature/*` or `dream/fix/*` branch (small fixes may commit on the current branch), commit green slices only, never commit to main, and squash-merge only after the user confirms the summary in the chat.

## Repair Rules

1. `dream-general` identifies the failing module from the tester output
2. `dream-research` gathers context if needed
3. A fresh `dream-implementer` call applies the minimal fix; its brief carries the iteration number, what failed, and what was already tried
4. `dream-tester` reruns the failed checks

Repair until green, a real blocker is identified, or a skip condition triggers (`.opencode/guidance/reference/skip-conditions.md`).

## Context Management

- **Tiered loading**: Tier 1 is the agent file + `.opencode/knowledge-graph/rules-condensed.md`; Tier 2 the layer's best-practice files; Tier 3 only what `rules-index.md` points to for the task.
- **Narrow briefs**: `dream-general` reads shared files once and passes the relevant content (plan, slice, READMEs, failures) in each subagent's brief instead of the whole conversation.
- **Fresh subagent per repair round**: state travels in the brief, not in files.

## Model Selection

Agents use the session's model unless the project pins one; see `opencode-agent-map.md`. Do not assume a model can read images; if it cannot, report visual checks as `not run`.

## Stop Conditions

The flow stops when the work is implemented and the Gate is green, a real blocker is reported, a skip condition triggers, or the user changes the task.

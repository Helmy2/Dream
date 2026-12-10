---
description: "Generate or update a Dream feature"
argument-hint: "<feature request>"
disable-model-invocation: true
allowed-tools: Bash(git branch:*), Bash(git status:*), Bash(git log:*)
---

Use Dream's feature flow to add or update a feature in the current project.

Treat `$ARGUMENTS` as the feature request.

## Current state

- Branch: !`git branch --show-current`
- Uncommitted: !`git status --short`
- Recent commits: !`git log --oneline -5`

Read:
- `.claude/guidance/new-feature-checklist.md`
- relevant `.claude/best-practices/*.md`
- `specs/decisions.yaml`
- the `README.md` of every module the feature will touch

Then run the **Feature Flow** in `.claude/agents/dream-general.md`:

1. **Plan in the chat**: goal, modules, screens with states, storage and time behavior, dependencies, and slices with acceptance lines. Ask **questions? edits? confirm? deny?** No code and no files until the user confirms.
2. **Branch** `dream/feature/<feature-name>` from main. Check first that `git status` works and the Android SDK is found (`ANDROID_HOME` or `local.properties`); report a precise blocker otherwise.
3. **Slice loop**: for each slice, `dream-implementer` updates the module READMEs, then implements and tests every layer the slice touches (Compose and SwiftUI may run in parallel); `dream-checker` runs the Gate; repair within the repair limits; commit the green slice on the branch; continue without asking.
4. **Finish**: the reviewers `review-gate.py --which` names review the whole feature ("After the last slice" in `.claude/agents/dream-general.md`), then present the merge summary (slices, commits, checks with status) and ask before squash-merging to main.

Record new architecture decisions, storage choices, or cross-feature reuse exceptions in `specs/decisions.yaml`.

Never commit to main, and never commit a slice that is not green. If unrelated changes make safe staging unclear, stop and report the blocker.

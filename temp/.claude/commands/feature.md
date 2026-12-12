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
- the `README.md` of every module the feature will touch
- for the first feature in the starter, the "First Feature" section of the checklist

Then run the **Feature Flow** in `.claude/agents/general.md`:

1. **Plan in the chat**: goal, modules, screens with states, storage and time behavior, dependencies, and slices with acceptance lines. Ask **questions? edits? confirm? deny?** No code and no files until the user confirms.
2. **Set up**, skipping what is already in place and reporting any blocker precisely:
   - Git: if this is not a repository, `git init -b main`.
   - Android SDK: take `ANDROID_HOME`, then `ANDROID_SDK_ROOT`, then `~/Library/Android/sdk`; write `sdk.dir=<path>` to `local.properties` if it is missing or wrong, and confirm `platform-tools/adb` exists.
   - First commit: only if the repository has no commits, stage everything and commit `chore: project scaffold` on `main`.
3. **Branch** `feature/<feature-name>` from main.
4. **Slice loop**: for each slice, `implementer` updates the module READMEs, then implements and tests every layer the slice touches (Compose and SwiftUI may run in parallel); `checker` runs the Gate; repair within the repair limits; commit the green slice on the branch; continue without asking.
5. **Finish**: the reviewers `review-gate.py --which` names review the whole feature ("After the last slice" in `.claude/agents/general.md`), then present the merge summary (slices, commits, checks with status) and ask before squash-merging to main.

A storage choice or other architecture decision goes in the README of the module it shapes; a cross-feature reuse exception goes in `archtest` `Exceptions.kt` with the user's yes.

Never commit to main after the scaffold commit, and never commit a slice that is not green. If unrelated changes make safe staging unclear, stop and report the blocker.

---
description: Verify and repair a Dream project
agent: dream-general
---

Use Dream's verify-and-repair flow on the current project.

Read:
- `.opencode/knowledge-graph/PRODUCT.md`
- `.opencode/guidance/new-feature-checklist.md`
- `specs/decisions.yaml`
- the `README.md` of each module involved

Then:

1. **Preflight**: `git status` works, the Android SDK is found (`ANDROID_HOME` or `local.properties`), an Android device/emulator and an iOS simulator are available. Record any blocker precisely.
2. **Gate**: have `dream-tester` run the full Gate (`.opencode/agents/dream-general.md`) for every feature in `settings.gradle.kts`: Structure Checks, Gradle builds and tests, `xcodebuild test`, install and launch on both platforms with log inspection.
3. **Repair** each failure: diagnose from the tester output, then on a branch `dream/repair/<desc>` from main, delegate to `dream-implementer` (`platform: android` or `ios` for one-platform UI failures) with the failure, what was already tried, and the iteration number. Re-run the failed checks after each round, and check the skip conditions (`.opencode/guidance/reference/skip-conditions.md`).
4. **Review**: `dream-inspector` when the repairs changed more than 2 files or a shared module.
5. **Report in the chat**: every check with `passed`, `blocked by environment`, `not run`, or `not applicable`, the repairs made, and their commits. Ask before squash-merging the repair branch to main.

Never commit a red, partial, or unreviewed state, and never report a `not run` or `blocked` check as passed.

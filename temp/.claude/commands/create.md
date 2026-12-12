---
description: "Set up this project and build its MVP"
argument-hint: "<product request>"
disable-model-invocation: true
---

Build an MVP from the user's product request in this project with the feature flow.

Treat `$ARGUMENTS` as the product request. Do not ask the user for spec files; derive everything from the request.

Read:
- `.claude/guidance/new-feature-checklist.md` (including "First Feature")
- relevant `.claude/best-practices/*.md`

Then:

1. **Set up**, skipping what is already in place and reporting any blocker precisely:
   - Git: if this is not a repository, `git init -b main`.
   - Android SDK: take `ANDROID_HOME`, then `ANDROID_SDK_ROOT`, then `~/Library/Android/sdk`; write `sdk.dir=<path>` to `local.properties` if it is missing or wrong, and confirm `platform-tools/adb` exists.
   - Tools: `java -version` (17+), `xcodebuild -version`, `./gradlew --version`, `maestro --version`, `adb devices`, `xcrun simctl list devices available`. Each is `passed` or `blocked by environment`.
   - Build: `checker` runs `./gradlew :shared:core-domain:assemble`; a failure here is an environment blocker, not a product defect.
   - First commit: only if the repository has no commits, stage everything and commit `chore: project scaffold` on `main`. Feature branches start from it.
2. **Plan in the chat**: split the product request into features, in build order, and show each feature's slices with acceptance lines (see "Feature Flow" in `.claude/agents/general.md`). Ask **questions? edits? confirm? deny?** No code until confirmed.
3. **Build** each feature in order with the Feature Flow: its own branch `feature/<feature-name>`, module READMEs before code, slice loop with the Gate per slice, review at the end, and the user's confirmation before each merge to main. The first feature replaces the placeholder home screen. If the user declines a merge, ask whether to branch the next feature from that feature's branch (it builds on it) or from main (it does not).

Never commit to main after the scaffold commit, and never commit a slice that is not green.

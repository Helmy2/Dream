---
description: "Initialize a Dream project (git, Android SDK, tooling check)"
argument-hint: "[app or package hints]"
disable-model-invocation: true
---

Initialize the project environment for Dream development. Run this once after copying the template.

Treat `$ARGUMENTS` as optional override hints (e.g., app name, package name).

### Steps

1. **Git initialization** — If the project is not yet a git repository:
   - Run `git init -b main`
   - Create an initial `.gitignore` from the template defaults if one doesn't exist
   - Stage all files and create the initial commit `init: Dream project scaffold` on `main` (the only commit Dream makes on main: feature and fix branches start from it)
   - Verify `git status`, `git diff`, and `git log --oneline -10` all work
   - Report "git: initialized" or "git: already a repository"

2. **Android SDK detection** — Check for a usable Android SDK:
   - Check `ANDROID_HOME`, then `ANDROID_SDK_ROOT`, then `~/Library/Android/sdk`
   - If found and `local.properties` is missing or has the wrong path, write `sdk.dir=<path>` to `local.properties`
   - Verify `adb` is available at `$SDK/platform-tools/adb`
   - Report "Android SDK: <path>" or "blocked: Android SDK not found"

3. **Platform tooling verification**:
    - Check `java -version` (JDK 17+ required)
    - Check `xcodebuild -version` (macOS only; required for the iOS app)
    - Check `./gradlew --version` (Gradle wrapper)
    - Check `xcrun simctl list` (macOS only)
    - Check `maestro --version` (Gate step 5 runs the Maestro flows; report as blocked if missing)
    - Check `adb devices` and `xcrun simctl list devices available` (a device or emulator, and an iPhone simulator)
    - Report each as "passed" or "blocked by environment"

4. **`specs/` directory structure**:
   - Create `specs/` if missing
   - Create `specs/decisions.yaml` with a stub:
     ```yaml
     # Architecture Decisions
     ```
   - Report "specs/: initialized"

5. **Build verification**:
   - Run `./gradlew :shared:core-domain:assemble` to verify the Gradle build is structurally valid
   - If this fails, report the error as a build environment blocker (do not interpret Gradle output as a product defect at this stage)
   - Report "build: passed" or "build: <error summary>"

6. **Readiness report** — Output a summary table:
    ```
    | Check                    | Status                         |
    |--------------------------|--------------------------------|
    | git                      | initialized                    |
    | Android SDK              | /path                          |
    | JDK                      | 17+                            |
    | Xcode                    | passed                         |
    | Maestro                  | available / blocked            |
    | Device / simulator       | <device>, <iPhone> / blocked   |
    | specs/                   | initialized                    |
    | Gradle build             | passed                         |
    | Models                   | default / custom               |
    ```

7. **Model configuration** — Ask the user which models Dream should use. Use the `AskUserQuestion` tool (or ask in plain text when it is unavailable, e.g. in headless runs) with these two options, recommended first:
   - **Default (recommended)**: write nothing. `dream-general` uses the session's model, and subagents without a `model:` line use Claude Code's default subagent model (normally the session's).
   - **Custom**: ask for a model per agent: an alias (`opus`, `sonnet`, `haiku`) or a full model ID
   - Only for custom: write each agent's model, `dream-general` included, as a `model:` line in its frontmatter in `.claude/agents/` (these files are committed, so the choice applies to everyone on the project)
   - Never overwrite an existing model setting without showing it to the user and getting a yes
   - Report "models: default" or "models: custom" in the readiness table
   - If the chosen model has no image input, warn that `dream-checker` cannot read screenshots; it must rely on the `maestro hierarchy` element tree and crash logs, and the report must say which visual checks were not run

### Notes

- This command is safe to re-run — it skips steps that are already complete
- Do not generate any feature code during init
- Make no commit besides the initial scaffold commit in step 1
- Report in the chat only; do not write a report file

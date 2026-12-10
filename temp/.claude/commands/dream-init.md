---
description: "Initialize a Dream project (git, Android SDK, tooling check)"
argument-hint: "[app or package hints]"
---

Initialize the project environment for Dream development. Run this once after copying the template.

Treat `$ARGUMENTS` as optional override hints (e.g., app name, package name).

### Steps

1. **Git initialization** — If the project is not yet a git repository:
   - Run `git init`
   - Create an initial `.gitignore` from the template defaults if one doesn't exist
   - Stage all files and create an initial commit with message `init: Dream project scaffold`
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
    - Check `maestro --version` (needed for `/dream-check e2e`; report as blocked if missing)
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
    | Check                    | Status        |
    |--------------------------|---------------|
    | git                      | initialized   |
    | Android SDK              | /path         |
    | Maestro (via `/dream-check e2e`) | available/blocked | |
    | Xcode                    | passed        |
    | JDK                      | 17+           |
    | specs/               | initialized   |
    | Gradle build             | passed        |
    | Models                   | current session model / custom |
    ```

7. **Model configuration** — Ask the user which models Dream should use. Use the `AskUserQuestion` tool with these two options, recommended first:
   - **Current model (recommended, default)**: every agent uses the model selected in this session. Write nothing; subagents without a `model:` line inherit the session's model.
   - **Custom**: ask for a model per agent: an alias (`opus`, `sonnet`, `haiku`) or a full model ID
   - Only for custom: write `dream-general`'s model as `"model"` in `.claude/settings.json` and each subagent's as a `model:` line in its frontmatter in `.claude/agents/`
   - Never overwrite an existing model setting without showing it to the user and getting a yes
   - Report "models: current session model" or "models: custom" in the readiness table
   - If the chosen model has no image input, warn that `dream-checker` cannot read screenshots; it must rely on the `maestro hierarchy` element tree and crash logs, and the report must say which visual checks were not run

### Notes

- This command is safe to re-run — it skips steps that are already complete
- Do not generate any feature code during init
- Do not commit unless the user explicitly asks for it after reviewing the readiness report
- Report in the chat only; do not write a report file

# Dream Agent Instructions

Dream is a local-first AI app builder for Kotlin Multiplatform apps. This repository now centers on [temp](temp): the self-contained starter project that the initializer copies and renames.

## Start Here

When working on Dream itself, read in this order:

1. [ONBOARDING.md](ONBOARDING.md)
2. [temp/AGENTS.md](temp/AGENTS.md)
3. [temp/.claude/guidance/agent-operating-guide.md](temp/.claude/guidance/agent-operating-guide.md)
4. Relevant topic files in [temp/.claude/best-practices/](temp/.claude/best-practices/README.md)

Prefer linking to those documents in discussions and change summaries instead of restating them.

## Repository Map

- [temp](temp): canonical starter project copied by the initializer
- [ONBOARDING.md](ONBOARDING.md): human-readable guide to the project architecture, workflow, and validation model
- [temp/maestro/](temp/maestro): Android and iOS smoke-flow scaffolding
- [temp/CLAUDE.md](temp/CLAUDE.md) and [temp/.claude/settings.json](temp/.claude/settings.json): load the starter's instructions, run the main session as `general`, and allow the Gate's build and device commands and the workflow's git branch and commit commands
- [temp/.claude/README.md](temp/.claude/README.md): what in `.claude/` loads when: path-scoped rules (`rules/`), hooks (`hooks/`: the implementer's fast gates, the subagent guard, the review gate on main), agents and permissions
- [temp/.claude/agents/](temp/.claude/agents): Dream agent definitions (general, research, implementer, checker, and the read-only reviewers ui-reviewer and security-reviewer)
- [temp/.claude/commands/](temp/.claude/commands): Dream slash-command workflows
  - `feature` — Set up the project on first run (git, Android SDK, scaffold commit), then generate or update a Dream feature
  - `fix` — Fix a bug, crash, visual or layout problem, or make a small change, in any layer
  - `check` — Check a Dream project (Gate, Maestro flows, and review) and repair what fails; `review` or `e2e` for one part only
- [temp/.claude/guidance/](temp/.claude/guidance): the operating guide (agents, flows, rules), the new-feature checklist with the Structure Checks, and the Gradle build reference
- [temp/.claude/guidance/templates/](temp/.claude/guidance/templates): module README and Maestro smoke checklist templates
- [temp/.claude/best-practices/](temp/.claude/best-practices/README.md): architecture rules; the README holds every rule in one line and the file list
- [temp/build-logic/](temp/build-logic): Gradle convention plugins (`dream.kmp.library`, `dream.kmp.android`, `dream.compose`, `dream.feature.impl`, `dream.android.app`)
- [temp/gradle/libs.versions.toml](temp/gradle/libs.versions.toml): version catalog (library, plugin and SDK versions)

## Build system: Gradle + Kotlin Swift export

The starter builds with Gradle (wrapper `./gradlew`, Gradle 9.9.3, Kotlin 2.5.0, AGP 9.5.3). Versions live in `temp/gradle/libs.versions.toml`; shared build settings live in convention plugins under `temp/build-logic`. Modules are included in `temp/settings.gradle.kts` and the Gradle path mirrors the directory (`:shared:core-domain`, `:feature:<name>-data`). `temp/shared/` holds plain Kotlin for every platform (Swift-exported to iOS); `temp/compose/` holds Compose Multiplatform UI, Android target only today and kept free of Android-only APIs so desktop or web can be added later. iOS is native SwiftUI only (`temp/iosApp`). AGP 9.5.3 is newer than the range Kotlin 2.5.0 is tested against (up to 9.4.1); try 9.4.1 first if the Kotlin/AGP integration breaks.

iOS interop uses Kotlin Swift export (Beta), exported from `shared/umbrella-core` as the Swift modules `KotlinModules` and `SharedCoreDomain`. The hand-owned Xcode project `iosApp/iosApp.xcodeproj` (deployment target iOS 18) has an `app` target whose Build Kotlin phase runs `./gradlew :shared:umbrella-core:embedSwiftExportForXcode`, and a hosted `appTests` unit-test target (Swift tests in `iosApp/test`, run with `xcodebuild test`). Full reference: [temp/.claude/guidance/gradle-build.md](temp/.claude/guidance/gradle-build.md).

## Working Rules

- Preserve Dream's architecture rules: thin app shells, centralized navigation, split shared core, and `Presentation -> Domain <- Data`.
- Keep domain logic pure Kotlin and keep product behavior in feature modules, not host app modules.
- Every module (and `iosApp`) has a `README.md` with `## Contents` (what is in it) and `## Uses` (what it depends on); write a feature module's README before its code and keep it in step with every change. Template: temp/.claude/guidance/templates/module-readme-template.md.
- Do not simplify the template by collapsing modules just to make a task faster.
- Treat Android and iOS as generated app product targets.
- Use the `android` CLI for Android. First choice is `android apksim` (DroidSim: runs the APK natively as one process, no emulator, seconds to start; needs `ANDROID_CLI_APKSIM=1`, set in `.claude/settings.json`; Apple Silicon or Linux x86_64): `android apksim -- <apk> --headless --fresh`, then `android apksim -- screenshot|logcat|input|ctl <package> dump-views|quit`. Use an emulator (`android emulator list` / `android emulator start <avd>`, `android run --apks=<apk>`, `android layout`, `android screen capture -o <png>`, `android input tap|text <selector>`, `adb logcat -d`) when the app needs Google Play Services or the camera, or when apksim cannot start it.
- Use `xcodebuild` and `xcrun simctl` for iOS build, simulator install, launch, logs, and crash capture.
- Do not claim success from green commands alone; match the module READMEs, tests, and review expectations in [temp/.claude/guidance/agent-operating-guide.md](temp/.claude/guidance/agent-operating-guide.md).

## Validation

The repository root is not the main build execution surface. For starter validation, run commands from [temp](temp):

```bash
cd temp
./gradlew :archtest:test
./gradlew ktlintCheck detekt
./gradlew assemble
./gradlew testAndroidHostTest koverVerify
./gradlew iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug :androidApp:lintDebug
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO
```

Focused iteration example: `./gradlew :shared:core-domain:testAndroidHostTest`.

Dream's stricter final verification target is documented in [temp/.claude/guidance/agent-operating-guide.md](temp/.claude/guidance/agent-operating-guide.md):

```bash
./gradlew :archtest:test
./gradlew ktlintCheck detekt
./gradlew assemble
./gradlew testAndroidHostTest koverVerify
./gradlew iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug :androidApp:lintDebug
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO
# android apksim run / screenshot / logcat (emulator when apksim cannot)
# xcrun simctl install/launch/log inspection
```

Use the lighter template commands for focused iteration, but do not report final success without the required verification behavior or a documented blocker.

## When Updating Dream

- If you change generation workflow or success criteria, update [temp/.claude/guidance/agent-operating-guide.md](temp/.claude/guidance/agent-operating-guide.md) the agents under [temp/.claude/agents/](temp/.claude/agents/), and the commands under [temp/.claude/commands/](temp/.claude/commands/).
- If you change reusable architecture rules, update the corresponding files in [temp/.claude/best-practices/](temp/.claude/best-practices/README.md) and their lines in its `README.md`.
- If you change starter structure or validation commands, update [temp/AGENTS.md](temp/AGENTS.md).
- The Structure Checks are tests in [temp/archtest](temp/archtest/README.md) (`./gradlew :archtest:test`); the rest of the Gate is agent-run. If you change a check, change its test and its row in [temp/.claude/guidance/new-feature-checklist.md](temp/.claude/guidance/new-feature-checklist.md).

## Existing Agent Layer

Start Claude Code inside [temp](temp) (or a copy made by the initializer) to use the workflow: the repository root has no `.claude/`, so a session started there gets none of the Dream agents, commands, or settings.

Claude Code agents and commands live under [temp/.claude/](temp/.claude/). Work from [temp](temp) or from an initializer-created copy when exercising the packaged workflow.

Skills provide specialized instructions and workflows for specific tasks.
Use the skill tool to load a skill when a task matches its description.

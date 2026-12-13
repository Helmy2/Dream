# Dream Generated Project Instructions

This folder is a self-contained Dream Kotlin Multiplatform starter project. It is meant to be copied by the initializer, renamed for a new app, then opened directly in Claude Code.

## Start Here

When working in this generated project, read in this order:

1. [.claude/guidance/agent-operating-guide.md](.claude/guidance/agent-operating-guide.md)
2. Relevant topic files in [.claude/best-practices/](.claude/best-practices/README.md)

## Packaged Agent Layer

- [CLAUDE.md](CLAUDE.md): loads this file and the operating guide into every session
- [.claude/README.md](.claude/README.md): what in `.claude/` loads when (rules, hooks, agents, permissions)
- [.claude/settings.json](.claude/settings.json): runs the main session as `general` and allows the Gate's build and device commands and the workflow's git branch and commit commands without prompts (after you trust the folder)
- [.claude/agents/](.claude/agents): Dream agent definitions (general, research, implementer, checker, and the read-only reviewers ui-reviewer and security-reviewer)
- [.claude/commands/](.claude/commands): Dream slash-command workflows
- [.claude/guidance/](.claude/guidance): operating guide, checklist, Gradle build reference, and templates
- [.claude/best-practices/](.claude/best-practices/README.md): architecture rules
- [shared/](shared): plain Kotlin modules for every platform (`core-domain`, `umbrella-core`, the Swift export entry point)
- [compose/](compose): Compose Multiplatform UI modules (`core-presentation`, `core-strings`, `designsystem`, `navigation`, `umbrella-ui`); Android target only today
- [maestro/](maestro): Android and iOS smoke-flow scaffolding for generated feature validation
- [.claude/guidance/gradle-build.md](.claude/guidance/gradle-build.md): Gradle commands, project layout, convention plugins, Swift export, and iOS/Android rules
- [build-logic/](build-logic): Gradle convention plugins (`dream.kmp.library`, `dream.kmp.android`, `dream.compose`, `dream.feature.impl`, `dream.android.app`)
- [gradle/libs.versions.toml](gradle/libs.versions.toml): version catalog (library, plugin and SDK versions)
- [.claude/guidance/new-feature-checklist.md](.claude/guidance/new-feature-checklist.md): Structure Checks (tests in `archtest/`, the Gate's first step), README-first feature wiring, verification, and git checklist

## Build system: Gradle + Kotlin Swift export

This project builds with Gradle (wrapper `./gradlew`, Gradle 9.9.3, Kotlin 2.5.0, AGP 9.5.3). Versions live in `gradle/libs.versions.toml`; shared build settings live in convention plugins under `build-logic/`, not in individual modules. Modules are included in `settings.gradle.kts` and the Gradle path mirrors the directory (`:shared:core-domain`, `:feature:<name>-data`); keep leaf directory names unique. AGP 9.5.3 is newer than the range Kotlin 2.5.0 is tested against (up to 9.4.1); try 9.4.1 first if the Kotlin/AGP integration breaks.

iOS interop uses Kotlin Swift export (Beta), exported from `shared/umbrella-core` as the Swift modules `KotlinModules` and `SharedCoreDomain` (no SKIE). The hand-owned Xcode project `iosApp/iosApp.xcodeproj` (deployment target iOS 18; nothing regenerates it) has an `app` target whose Build Kotlin phase runs `./gradlew :shared:umbrella-core:embedSwiftExportForXcode`, and a hosted `appTests` unit-test target (Swift tests in `iosApp/test`, run with `xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO`; the Gradle test tasks run Kotlin tests only). Full reference: [.claude/guidance/gradle-build.md](.claude/guidance/gradle-build.md).

## Working Rules

- Preserve Dream's architecture rules: thin app shells, centralized navigation, split shared core, and `Presentation -> Domain <- Data`.
- Keep domain logic pure Kotlin and keep product behavior in feature modules, not host app modules.
- Every module (and `iosApp`) has a `README.md` with `## Contents` (what is in it) and `## Uses` (what it depends on); write a feature module's README before its code and keep it in step with every change. Template: .claude/guidance/templates/module-readme-template.md.
- Do not simplify the template by collapsing modules just to make a task faster.
- Treat Android and iOS as generated app product targets.
- iOS is native SwiftUI only (`iosApp/`). `shared/` is plain Kotlin for every platform; `compose/` (and feature `-impl`) is Compose Multiplatform UI with only the Android target today, kept free of Android-only APIs in `commonMain` so desktop or web can be added later. There is no Compose iOS variant.
- Layer rules load on their own with the files they cover (`.claude/rules/`); the iOS rule points to best-practice files 26 and 27, and 28, 29, 31 when the task needs them.
- Use the `android` CLI for Android. First choice is `android apksim` (DroidSim: runs the APK natively as one process, no emulator, seconds to start; needs `ANDROID_CLI_APKSIM=1`, set in `.claude/settings.json`; Apple Silicon or Linux x86_64): `android apksim -- <apk> --headless --fresh`, then `android apksim -- screenshot|logcat|input|ctl <package> dump-views|quit`. Use an emulator (`android emulator list` / `android emulator start <avd>`, `android run --apks=<apk>`, `android layout`, `android screen capture -o <png>`, `android input tap|text <selector>`, `adb logcat -d`) when the app needs Google Play Services or the camera, or when apksim cannot start it.
- Use `xcodebuild` and `xcrun simctl` for iOS build, simulator install, launch, logs, and crash capture.
- Do not claim success from green commands alone; match the module READMEs, tests, and review expectations in [.claude/guidance/agent-operating-guide.md](.claude/guidance/agent-operating-guide.md).

## Validation

Run commands from this project root:

```bash
./gradlew :archtest:test
./gradlew ktlintCheck detekt
./gradlew assemble
./gradlew testAndroidHostTest koverVerify
./gradlew iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug :androidApp:lintDebug
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO
```

Focused iteration example: `./gradlew :shared:core-domain:testAndroidHostTest`.

Dream's stricter final verification includes:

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

Use focused commands for iteration, but do not report final success without the required verification behavior or a documented blocker.

## Initializer Boundary

The initializer should only copy this `temp` project, rename it, and perform deterministic identity rewrites. Feature generation, repair, verification, and review belong to the packaged Claude Code workflow.

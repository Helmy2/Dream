# Dream Generated Project Instructions

This folder is a self-contained Dream Kotlin Multiplatform starter project. It is meant to be copied by the initializer, renamed for a new app, then opened directly in OpenCode.

## Start Here

When working in this generated project, read in this order:

1. [.opencode/guidance/opencode-agent-map.md](.opencode/guidance/opencode-agent-map.md)
2. [.opencode/guidance/dream-agent-operating-guide.md](.opencode/guidance/dream-agent-operating-guide.md)
3. [.opencode/knowledge-graph/README.md](.opencode/knowledge-graph/README.md)
4. Relevant topic files in [.opencode/knowledge-graph/best-practices/](.opencode/knowledge-graph/best-practices/README.md)
5. Existing `specs/` metadata when it exists

## Packaged Agent Layer

- [.opencode/opencode.json](.opencode/opencode.json): OpenCode instruction injection configuration
- [.opencode/agents/](.opencode/agents): Dream agent definitions (dream-general, dream-research, dream-designer, dream-implementer, dream-implementer-ui, dream-tester, dream-inspector)
- [.opencode/commands/](.opencode/commands): Dream slash-command workflows
- [.opencode/guidance/](.opencode/guidance): operating guide and prompt scaffolds
- [.opencode/knowledge-graph/](.opencode/knowledge-graph): architecture rules and retrieval sources
- [maestro/](maestro): Android and iOS smoke-flow scaffolding for generated feature validation
- [.opencode/scripts/dream-preflight.sh](.opencode/scripts/dream-preflight.sh): git, Android SDK, and tooling readiness preflight
- [.opencode/guidance/reference/gradle-build.md](.opencode/guidance/reference/gradle-build.md): Gradle commands, project layout, convention plugins, Swift export, and iOS/Android rules
- [build-logic/](build-logic): Gradle convention plugins (`dream.kmp.library`, `dream.kmp.android`, `dream.compose`, `dream.feature.impl`, `dream.android.app`)
- [gradle/libs.versions.toml](gradle/libs.versions.toml): version catalog (library, plugin and SDK versions)
- [.opencode/scripts/verify-feature.sh](.opencode/scripts/verify-feature.sh): final gate for a feature: structure, module README, architecture and wiring checks, then build and tests (`--quick` for structure only); its self-test is [test-verify-feature.sh](.opencode/scripts/test-verify-feature.sh)
- [.opencode/guidance/new-feature-checklist.md](.opencode/guidance/new-feature-checklist.md): README-first feature wiring, verification, and git checklist

## Build system: Gradle + Kotlin Swift export

This project builds with Gradle (wrapper `./gradlew`, Gradle 9.9.3, Kotlin 2.5.0, AGP 9.5.3). Versions live in `gradle/libs.versions.toml`; shared build settings live in convention plugins under `build-logic/`, not in individual modules. Modules are included in `settings.gradle.kts` and the Gradle path mirrors the directory (`:shared:core-domain`, `:feature:<name>-data`); keep leaf directory names unique. AGP 9.5.3 is newer than the range Kotlin 2.5.0 is tested against (up to 9.4.1); try 9.4.1 first if the Kotlin/AGP integration breaks.

iOS interop uses Kotlin Swift export (Beta), exported from `shared/umbrella-core` as the Swift modules `KotlinModules`, `SharedCoreDomain` and `SharedCoreData` (no SKIE). The hand-owned Xcode project `iosApp/iosApp.xcodeproj` (deployment target iOS 18; nothing regenerates it) has an `app` target whose Build Kotlin phase runs `./gradlew :shared:umbrella-core:embedSwiftExportForXcode`, and a hosted `appTests` unit-test target (Swift tests in `iosApp/test`, run with `xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO`; the Gradle test tasks run Kotlin tests only). Full reference: [.opencode/guidance/reference/gradle-build.md](.opencode/guidance/reference/gradle-build.md).

## Working Rules

- Preserve Dream's architecture rules: thin app shells, centralized navigation, split shared core, and `Presentation -> Domain <- Data`.
- Keep domain logic pure Kotlin and keep product behavior in feature modules, not host app modules.
- Every module (and `iosApp`) has a `README.md` with `## Contents` (what is in it) and `## Uses` (what it depends on); write a feature module's README before its code and keep it in step with every change. Template: .opencode/guidance/templates/module-readme-template.md.
- Do not simplify the template by collapsing modules just to make a task faster.
- Treat Android and iOS as generated app product targets.
- iOS is native SwiftUI only (`iosApp/`); Android UI is Jetpack Compose in Android-only modules. There is no Compose iOS variant.
- When working on the iOS app, load the iOS best-practice files covering project structure, KMP bridge rules, Xcode configuration, and Swift unit-test (`appTests`) packaging.
- Use Android CLI for Android device/emulator setup, install, launch, inspection, logs, and repair loops.
- Use `xcodebuild` and `xcrun simctl` for iOS build, simulator install, launch, logs, and crash capture.
- Do not claim success from green commands alone; match the module READMEs, tests, and review expectations in [.opencode/guidance/dream-agent-operating-guide.md](.opencode/guidance/dream-agent-operating-guide.md).

## Validation

Run commands from this project root:

```bash
./.opencode/scripts/dream-preflight.sh
./gradlew assemble
./gradlew testAndroidHostTest
./gradlew iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO
```

Focused iteration example: `./gradlew :shared:core-domain:testAndroidHostTest`.

Dream's stricter final verification includes:

```bash
./gradlew assemble
./gradlew testAndroidHostTest
./gradlew iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO
# Android CLI install/launch/log inspection
# xcrun simctl install/launch/log inspection
```

Use focused commands for iteration, but do not report final success without the required verification behavior or a documented blocker.

## Initializer Boundary

The initializer should only copy this `temp` project, rename it, and perform deterministic identity rewrites. Feature generation, repair, verification, and review belong to the packaged OpenCode workflow.

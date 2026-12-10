# Dream Agent Instructions

Dream is a local-first AI app builder for Kotlin Multiplatform apps. This repository now centers on [temp](temp): the self-contained starter project that the initializer copies and renames.

## Start Here

When working on Dream itself, read in this order:

1. [ONBOARDING.md](ONBOARDING.md)
2. [temp/AGENTS.md](temp/AGENTS.md)
3. [temp/.opencode/guidance/opencode-agent-map.md](temp/.opencode/guidance/opencode-agent-map.md)
4. [temp/.opencode/guidance/dream-agent-operating-guide.md](temp/.opencode/guidance/dream-agent-operating-guide.md)
5. [temp/.opencode/knowledge-graph/README.md](temp/.opencode/knowledge-graph/README.md)
6. Relevant topic files in [temp/.opencode/knowledge-graph/best-practices/](temp/.opencode/knowledge-graph/best-practices/README.md)

Prefer linking to those documents in discussions and change summaries instead of restating them.

## Repository Map

- [temp](temp): canonical starter project copied by the initializer
- [ONBOARDING.md](ONBOARDING.md): human-readable guide to the project architecture, workflow, and validation model
- [temp/specs/](temp/specs): `decisions.yaml`, the app's architecture decisions (Dream writes no plan, spec, or report files)
- [temp/maestro/](temp/maestro): Android and iOS smoke-flow scaffolding
- [temp/.opencode/opencode.json](temp/.opencode/opencode.json): packaged OpenCode instruction injection config
- [temp/.opencode/agents/](temp/.opencode/agents): Dream agent definitions (dream-general, dream-research, dream-implementer, dream-tester, dream-inspector)
- [temp/.opencode/commands/](temp/.opencode/commands): Dream slash-command workflows
  - `dream-init` — Initialize a Dream project (git, Android SDK, tooling check)
  - `dream-create` — Create a Dream MVP project
  - `dream-feature` — Generate or update a Dream feature
  - `dream-fix` — Fix a bug, crash, visual or layout problem, or make a small change, in any layer
  - `dream-e2e` — Run Maestro end-to-end smoke flows for features
  - `dream-verify` — Verify and repair a Dream project
  - `dream-review` — Review a Dream project against Dream rules
  - `dream-info` — Display Dream tool overview, commands, agents, and features
- [temp/.opencode/guidance/](temp/.opencode/guidance): packaged operating guide, agent map, and the new-feature checklist with the Structure Checks
- [temp/.opencode/guidance/reference/](temp/.opencode/guidance/reference): agent constraints, non-negotiable rules, verification commands/patterns, skip conditions, and the Gradle build reference
- [temp/.opencode/guidance/templates/](temp/.opencode/guidance/templates): module README and Maestro smoke checklist templates
- [temp/.opencode/knowledge-graph/README.md](temp/.opencode/knowledge-graph/README.md): packaged reusable architecture rules and source graph
- [temp/build-logic/](temp/build-logic): Gradle convention plugins (`dream.kmp.library`, `dream.kmp.android`, `dream.compose`, `dream.feature.impl`, `dream.android.app`)
- [temp/gradle/libs.versions.toml](temp/gradle/libs.versions.toml): version catalog (library, plugin and SDK versions)

## Build system: Gradle + Kotlin Swift export

The starter builds with Gradle (wrapper `./gradlew`, Gradle 9.9.3, Kotlin 2.5.0, AGP 9.5.3). Versions live in `temp/gradle/libs.versions.toml`; shared build settings live in convention plugins under `temp/build-logic`. Modules are included in `temp/settings.gradle.kts` and the Gradle path mirrors the directory (`:shared:core-domain`, `:feature:<name>-data`). iOS is native SwiftUI only (`temp/iosApp`); Android UI is Jetpack Compose in Android-only modules. AGP 9.5.3 is newer than the range Kotlin 2.5.0 is tested against (up to 9.4.1); try 9.4.1 first if the Kotlin/AGP integration breaks.

iOS interop uses Kotlin Swift export (Beta), exported from `shared/umbrella-core` as the Swift modules `KotlinModules`, `SharedCoreDomain` and `SharedCoreData`. The hand-owned Xcode project `iosApp/iosApp.xcodeproj` (deployment target iOS 18) has an `app` target whose Build Kotlin phase runs `./gradlew :shared:umbrella-core:embedSwiftExportForXcode`, and a hosted `appTests` unit-test target (Swift tests in `iosApp/test`, run with `xcodebuild test`). Full reference: [temp/.opencode/guidance/reference/gradle-build.md](temp/.opencode/guidance/reference/gradle-build.md).

## Working Rules

- Preserve Dream's architecture rules: thin app shells, centralized navigation, split shared core, and `Presentation -> Domain <- Data`.
- Keep domain logic pure Kotlin and keep product behavior in feature modules, not host app modules.
- Every module (and `iosApp`) has a `README.md` with `## Contents` (what is in it) and `## Uses` (what it depends on); write a feature module's README before its code and keep it in step with every change. Template: temp/.opencode/guidance/templates/module-readme-template.md.
- Do not simplify the template by collapsing modules just to make a task faster.
- Treat Android and iOS as generated app product targets.
- Use Android CLI for Android device/emulator setup, install, launch, inspection, logs, and repair loops.
- Use `xcodebuild` and `xcrun simctl` for iOS build, simulator install, launch, logs, and crash capture.
- Do not claim success from green commands alone; match the module READMEs, tests, and review expectations in [temp/.opencode/guidance/dream-agent-operating-guide.md](temp/.opencode/guidance/dream-agent-operating-guide.md).

## Validation

The repository root is not the main build execution surface. For starter validation, run commands from [temp](temp):

```bash
cd temp
./gradlew assemble
./gradlew testAndroidHostTest
./gradlew iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO
```

Focused iteration example: `./gradlew :shared:core-domain:testAndroidHostTest`.

Dream's stricter final verification target is documented in [temp/.opencode/guidance/dream-agent-operating-guide.md](temp/.opencode/guidance/dream-agent-operating-guide.md):

```bash
./gradlew assemble
./gradlew testAndroidHostTest
./gradlew iosSimulatorArm64Test
./gradlew :androidApp:assembleDebug
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO
# Android CLI install/launch/log inspection
# xcrun simctl install/launch/log inspection
```

Use the lighter template commands for focused iteration, but do not report final success without the required verification behavior or a documented blocker.

## When Updating Dream

- If you change generation workflow or success criteria, update [temp/.opencode/guidance/dream-agent-operating-guide.md](temp/.opencode/guidance/dream-agent-operating-guide.md) the agents under [temp/.opencode/agents/](temp/.opencode/agents/), and the commands under [temp/.opencode/commands/](temp/.opencode/commands/).
- If you change reusable architecture rules, update the corresponding files in [temp/.opencode/knowledge-graph/best-practices/](temp/.opencode/knowledge-graph/best-practices/README.md), keep `graph.json` and `source-chunks.json` in step, and run `python3 temp/.opencode/knowledge-graph/test/test_graph.py`.
- If you change starter structure or validation commands, update [temp/AGENTS.md](temp/AGENTS.md).
- Dream ships no check scripts: verification is the agent-run Gate. If you change a check, update the Structure Checks in [temp/.opencode/guidance/new-feature-checklist.md](temp/.opencode/guidance/new-feature-checklist.md).

## Existing Agent Layer

OpenCode-specific agents and commands live under [temp/.opencode/](temp/.opencode/). Work from [temp](temp) or from an initializer-created copy when exercising the packaged workflow.

Skills provide specialized instructions and workflows for specific tasks.
Use the skill tool to load a skill when a task matches its description.

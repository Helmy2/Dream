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
- [temp/specs/](temp/specs): generated app contracts, feature specs, decisions, reports, and retrospectives
- [temp/maestro/](temp/maestro): Android and iOS smoke-flow scaffolding
- [temp/.opencode/opencode.json](temp/.opencode/opencode.json): packaged OpenCode instruction injection and MCP config
- [temp/.opencode/agents/](temp/.opencode/agents): Dream agent definitions (dream-general, dream-research, dream-designer, dream-implementer, dream-implementer-ui, dream-tester, dream-inspector)
- [temp/.opencode/commands/](temp/.opencode/commands): Dream slash-command workflows
- [temp/.cbmignore](temp/.cbmignore): excludes files from codebase-memory-mcp indexing (build artifacts, generated files, Dream metadata)
  - `dream-init` — Initialize a Dream project (git, Android SDK, tooling check)
  - `dream-create` — Create a Dream MVP project
  - `dream-feature` — Generate or update a Dream feature
  - `dream-bug-fix` — Fix logic, crash, runtime, data, and state bugs in any layer
  - `dream-ui-fix` — Fix visual, layout, and rendering issues in Compose and SwiftUI screens
  - `dream-quick-fix` — Quick fix for trivial changes (1-3 files, <50 lines, no new modules)
  - `dream-e2e` — Run Maestro end-to-end smoke flows for features
  - `dream-verify` — Verify and repair a Dream project
  - `dream-review` — Review a Dream project against Dream rules
  - `dream-resume` — Resume a Dream session from saved state
  - `dream-improve` — Apply unapplied feature retrospectives and token optimization
  - `dream-info` — Display Dream tool overview, commands, agents, and features
- [temp/.opencode/guidance/](temp/.opencode/guidance): packaged operating guidance and prompt scaffolds
- [temp/.opencode/archetypes/](temp/.opencode/archetypes/README.md): working reference features (`local-crud`) that agents read and adapt when building a similar feature
- [plans/](plans): Dream's own change plans and baselines (not part of the starter)
- [temp/.opencode/guidance/reference/](temp/.opencode/guidance/reference): agent constraints, non-negotiable rules, verification commands/patterns, skip conditions, and token optimization guidelines
- [temp/.opencode/guidance/templates/](temp/.opencode/guidance/templates): feature contract, feature report, feature spec, plan, maestro smoke checklist, retrospective, and verification report templates
- [temp/.opencode/knowledge-graph/README.md](temp/.opencode/knowledge-graph/README.md): packaged reusable architecture rules and source graph
- [temp/.opencode/scripts/dream-preflight.sh](temp/.opencode/scripts/dream-preflight.sh): local readiness check for git, Android SDK, and tooling
- [temp/build-logic/](temp/build-logic): Gradle convention plugins (`dream.kmp.library`, `dream.kmp.android`, `dream.compose`, `dream.feature.impl`, `dream.android.app`)
- [temp/gradle/libs.versions.toml](temp/gradle/libs.versions.toml): version catalog (library, plugin and SDK versions)
- [temp/.opencode/scripts/verify-feature.sh](temp/.opencode/scripts/verify-feature.sh): final gate for a feature (structure, architecture, wiring, then build and tests; `--quick` for structure only), with a self-test in `test-verify-feature.sh`
- [temp/.opencode/scripts/start-codebase-memory-mcp.sh](temp/.opencode/scripts/start-codebase-memory-mcp.sh): launches codebase-memory-mcp binary for code intelligence via persistent knowledge graph

## Build system: Gradle + Kotlin Swift export

The starter builds with Gradle (wrapper `./gradlew`, Gradle 9.9.3, Kotlin 2.5.0, AGP 9.5.3). Versions live in `temp/gradle/libs.versions.toml`; shared build settings live in convention plugins under `temp/build-logic`. Modules are included in `temp/settings.gradle.kts` and the Gradle path mirrors the directory (`:shared:core-domain`, `:feature:<name>-data`). iOS is native SwiftUI only (`temp/iosApp`); Android UI is Jetpack Compose in Android-only modules. AGP 9.5.3 is newer than the range Kotlin 2.5.0 is tested against (up to 9.4.1); try 9.4.1 first if the Kotlin/AGP integration breaks.

iOS interop uses Kotlin Swift export (Beta), exported from `shared/umbrella-core` as the Swift modules `KotlinModules`, `SharedCoreDomain` and `SharedCoreData`. The hand-owned Xcode project `iosApp/iosApp.xcodeproj` (deployment target iOS 18) has an `app` target whose Build Kotlin phase runs `./gradlew :shared:umbrella-core:embedSwiftExportForXcode`, and a hosted `appTests` unit-test target (Swift tests in `iosApp/test`, run with `xcodebuild test`). Full reference: [temp/.opencode/guidance/reference/gradle-build.md](temp/.opencode/guidance/reference/gradle-build.md).

## MCP Servers

Two MCP servers are configured in `opencode.json`:

### mobile-mcp

Device interaction for verification and UI inspection.

- **Used by**: `dream-tester`, `dream-inspector`
- **Key tools**: `mobile_take_screenshot`, `mobile_list_elements_on_screen`, `mobile_list_crashes`, `mobile_get_crash`
- **Launcher**: `.opencode/scripts/start-mobile-mcp.sh`

### codebase-memory-mcp

Code intelligence via persistent knowledge graph. Complements the prescriptive knowledge graph (rules/constraints) with descriptive code intelligence (what code actually does).

- **Used by**: `dream-discovery`, `dream-research`, `dream-implementer`, `dream-implementer-ui`, `dream-inspector`, `dream-tester`
- **Key tools**: `search_graph`, `trace_path`, `get_code_snippet`, `detect_changes`, `get_architecture`, `query_graph`
- **Launcher**: `.opencode/scripts/start-codebase-memory-mcp.sh`
- **Reference**: `.opencode/guidance/reference/codebase-memory-mcp-tools.md`

**Rule**: Agents should prefer MCP queries over grep/read for codebase exploration. Fall back to grep/glob only for string literals, non-code files, or when MCP returns insufficient results.

## Working Rules

- Preserve Dream's architecture rules: thin app shells, centralized navigation, split shared core, and `Presentation -> Domain <- Data`.
- Keep domain logic pure Kotlin and keep product behavior in feature modules, not host app modules.
- Do not simplify the template by collapsing modules just to make a task faster.
- Treat Android and iOS as generated app product targets.
- Use Android CLI for Android device/emulator setup, install, launch, inspection, logs, and repair loops.
- Use `xcodebuild` and `xcrun simctl` for iOS build, simulator install, launch, logs, and crash capture.
- Do not claim success from green commands alone; match the contract, tests, and review expectations in [temp/.opencode/guidance/dream-agent-operating-guide.md](temp/.opencode/guidance/dream-agent-operating-guide.md).

## Validation

The repository root is not the main build execution surface. For starter validation, run commands from [temp](temp):

```bash
cd temp
./.opencode/scripts/dream-preflight.sh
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

- If you change generation workflow or success criteria, update [temp/.opencode/guidance/dream-agent-operating-guide.md](temp/.opencode/guidance/dream-agent-operating-guide.md) and the relevant files under [temp/.opencode/guidance/prompts/](temp/.opencode/guidance/prompts/).
- If you change reusable architecture rules, update the corresponding files in [temp/.opencode/knowledge-graph/best-practices/](temp/.opencode/knowledge-graph/best-practices/README.md), keep `graph.json` and `source-chunks.json` in step, and run `python3 temp/.opencode/knowledge-graph/test/test_graph.py`.
- If you add or change an archetype, update its `archetype.yaml` and `wiring.md`, then run the archetype check described in [temp/.opencode/archetypes/README.md](temp/.opencode/archetypes/README.md).
- If you change starter structure or validation commands, update [temp/AGENTS.md](temp/AGENTS.md).
- If you add or change scripts, update the relevant files under [temp/.opencode/scripts/](temp/.opencode/scripts/) and document them in root [ONBOARDING.md](ONBOARDING.md) and [AGENTS.md](AGENTS.md).

## Existing Agent Layer

OpenCode-specific agents and commands live under [temp/.opencode/](temp/.opencode/). Work from [temp](temp) or from an initializer-created copy when exercising the packaged workflow.

Skills provide specialized instructions and workflows for specific tasks.
Use the skill tool to load a skill when a task matches its description.

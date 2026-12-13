# Gradle Build Reference

Dream builds with **Gradle** (Kotlin DSL, wrapper `./gradlew`, Gradle 9.9.3), Kotlin 2.5.0, AGP 9.5.3 and Kotlin **Swift export** for iOS interop. Run every command from the project root.

## Commands

| Task | Command |
|------|---------|
| Build all modules (no tests) | `./gradlew assemble` |
| Android/JVM unit tests, all modules | `./gradlew testAndroidHostTest` |
| iOS simulator unit tests, all KMP modules | `./gradlew iosSimulatorArm64Test` |
| Test one module | `./gradlew :feature:<name>-impl:testAndroidHostTest` (or `:shared:core-domain:allTests` for every platform) |
| Android debug APK | `./gradlew :androidApp:assembleDebug` |
| Structure Checks (all / mid-feature subset) | `./gradlew :archtest:test` / `./gradlew :archtest:fastArchTest` |
| Format check / auto-format | `./gradlew ktlintCheck` / `./gradlew ktlintFormat` |
| Static analysis (Kotlin + Compose rules) | `./gradlew detekt` (config: `config/detekt.yml`) |
| Coverage floor (70% lines in feature domain and data) | `./gradlew koverVerify` (report: `./gradlew :<module>:koverHtmlReport`) |
| Android Lint | `./gradlew :androidApp:lintDebug` (report: `androidApp/build/reports/lint-results-debug.html`) |
| iOS app build | `xcodebuild build -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' -derivedDataPath build/xcode CODE_SIGNING_ALLOWED=NO` |
| Swift tests (also builds the app) | `xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO` |
| List a module's tasks | `./gradlew :shared:core-domain:tasks --all` |
| Clean | `./gradlew clean` |

Redirect long build/test output to a log file and grep it (`> build/x.log 2>&1`). `-q` hides task noise; `--console=plain` keeps logs readable.

## Project layout

```
settings.gradle.kts               # one include(":dir:module") per module; typesafe project accessors on
build.gradle.kts                  # root: loads the convention plugins once (apply false)
gradle.properties                 # JVM args, configuration cache, build cache
gradle/libs.versions.toml         # version catalog: [versions], [libraries], [plugins]
gradle/wrapper/, gradlew          # wrapper (commit these)
build-logic/                      # convention plugins (replace per-module boilerplate)
archtest/                         # the Structure Checks as tests (reads files, depends on no module)
config/detekt.yml                 # detekt rules on top of the defaults; .editorconfig holds the ktlint style
androidApp/                       # Android host app (com.android.application)
iosApp/                           # native SwiftUI app + iosApp.xcodeproj
shared/core-domain
shared/umbrella-core
compose/core-presentation|core-strings|designsystem|navigation|umbrella-ui
feature/<name>-domain|-data|-api|-impl
```

- Gradle path mirrors the directory: `feature/expense-data` is `:feature:expense-data`, referenced as `projects.feature.expenseData`. Keep leaf directory names unique (`expense-data`, never a second `data`): Gradle names a project after its directory, and duplicates collide.
- New module: create the directory with a `build.gradle.kts`, add `include(":feature:<name>-<layer>")` to `settings.gradle.kts`.

## Source layout

| Source set | Directory |
|------------|-----------|
| Common code | `src/commonMain/kotlin` |
| Android-only code | `src/androidMain/kotlin` |
| iOS-only code | `src/iosMain/kotlin` |
| Common tests | `src/commonTest/kotlin` |
| Android host tests | `src/androidHostTest/kotlin` |
| Compose resources | `src/commonMain/composeResources` |
| Android resources | `src/androidMain/res` |
| App manifest / code / res | `androidApp/src/main/{AndroidManifest.xml,kotlin,res}` |

## Convention plugins (`build-logic/src/main/kotlin`)

| Plugin | Use for | What it sets |
|--------|---------|--------------|
| `dream.kmp.library` | Shared logic on Android **and** iOS: `core-*`, `umbrella-core`, `<feature>-domain/-data/-api` | `dream.kmp.android` + `iosArm64()`, `iosSimulatorArm64()`, Kover (70% line floor for `<feature>-domain` and `-data`) |
| `dream.kmp.android` | Base; apply directly only for Android-only non-Compose KMP modules | KMP + `com.android.kotlin.multiplatform.library` (SDK 37/28 from the catalog, JVM 17, host tests), serialization, `-Xexpect-actual-classes`, coroutines-android, Mokkery (tests only), kotlin-test + coroutines-test, `dream.quality` |
| `dream.compose` | Compose UI modules in `compose/` (`core-strings`, `designsystem`, `navigation`, `umbrella-ui`); Android target only today | `dream.kmp.android` + Compose compiler + Compose Multiplatform plugin, icons, tooling |
| `dream.feature.impl` | `<feature>-impl` | `dream.compose` + Koin Compose ViewModel and Navigation 3, Turbine for tests |
| `dream.android.app` | `androidApp` only | `com.android.application`, Compose, SDK levels, JVM 17, `dream.quality` |
| `dream.quality` | applied by `dream.kmp.android` and `dream.android.app` (and `archtest`) | ktlint (`android_studio` style from `.editorconfig`) and detekt with the Compose rules (`config/detekt.yml`); every source set under `src/` |

Change shared build settings in `build-logic`, not in individual modules. A lint finding is fixed in the code; a rule that does not fit Dream is changed in `config/detekt.yml` or `.editorconfig` with the reason beside it, never with a `@Suppress` at the call site.

## Module build file essentials

```kotlin
plugins {
    id("dream.kmp.library")                 // or dream.compose / dream.feature.impl
    alias(libs.plugins.koin.compiler)       // modules that use the Koin compiler-plugin DSL (-data, -impl, navigation, umbrella-core)
}

kotlin {
    android { namespace = "com.dream.template.feature.expense.data" }

    sourceSets {
        commonMain.dependencies {
            api(projects.feature.expenseDomain)      // api = exposed to consumers (and to Swift export)
            implementation(libs.koin.core)
        }
        iosMain.dependencies { implementation(libs.ktor.client.darwin) }
    }
}
```

- Room (only in `-data` modules that persist): add `alias(libs.plugins.ksp)` and `alias(libs.plugins.room)`, then
  `dependencies { listOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64").forEach { add(it, libs.androidx.room.compiler) } }` and `room { schemaDirectory("$projectDir/schemas") }`. Commit `schemas/`.
- Compose resources (`core-strings`): `compose.resources { packageOfResClass = "com.dream.template.compose.core.strings"; publicResClass = true }` and `androidResources { enable = true }` in the `android {}` block.

## Platform scope rules

- **Compose UI lives in `compose/` and feature `-impl`.** It is Compose Multiplatform code that declares only the Android target today; keep it in `commonMain` without Android-only APIs (archtest P1) so desktop or web can be added with `jvm()` / `wasmJs()` in `dream.compose`. Android-only code goes in `androidMain` or `androidApp`. There is no Compose for iOS.
- **iOS UI is native SwiftUI only** (`iosApp/src`). Shared code iOS needs lives in `dream.kmp.library` modules.
- Domain stays pure Kotlin. Dependency direction stays `Presentation -> Domain <- Data`. Do not collapse modules.
- Mokkery is test-only (the plugin only instruments test compilations). Never use it in main code.

## Swift interop: Kotlin Swift export (Beta)

`shared/umbrella-core/build.gradle.kts` is the single export point:

```kotlin
export {
    @OptIn(ExperimentalSwiftExportDsl::class)
    swift {
        moduleName = "KotlinModules"
        rootPackage = "com.dream.template.shared.di"
        xcodeIntegration {                        // required: registers embedSwiftExportForXcode
            configure(projects.shared.coreDomain) { rootPackage = "com.dream.template.shared.core.domain" }
            // configure(projects.feature.expenseData) { rootPackage = "com.dream.template.feature.expense.data" }
        }
    }
}
```

- Every `api(...)` project dependency of `umbrella-core` becomes its own Swift module, named after its Gradle path: `:shared:core-domain` → `SharedCoreDomain`, `:feature:expense-data` → `FeatureExpenseData`. To expose a feature to iOS, add `api(projects.feature.<name>Data)` (and `-domain`) to `umbrella-core`, plus a `configure(...) { rootPackage = ... }` line so Swift writes `FeatureExpenseData.ExpenseItem` instead of `ExportedKotlinPackages.com...ExpenseItem`.
- Swift imports the module it needs: `import SharedCoreDomain`, `import FeatureExpenseData`.
- Mappings:
  - `suspend fun` → `async throws`. Cancelling the Swift `Task` cancels the coroutine (`CancellationError`). Calls run on `Dispatchers.Default` unless Kotlin switches context.
  - `Flow<T>` → `AsyncSequence`: `for try await x in flow.asAsyncSequence() { ... }`. `StateFlow<T>` → `KotlinTypedStateFlow<T>` with a typed `.value`. Swift cannot create Kotlin flows.
  - Kotlin `enum class` → native Swift enum (exhaustive `switch`, `CaseIterable`).
  - `sealed` hierarchies → call `.sealedType()` and `switch` exhaustively: `switch error.sealedType() { case .message(let m): ... case .unknown: ... }`.
  - `object` → `.shared`; top-level functions → functions in the module's (lifted) package namespace, no `<File>Kt` class.
  - Data classes: properties, `description`, `==`, `hash`; `copy` needs every argument.
- Limits: **no default arguments** (add Kotlin overloads for Swift-facing API), generics are erased (results need `as!` casts, so keep Swift-facing API non-generic: prefer `suspend fun loadItemsOrThrow(): List<Item>` over `Result<List<Item>>`), `Int` maps to `Int32`, Kotlin properties named `description` or `hash` lose their Swift getter (the constructor still takes them; rename them in Swift-facing types, for example `details`), and mutable collections are not exported. Exceptions: a `suspend` function's exception arrives in Swift as a catchable error; a **non-suspend** function crashes the app on an uncaught exception unless it declares `@Throws(Exception::class)` (then it is Swift `throws`).
- No SKIE and no KMP-NativeCoroutines: Swift export covers async, flows, enums and sealed types natively.

## iOS app and Xcode project

- `iosApp/iosApp.xcodeproj` (classic `project.pbxproj`), hand-owned and checked in: nothing regenerates it. Targets `app` (product `iosApp.app`) and hosted unit-test target `appTests`; shared scheme `iosApp`.
- The `app` target's first build phase, **Build Kotlin**, runs `cd "$SRCROOT/.." && ./gradlew :shared:umbrella-core:embedSwiftExportForXcode`. It compiles the Kotlin code, generates the Swift modules and a static `libKotlinModules.a`, and copies them into Xcode's build products. Linking is automatic; do not add `-framework` flags or framework search paths.
- Required build settings (both configurations): `IPHONEOS_DEPLOYMENT_TARGET = 18.0` (Swift export minimum), `ENABLE_USER_SCRIPT_SANDBOXING = NO`, `EXCLUDED_ARCHS[sdk=iphonesimulator*] = x86_64` (Gradle builds `iosSimulatorArm64` only). Do not set `SWIFT_DEFAULT_ACTOR_ISOLATION = MainActor`: Swift overrides of Kotlin members then fail to compile.
- `iosApp/src` and `iosApp/test` are file-system-synchronized folders: new Swift files are picked up automatically, no project edits.
- Swift tests live in `iosApp/test/*.swift`, use `@testable import app`, and run with `xcodebuild test -scheme iosApp`. `KotlinInteropTests.swift` guards the Swift export path itself.
- App bundle after `xcodebuild ... -derivedDataPath build/xcode`: `build/xcode/Build/Products/Debug-iphonesimulator/iosApp.app`. Install/launch: `xcrun simctl install <udid> <app>` then `xcrun simctl launch <udid> com.dream.template.ios`.
- Harmless noise: `warning: could not open .../libKotlinModules.a(...)` from dsymutil on debug builds.

## Android app

- `androidApp/build.gradle.kts` (`dream.android.app`), `src/main/AndroidManifest.xml`, `src/main/kotlin/com/dream/template/android/MainActivity.kt`, `src/main/res/`. Namespace `com.dream.template.android`; `applicationId` in `defaultConfig`.
- APK: `androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Install/launch: `adb install -r <apk>` then `adb shell monkey -p <applicationId> -c android.intent.category.LAUNCHER 1` (`applicationId` can differ from the namespace).

## Versions and known caveats

- Versions live in `gradle/libs.versions.toml`; SDK levels and the JVM target too (`android-compileSdk`, `android-minSdk`, `android-targetSdk`, `jvmTarget`).
- AGP 9.5.3 is newer than the AGP range Kotlin 2.5.0 is tested against (up to 9.4.1). If an Android build breaks in the Kotlin/AGP integration, try AGP 9.4.1 before anything else.
- Swift export is Beta and its DSL is opt-in (`ExperimentalSwiftExportDsl`).
- The Koin compiler plugin 1.2.4 warns that Kotlin 2.5.0 is newer than its last verified version and uses its 2.4.20 adapter; builds and tests pass. Upgrade the plugin when a release verifies Kotlin 2.5.

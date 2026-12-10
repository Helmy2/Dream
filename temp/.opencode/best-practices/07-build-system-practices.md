# 7. Build System Practices

This approach uses Gradle (Kotlin DSL, wrapper `./gradlew`, Gradle 9.9.3) with Kotlin 2.5.0, AGP 9.5.3 and Kotlin Swift export for iOS. `settings.gradle.kts` lists the modules, each module has a `build.gradle.kts`, and shared setup lives in convention plugins under `build-logic/`. Full reference: `.opencode/guidance/gradle-build.md`.

Key practice:

- centralize plugin and toolchain setup in convention plugins
- keep feature dependencies explicit inside each module's `build.gradle.kts`

### 7.1 Convention plugins hold shared setup

Shared setup lives in `build-logic/src/main/kotlin/*.gradle.kts` and is applied with `plugins { id("...") }`.

- `dream.kmp.android`: KMP + Android library target, SDK levels and JVM target from the catalog, `-Xexpect-actual-classes`, serialization, coroutines-android, Mokkery for tests only
- `dream.kmp.library`: `dream.kmp.android` plus `iosArm64()` and `iosSimulatorArm64()` (shared logic on both platforms)
- `dream.compose`: `dream.kmp.android` plus Compose, icons, ui-tooling (Android-only UI modules)
- `dream.feature.impl`: `dream.compose` plus Koin Compose ViewModel and Navigation 3, Turbine for tests
- `dream.android.app`: the `androidApp` host only

Best practice to copy:

- convention plugins should configure build behavior, not hide all dependencies
- each `build.gradle.kts` should still declare its real dependencies clearly
- keep convention plugins narrow; do not build one giant plugin that hides the whole build
- change shared build settings in `build-logic`, not in individual modules

This makes module contracts readable during code review.

### 7.2 Module and settings files

`settings.gradle.kts` is the list of modules. A new module needs a directory, a `build.gradle.kts`, and an `include(":feature:<name>-<layer>")` line in `settings.gradle.kts`.

```kotlin
plugins {
    id("dream.kmp.library")                 // or dream.compose / dream.feature.impl
    alias(libs.plugins.koin.compiler)       // only modules that declare Koin modules
}

kotlin {
    android { namespace = "com.dream.template.<path>" }

    sourceSets {
        commonMain.dependencies {               // also androidMain, iosMain, commonTest
            api(projects.shared.coreDomain)     // api = exposed to consumers (and to Swift export)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
```

Why it is good:

- module references use typesafe project accessors (`projects.shared.coreDomain`), mirroring the directory path
- `api` makes transitive visibility explicit; `implementation` is the default choice
- `./gradlew :<path>:dependencies` and `./gradlew :<path>:tasks --all` show the resolved configuration

### 7.3 Unique module names

The Gradle path mirrors the directory (`feature/expense-data` is `:feature:expense-data`), and Gradle names a project after its leaf directory, so leaf names must be unique across the project. Leaf directories are therefore `core-domain`, `core-data`, `expense-data`, `expense-impl`, and so on; never two directories both called `domain`. Kotlin package names are unaffected by the directory names.

### 7.4 Version catalog

`gradle/libs.versions.toml` contains `[versions]`, `[libraries]` and `[plugins]`, plus SDK levels and the JVM target. Modules reference entries as `libs.<name>` and plugins as `alias(libs.plugins.<name>)`.

### 7.5 Source layout

| Purpose | Directory |
|---------|-----------|
| common main sources | `src/commonMain/kotlin` |
| Android-only sources | `src/androidMain/kotlin` |
| iOS-only sources | `src/iosMain/kotlin` |
| common tests | `src/commonTest/kotlin` |
| Android host tests | `src/androidHostTest/kotlin` |
| Compose resources | `src/commonMain/composeResources` |
| Android resources | `src/androidMain/res` |
| Android app manifest | `androidApp/src/main/AndroidManifest.xml` |

### 7.6 Compiler plugins, Koin, Room, and Mokkery

- compiler plugins are applied per module in `plugins {}` through catalog aliases
- the Koin compiler plugin is `alias(libs.plugins.koin.compiler)`; it needs no per-module id under Gradle
- Room (persisting `-data` modules only): `alias(libs.plugins.ksp)` and `alias(libs.plugins.room)`, the Room compiler added to `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`, and `room { schemaDirectory("$projectDir/schemas") }`; commit `schemas/`
- Mokkery is test-only: the plugin in `dream.kmp.android` instruments only test compilations; never use it in main code

### 7.7 Module build files should stay small

Good example from this project:

- each `build.gradle.kts` mostly declares the convention plugin, any extra plugin aliases, namespace, and direct dependencies

That keeps module intent obvious.

### 7.8 Commands

- build: `./gradlew assemble`; Android APK `./gradlew :androidApp:assembleDebug`
- test: `./gradlew testAndroidHostTest`, then `./gradlew iosSimulatorArm64Test`; one module with `./gradlew :feature:<name>-impl:testAndroidHostTest`
- iOS app: `xcodebuild build|test -project iosApp/iosApp.xcodeproj -scheme iosApp ...` (`xcodebuild test` also builds the app)
- inspect: `./gradlew :<path>:tasks --all`, `./gradlew :<path>:dependencies`
- clean: `./gradlew clean`

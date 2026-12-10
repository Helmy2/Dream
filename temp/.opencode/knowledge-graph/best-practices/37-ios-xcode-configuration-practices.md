# 37. iOS Xcode Configuration Practices

The packaged iOS host should work cleanly with Xcode while remaining deterministic for generated projects.

### 37.1 Let Gradle build the Kotlin side from Xcode

The Xcode project is `iosApp/iosApp.xcodeproj` (targets `app` and `appTests`; shared scheme `iosApp`), hand-owned and checked into git: nothing regenerates it, so edits to the project and scheme stick. The `app` target's first build phase, **Build Kotlin**, runs `cd "$SRCROOT/.." && ./gradlew :shared:umbrella-core:embedSwiftExportForXcode`, which compiles the Kotlin code, generates the Swift modules and a static `libKotlinModules.a`, and copies them into Xcode's build products.

Best practice:

- keep exactly one Gradle phase (Build Kotlin on `app`); `appTests` has no Kotlin phase
- linking is automatic; do not add `-framework` flags or framework search paths
- the Swift export configuration lives in `shared/umbrella-core/build.gradle.kts`, not in the Xcode project

### 37.2 Required build settings

Best practice:

- set `IPHONEOS_DEPLOYMENT_TARGET = 18.0` in both configurations (Swift export minimum)
- set `ENABLE_USER_SCRIPT_SANDBOXING = NO` so the Build Kotlin phase can run Gradle
- set `EXCLUDED_ARCHS[sdk=iphonesimulator*] = x86_64`; Gradle builds `iosSimulatorArm64` only
- do not set `SWIFT_DEFAULT_ACTOR_ISOLATION = MainActor`: Swift overrides of Kotlin members then fail to compile
- verify the resolved settings when simulator or device builds behave differently

### 37.3 Keep product identity in the project and Info.plist

Best practice:

- set the bundle id through `PRODUCT_BUNDLE_IDENTIFIER` (template value `com.dream.template.ios`) in `project.pbxproj`
- keep `CFBundleDisplayName` in `iosApp/src/Info.plist`
- there is no `Configuration/Config.xcconfig`; let project instantiation rewrite the bundle id and display name
- keep visible app identity and bundle identity easy to audit during template reuse

### 37.4 Sources are file-system-synchronized

Best practice:

- Swift sources, `Assets.xcassets`, `Localizable.xcstrings`, and `Info.plist` live in `iosApp/src`; Swift tests live in `iosApp/test`
- both are file-system-synchronized folders, so new Swift files are picked up automatically and no pbxproj edit is needed

### 37.5 Prefer shared schemes and keep project.pbxproj

Best practice:

- keep the shared `iosApp` scheme (with its `appTests` test action) in the committed project; do not depend on user-specific `xcuserdata`
- keep the classic `project.pbxproj` format

### 37.6 Keep the Build Kotlin phase pointed at Swift export

The project has two targets: `app` (carries the `Build Kotlin` script phase) and `appTests` (hosted unit-test target, no Kotlin phase).

Best practice:

- keep the phase script as `cd "$SRCROOT/.."` followed by `./gradlew :shared:umbrella-core:embedSwiftExportForXcode`
- keep the phase first in the `app` target so the Swift modules exist before Swift compilation
- harmless noise: `warning: could not open .../libKotlinModules.a(...)` from dsymutil on debug builds

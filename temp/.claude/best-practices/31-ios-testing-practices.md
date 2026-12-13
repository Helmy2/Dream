# 31. iOS Testing Practices

Native iOS hosts should keep a copyable test pattern so generated projects can extend it.

### 31.1 Swift unit tests run in a hosted `appTests` target

`iosApp/iosApp.xcodeproj` has two targets: `app` (application, carries the `Build Kotlin` script phase) and `appTests` (bundle.unit-test, hosted by `app`, bundle id `com.dream.template.ios.tests`). The shared `iosApp` scheme has a TestAction including `appTests`.

Best practice:

- put Swift tests in `iosApp/test/*.swift`; that folder belongs to the `appTests` target. `KotlinInteropTests.swift` guards the Swift export path itself (sealed `.sealedType()` switch, `object.shared`; add a native-enum case once core-domain exports an enum); keep it
- use `@testable import app` (the app's Swift module name is `app`, not `iosApp`), plus `import SharedCoreDomain` or a feature module when the test touches Kotlin types
- run with `xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<iPhone>' CODE_SIGNING_ALLOWED=NO` (pick `<iPhone>` from `xcrun simctl list devices available`, or `-destination "id=<simulator-udid>"`); this also builds the app and runs the Build Kotlin phase, so no separate Gradle step is needed
- `./gradlew iosSimulatorArm64Test` runs only Kotlin tests, never Swift tests; cover shared logic there
- do not add a second target carrying the Build Kotlin phase

### 31.2 Test native ViewModels through the bridge protocol

Best practice:

- mock the native bridge protocol instead of mocking Kotlin types directly
- test state transitions such as loading, content, error, editing, and save completion in native ViewModel tests
- inject time closures or simple native collaborators when timestamp assertions are part of the host logic

### 31.3 Keep SwiftUI host tests focused on native orchestration

Best practice:

- test bridge wiring, state transitions, and native formatting behavior in Swift tests
- keep shared business logic assertions in Kotlin tests where the logic actually lives
- avoid duplicating shared-domain behavior tests across both Kotlin and Swift unless the host adds real native logic

### 31.4 Verify native hosts with xcodebuild and runtime smoke flows

Best practice:

- use `xcodebuild build -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO` for structural validation of the native iOS host
- use `./gradlew iosSimulatorArm64Test` for Kotlin tests running on the iOS simulator
- use the `xcodebuild test` command from 31.1 for Swift unit tests (it covers the app build too)
- use `xcrun simctl` for install, launch, and log inspection

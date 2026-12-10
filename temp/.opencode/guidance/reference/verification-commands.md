# Dream Verification Commands

Run all commands from project root.

## Environment Preflights

```bash
# Git readiness
git status
git diff
git log --oneline -10

# Android SDK readiness
adb devices
```

## Gradle Tests

```bash
# All tests
./gradlew testAndroidHostTest
./gradlew iosSimulatorArm64Test

# Feature-specific tests
./gradlew :feature:<name>-domain:testAndroidHostTest
./gradlew :feature:<name>-data:testAndroidHostTest
./gradlew :feature:<name>-impl:testAndroidHostTest

# Shared module tests (or :allTests for every platform)
./gradlew :shared:core-domain:testAndroidHostTest
./gradlew :shared:core-data:testAndroidHostTest
./gradlew :shared:core-presentation:testAndroidHostTest
./gradlew :shared:navigation:testAndroidHostTest
```

## Android Build

```bash
# Debug build
./gradlew :androidApp:assembleDebug

# Install on emulator
adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk

# Launch app
adb shell am start -n com.dream.template.android/.MainActivity

# Uninstall (before fresh install)
adb uninstall <package>
```

## iOS Build

```bash
# Build for simulator
xcodebuild build -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' -derivedDataPath build/xcode CODE_SIGNING_ALLOWED=NO

# Install on simulator
xcrun simctl install <device-id> build/xcode/Build/Products/Debug-iphonesimulator/iosApp.app

# Launch on simulator
xcrun simctl launch <device-id> com.dream.template.ios

# Uninstall (before fresh install)
xcrun simctl uninstall <device-id> com.dream.template.ios
```

Swift unit tests (hosted `appTests` target, sources in `iosApp/test/`; the app's Build Kotlin phase runs Swift export, so no prior Gradle build is needed). Gradle runs only Kotlin tests, never Swift tests:

```bash
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 17 Pro' CODE_SIGNING_ALLOWED=NO
# or: -destination "id=<simulator-udid>"
```

Simulator names vary per machine; list them with `xcrun simctl list devices available` and adjust `name=` (or use the UDID).

## UI Inspection

```bash
# Screenshot
adb exec-out screencap -p > screen.png               # Android
xcrun simctl io booted screenshot screen.png         # iOS simulator

# Element tree with accessibility labels and ids (both platforms)
maestro hierarchy                                    # add --device <id> when several are running

# Crash logs
adb logcat -b crash -d                               # Android
ls -t ~/Library/Logs/DiagnosticReports/*.ips          # iOS simulator (newest first)
```

## Git Operations (after verification)

```bash
# Stage intended files
git add <files>

# Create commit
git commit -m "Add <feature> feature"
```

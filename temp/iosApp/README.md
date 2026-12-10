# iosApp

Native SwiftUI app. Not a Gradle module: the Xcode project's Build Kotlin phase runs `./gradlew :shared:umbrella-core:embedSwiftExportForXcode` and imports the exported Swift modules.

## Contents

- `src/iOSApp.swift`, `src/ContentView.swift` — app entry and root view (empty state until the first feature)
- `src/Core/BridgeError.swift` — plain Swift `LocalizedError` enum (`unknown`, `message(String)`) for feature bridges to throw; it does not map Kotlin errors itself
- `src/DesignSystem/` — DreamTheme, DreamButton, DreamCard, DreamTextField, DreamSegmentedPicker, DreamEmptyStateView, DreamErrorStateView, DreamCircularProgressIndicator
- `src/<Feature>/` — per feature: `Views/`, `ViewModels/`, `Bridge/` (when the feature has a `-data` module)
- `src/Localizable.xcstrings` — iOS strings, same keys and values as `:shared:core-strings`
- `test/` — `appTests` target: bridge error and Kotlin interop tests, plus per-feature ViewModel tests

## Uses

- `:shared:umbrella-core` — via Swift export (`KotlinModules`, `SharedCoreDomain`, `SharedCoreData`)

---
paths:
  - "iosApp/**"
---

# iOS rules

Full rules: `.claude/best-practices/26-ios-project-structure-practices.md` and `27-ios-kmp-bridge-practices.md`; 28 (Xcode), 29 (strings) and 31 (Swift tests) when the task needs them. Enforced by archtest I1-I4, S4.

- Native SwiftUI only, grouped by feature: `iosApp/src/<Feature>/Views/`, `ViewModels/` (`@Observable @MainActor`), `Models/`, `Bridge/` (`[ios-1]`, I1-I2)
- Views never call Kotlin: each feature's protocol-based bridge in `<Feature>/Bridge/` maps Kotlin to Swift types; `Core/` keeps only generic bridge types such as `BridgeError` (`[ios-2]`, `[anti-19]`)
- Kotlin Swift export, not SKIE: `import <Module>` per exported module; enums are native (no `default:`), sealed types switch on `.sealedType()`, objects via `.shared`, no default arguments, `@Throws` for non-suspend throwing functions (`[ios-bridge-3]`, `[anti-20]`)
- Swift sees only `shared/umbrella-core` and its `api(...)` dependencies with `configure(...)` lines (`[ios-bridge-4]`, I4)
- Flows: `for try await x in flow.asAsyncSequence()` in a `Task` / `.task {}` (`[ios-bridge-7]`)
- Strings: same keys and English values as `strings.xml`, `%1$s` → `%@`, iOS-only keys use an `ios_` infix (`[ios-str-1]`-`[ios-str-4]`, S4)
- New `.swift` files are picked up automatically; never edit `project.pbxproj` by hand (`[ios-bridge-6]`)
- Swift tests in `iosApp/test` reference the feature (I3); run with the `xcodebuild test` command in `.claude/agents/dream-checker.md`

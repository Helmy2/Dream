# 26. iOS Project Structure Practices

Dream's iOS host is native SwiftUI only (`iosApp`), and it should stay structurally obvious.

### 26.1 Keep the native SwiftUI host organized by feature bucket with layer sub-folders

The native SwiftUI variant should group source files by feature first, then by technical role:

- `iosApp/src/Core` for generic bridge types such as `BridgeError` only
- `iosApp/src/<Feature>/Bridge` for the feature's bridge to its Kotlin `-data` module (see file 27)
- `iosApp/src/<Feature>/Models` for feature-specific Swift models and form state
- `iosApp/src/<Feature>/ViewModels` for feature-specific `@Observable` state holders
- `iosApp/src/<Feature>/Views` for feature-specific SwiftUI screens
- `iosApp/iosApp.xcodeproj` for project identity and build configuration

This mirrors how the KMP side organizes `feature/` modules: feature-first, layer inside.

Best practice:

- group files by feature bucket (`<Feature>/`, e.g. `Expense/`, `Settings/`) instead of putting every model file in a flat top-level `Models/` folder
- keep `Core/` for generic, feature-agnostic types only; feature bridges go in `<Feature>/Bridge/`
- avoid mixing bridge code into views or form state into the bridge layer
- keep the host app easy to scan for both humans and retrieval-oriented agents

### 26.2 No Compose iOS host

Compose is Android-only in this setup; there is no Compose iOS variant.

Best practice:

- keep `iOSApp.swift` as the app entry point only
- build all iOS UI in SwiftUI under `iosApp/src`
- keep Compose-specific code in Android-only modules

### 26.3 Group by feature bucket, then by layer

Best practice:

- use feature buckets (`<Feature>/`) with `Bridge/`, `Models/`, `ViewModels/`, `Views/` sub-folders inside each bucket
- keep `Core/` at the top level for generic bridge types such as `BridgeError`; no feature bridge or dependency assembly there
- Swift unit tests live in `iosApp/test/` (part of the hosted `appTests` target; tests use `@testable import app`); see file 31
- keep identity values in `iosApp.xcodeproj` and `Info.plist` so identity changes are explicit during project instantiation

### 26.4 Keep sample host copy obviously replaceable

Template starter text should explain the structure without pretending to be final product copy.

Best practice:

- keep packaged sample titles and messages clearly starter-oriented
- remove or rename sample-facing text during project instantiation
- do not let template branding or sample workflow names survive into the generated product unless explicitly retained

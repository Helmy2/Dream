# 27. iOS KMP Bridge Practices

The iOS bridge is the most important boundary between native SwiftUI and shared Kotlin code. iOS uses Kotlin **Swift export** (Beta), configured once in `shared/umbrella-core/build.gradle.kts`. There is no Objective-C framework, no SKIE, and no KMP-NativeCoroutines: Swift export covers async functions, flows, enums and sealed types natively.

### 27.1 Use one dedicated bridge per native host surface

Best practice:

- keep one bridge type per feature as the native app's access point into shared Kotlin repositories or use cases
- expose small async methods shaped for the native host instead of letting views call exported Kotlin APIs directly
- keep Kotlin-to-Swift mapping logic inside the bridge boundary

### 27.2 Prefer Swift-friendly async throws APIs over raw Result wrappers

Best practice:

- wrap Kotlin `Result<T>`-based shared APIs with Kotlin `*OrThrow` suspend wrappers before Swift consumes them; generics are erased in Swift export, so a `Result<List<Item>>` reaches Swift untyped and needs `as!` casts
- `suspend fun` is exposed to Swift as `async throws`; a thrown Kotlin exception arrives as a catchable Swift error, and cancelling the Swift `Task` cancels the coroutine (`CancellationError`)
- a **non-suspend** Kotlin function that can throw must declare `@Throws(Exception::class)` (it becomes Swift `throws`); otherwise an uncaught exception crashes the app
- let SwiftUI callers use `async throws` methods instead of pattern-matching Kotlin result wrappers
- keep error translation near the export boundary so views and ViewModels stay idiomatic in Swift

### 27.3 Verify the generated Swift names, do not guess

Best practice:

- each exported Gradle module is its own Swift module named from its path: `import SharedCoreDomain`, `import FeatureExpenseData`; `umbrella-core` itself is `KotlinModules`
- Kotlin `enum class` is a native Swift enum: `switch` exhaustively with no `default:` branch; it is `CaseIterable`
- sealed hierarchies: call `.sealedType()` and `switch` exhaustively (`switch error.sealedType() { case .message(let m): ... case .unknown: ... }`)
- `object` is reached through `.shared` (`SystemTimeProvider.shared.nowMillis()`)
- Kotlin `Int` is `Int32` in Swift; data class `copy` needs every argument
- there are no default arguments in Swift; add Kotlin overloads for Swift-facing API
- Kotlin properties named `description` or `hash` lose their Swift getter (the initializer still takes them); rename them in Swift-facing types, for example `details`

> **See also:** [28. iOS Xcode Configuration Practices](28-ios-xcode-configuration-practices.md) for Xcode project setup.

### 27.4 Make shared types visible intentionally

Best practice:

- Swift sees only `umbrella-core` and its `api(...)` project dependencies; each becomes its own Swift module
- to expose a feature, add `api(projects.feature.<name>Data)` (and `-domain`) to `umbrella-core`, plus a `configure(projects.feature.<name>Data) { rootPackage = "com.dream.template.feature.<name>.data" }` line in its `xcodeIntegration {}` block so Swift writes `FeatureExpenseData.ExpenseItem` instead of `ExportedKotlinPackages.com...ExpenseItem`
- intermediate modules should use `api` where types appear in public signatures
- when Swift suddenly cannot see a shared type, inspect the `umbrella-core` dependency chain and `configure` lines before debugging Swift code

### 27.5 Keep the SwiftUI host decoupled enough to test without Kotlin rebuild tricks

Best practice:

- define a narrow bridge protocol for native ViewModels when it improves host-side unit testing
- inject the bridge into SwiftUI ViewModels instead of hard-coding concrete Kotlin calls in every state holder
- keep the production bridge thin and keep mocks separate from production code

### 27.6 Keep Swift-facing API non-generic

Swift export erases generics: a Kotlin `List<Item>` keeps its element type, but a generic class or function parameter (`Result<T>`, `Map<String, Any>`) reaches Swift as an untyped value that needs `as!` casts. Mutable collections are not exported.

Best practice:

- prefer concrete return types such as `suspend fun loadItemsOrThrow(): List<Item>` over `Result<List<Item>>` or `Map<String, Any>`
- map to concrete Swift structs in the bridge instead of casting through untyped containers
- if a cast is unavoidable, keep it in one helper inside the bridge

### 27.7 Top-level and extension functions need no `<File>Kt` class

Top-level Kotlin functions are plain Swift functions in their module's (lifted) package namespace, e.g. `import FeatureExpenseData` then `iosExpenseRepository()`. Kotlin extension functions become Swift extension methods on the receiver, e.g. `repository.loadItemsOrThrow()`. Renaming the Kotlin file does not affect Swift call sites; renaming the function or moving it to another module does.

Best practice:

- after creating, renaming, or moving a top-level function or extension, confirm which Swift module it lands in
- if Swift cannot find a previously visible function, check that its module is still an `api` dependency of `umbrella-core` with a `configure` line

### 27.8 Bridge protocol template for new features

Every feature with an iOS presence follows the same bridge triad: protocol → concrete implementation → mock. The pattern is identical across features.

**Protocol + Concrete (one file in `iosApp/src/<FeatureName>/Bridge/`):**

```swift
// FeatureNameBridge.swift
import FeatureNameData     // iosFeatureNameRepository(), *OrThrow extensions (feature -data module)
import FeatureNameDomain   // FeatureItem, FeatureRepository

protocol FeatureNameBridge {
    func loadItems() async throws -> [FeatureItemSwift]
    func createItem(title: String) async throws -> FeatureItemSwift
}

final class SharedFeatureNameBridge: FeatureNameBridge {
    private let repository: any FeatureRepository

    init() {
        repository = iosFeatureNameRepository()
    }

    func loadItems() async throws -> [FeatureItemSwift] {
        try await repository.loadItemsOrThrow().map { self.mapFromKotlin($0) }
    }

    func createItem(title: String) async throws -> FeatureItemSwift {
        let kotlinItem = try await repository.createItemOrThrow(title: title)
        return mapFromKotlin(kotlinItem)
    }

    private func mapFromKotlin(_ item: FeatureNameDomain.FeatureItem) -> FeatureItemSwift {
        FeatureItemSwift(id: item.id, title: item.title, amount: item.amount)
    }
}
```

**Mock (separate file in `iosApp/test/`, part of the `appTests` target):**

```swift
// MockFeatureNameBridge.swift
final class MockFeatureNameBridge: FeatureNameBridge {
    var itemsToReturn: [FeatureItemSwift] = []
    var createdItem: FeatureItemSwift?
    var loadItemsError: Error?
    var createItemError: Error?
    var createCallCount = 0

    func loadItems() async throws -> [FeatureItemSwift] {
        if let error = loadItemsError { throw error }
        return itemsToReturn
    }

    func createItem(title: String) async throws -> FeatureItemSwift {
        createCallCount += 1
        if let error = createItemError { throw error }
        if let item = createdItem { return item }
        return FeatureItemSwift(id: UUID().uuidString, title: title, amount: 0)
    }
}
```

**Creating the bridge in the feature's root view** (`iosApp/src/<FeatureName>/Views/`; there is no app-wide dependency container):

```swift
struct FeatureNameListView: View {
    @State private var viewModel = FeatureNameListViewModel(bridge: SharedFeatureNameBridge())
    // ...
}
```

Tests construct the ViewModel with `MockFeatureNameBridge()` instead.

### 27.9 New Swift files need no project registration

The Xcode project (`iosApp/iosApp.xcodeproj`) uses file-system-synchronized folders, so new `.swift` files added under `iosApp/src` or `iosApp/test` are picked up automatically.

Best practice:

- add or remove Swift files directly in `iosApp/src`
- verify with `xcodebuild build -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO`

### 27.10 OrThrow bridge extensions for Kotlin Result unwrapping

The Dream template uses Kotlin-side `OrThrow` extension functions instead of unwrapping `Result` in Swift. This keeps error throwing on the Kotlin side and gives Swift a concrete, non-generic return type.

Best practice:

- create `suspend fun Repository.methodNameOrThrow(...): ReturnType` extensions in the feature's `feature/<name>-data` module for each repository method that Swift needs; `shared/umbrella-core` only exposes that module via `api(...)` plus a `configure(...)` line
- unwrap `Result<T>` in the extension: return `result.value` on `Result.Success`, throw on `Result.Failure`
- place the extensions in a file named `<Feature>RepositoryExtensions.kt` in `feature/<name>-data`, and the `ios<Feature>Repository()` factory in `feature/<name>-data/src/iosMain/kotlin`
- the bridge calls `try await repository.methodNameOrThrow()`

Template for new features:

```kotlin
// feature/<name>-data/src/commonMain/kotlin/.../<Feature>RepositoryExtensions.kt
package com.dream.template.feature.<name>.data

import com.dream.template.feature.<name>.domain.model.<Type>
import com.dream.template.feature.<name>.domain.repository.<Feature>Repository
import com.dream.template.shared.core.domain.Result

suspend fun <Feature>Repository.loadItemsOrThrow(): List<<Type>> = when (val result = loadItems()) {
    is Result.Success -> result.value
    is Result.Failure -> throw RuntimeException(result.error.toString())
}
```

Error fidelity note:

- `RuntimeException(result.error.toString())` loses the typed `AppError` (`Unknown` / `Message`)
- for MVP this is acceptable; for production, consider mapping `AppError` cases to typed Swift errors at the bridge boundary

### 27.11 Flows in Swift with Swift export

Only add flow consumption when a screen needs it; suspend functions cover one-shot loads.

Best practice:

- `Flow<T>` is an `AsyncSequence` in Swift: `for try await x in flow.asAsyncSequence() { ... }`; Swift cannot create Kotlin flows
- `StateFlow<T>` is `KotlinTypedStateFlow<T>` with a typed `.value`
- recommended SwiftUI pattern: an `@Observable @MainActor` Swift class that reads `.value` for the initial state, then collects `asAsyncSequence()` in a `Task` (or the view's `.task {}`), and cancels it when the screen goes away
- no SKIE and no KMP-NativeCoroutines are needed or used

Verifying generated names:

- build with `xcodebuild build -project iosApp/iosApp.xcodeproj -scheme iosApp ...` and read compiler errors for the exact Swift names; the generated Swift lives under `shared/umbrella-core/build/SwiftExport/`
- verify enum/sealed handling and async signatures after changing Kotlin APIs
- check for `description`/`hash` property collisions and missing default arguments

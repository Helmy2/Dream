# 29. iOS String Localization Practices

The native SwiftUI host uses Apple's `.xcstrings` String Catalog for localization, while the Android-only Compose UI uses `compose/core-strings/src/commonMain/composeResources/values/strings.xml`. These two sources must stay in sync.

### 29.1 Every shared string must match key and English value

For every user-visible string that appears in both the Compose and SwiftUI surfaces:

- The `.xcstrings` key must match the `strings.xml` `name` attribute
- The `.xcstrings` English value must match the `strings.xml` value
- Format specifiers: convert `%1$s` (XML) to `%@` (xcstrings)
- Adding a string to one file requires adding the same key and value to the other

Example — XML:
```xml
<string name="expense_title">Expenses</string>
<string name="expense_occurred_row">Occurred: %1$s</string>
```

Example — matching xcstrings entries:
```json
"expense_title" : {
    "localizations" : {
        "en" : { "stringUnit" : { "state" : "translated", "value" : "Expenses" } }
    }
},
"expense_occurred_row" : {
    "localizations" : {
        "en" : { "stringUnit" : { "state" : "translated", "value" : "Occurred: %@" } }
    }
}
```

> **See also:** [23. Resource And Localization Practices](23-resource-and-localization-practices.md) for the shared strings workflow and [19.5 All user-visible strings must come from shared resources](19-ui-quality-and-state-design-practices.md) for the Compose string resource pattern.

### 29.2 iOS-only strings belong only in xcstrings

Strings that are specific to the native SwiftUI host (instructional text, platform labels) do not need an XML counterpart. Document them with an `ios_` infix in the key:

- `<feature>_ios_<purpose>`, for example `<feature>_ios_share_hint` for an iOS-only share-sheet hint

### 29.3 Use `Text("key_name")` for localized lookup

In SwiftUI, pass the xcstrings key directly to `Text`:

```swift
Text("expense_title")
Text("expense_retry")
```

For TextField placeholders and Picker labels, the same pattern works because they also accept `LocalizedStringKey`.

For computed properties (like `ExpenseCategory.displayName`), use `String(localized:)`:

```swift
var displayName: String {
    switch self {
    case .food: String(localized: "expense_category_food")
    }
}
```

### 29.4 Verify both files during changes

When adding or changing a user-visible string:

1. Update `compose/core-strings/src/commonMain/composeResources/values/strings.xml` first (source of truth for shared strings)
2. Add a matching entry to `iosApp/src/Localizable.xcstrings` with the same key and English value
3. If the string is iOS-only, add only to the xcstrings with an `ios_` infix
4. Verify both `xcodebuild build -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO` and `./gradlew :compose:core-strings:assemble` still pass

### 29.5 No hardcoded user-visible strings in SwiftUI views

All user-visible strings in the SwiftUI host must come from the xcstrings catalog. Hardcoded literal strings are only acceptable for:

- Accessibility labels and hints (which have their own `accessibilityLabel` modifier)
- Dynamic content that originates from Kotlin (loaded via the bridge)
- Debug-only text that is stripped from release builds

### 29.6 Avoid placeholder strings that clash with Form section headers

SwiftUI Form section headers are system-uppercased at runtime (e.g., `Text("Amount")` renders as "AMOUNT"). When a TextField placeholder value partially matches a section header, the header can shadow the placeholder in Maestro text selectors and in accessibility traversal.

Best practice:

- use placeholder values that are semantically distinct from any Form section header or label in the same screen (e.g., `"0.00"` instead of `"Amount"`)
- when a section header renders a category noun (Amount, Category, Date), the corresponding TextField or Picker placeholder should use a concrete example value rather than repeating the noun
- verify clashes by inspecting the accessibility tree with `maestro hierarchy` or by running Maestro against a test build

### 29.7 Verify xcstrings output with plutil after build

Xcode compiles `.xcstrings` into one `<lang>.lproj/Localizable.strings` file per language during build. Syntax or key-reference errors are invisible at compile time and only surface at runtime as missing string lookups.

Best practice:

- after building the iOS target, locate the compiled `en.lproj/Localizable.strings` inside the built `iosApp.app` under the build products directory
- verify its structure with `plutil -p`:

```bash
plutil -p /path/to/build/Products/Debug-iphonesimulator/iosApp.app/en.lproj/Localizable.strings
```

- confirm expected keys are present with the correct English values
- a missing key at runtime is most likely an xcstrings format issue (trailing comma, missing stringUnit wrapper, or encoding) — `plutil` will surface structural errors before the app runs
- check that the source `.xcstrings` file is strict JSON as a pre-build sanity check (`plutil -convert xml1` accepts trailing commas, so it is not enough):

```bash
python3 -m json.tool iosApp/src/Localizable.xcstrings >/dev/null
```

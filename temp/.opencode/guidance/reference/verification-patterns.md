# Verification Patterns

Known Dream failure patterns. When a check fails, match the symptoms here and apply the mitigation before inventing a new fix. Read it before planning a slice that touches the same area.

### DI resolution (`di-resolution`)

- **Symptoms:** "No definition found for type", "KoinComponent injection failed", ViewModel creation error at launch
- **Where:** wiring, `-impl` Koin module, `-data` `*Module()`
- **Mitigation:** confirm every impl `module { }` and data `*Module()` is installed in `initKoin` (Structure Checks W2, W4); apply `alias(libs.plugins.koin.compiler)` where the DSL is used

### iOS bridge export missing (`ios-bridge-export`)

- **Symptoms:** "Cannot find type in scope", "Undefined symbol", "Module not found" in Swift
- **Where:** `shared/umbrella-core/build.gradle.kts`, `iosApp/src/<Feature>/Bridge`
- **Mitigation:** make the feature's `-data` (and `-domain`) an `api(...)` dependency of `umbrella-core` with a `configure(...)` line, so Swift export generates its module (Structure Check I4)

### String resource missing (`string-resource-missing`)

- **Symptoms:** "Resource not found", `MissingResourceException`, key shown instead of text
- **Where:** `shared/core-strings`, `iosApp/src/Localizable.xcstrings`
- **Mitigation:** add every string to both files before writing UI, same keys and values (Structure Check S4)

### Navigation entry not registered (`navigation-entry-missing`)

- **Symptoms:** "No navigation entry for route", blank screen in `NavDisplay`, `Navigator.goTo()` has no effect
- **Where:** `-impl` Koin module, `shared/umbrella-ui`
- **Mitigation:** install `navigation<Route> { }` in the impl Koin module and add that module to `initKoin` (Structure Checks W2, W3)

### Test mock missing (`test-mock-missing`)

- **Symptoms:** "Unresolved reference" in test files, "Mock not configured", `NullPointerException` in a test
- **Where:** `commonTest` of `-domain`, `-data`, `-impl`
- **Mitigation:** use Mokkery for repository and interface mocks, and declare `commonTest.dependencies` before writing tests

## Adding a pattern

When a failure recurs and is not listed, `dream-general` adds it here (symptoms, where, mitigation) in the same change that fixes it.

# 30. Testing-Oriented Practices To Reuse

Even without reviewing the full test suite, the architecture already exposes several good testing practices.

### 30.1 Inject time

This is the single highest-value testing rule in the app.

> **See also:** [10. Time And Logical Date Practices](10-time-and-logical-date-practices.md) for the full `TimeProvider` API and `FakeTimeProvider` usage.

### 30.2 Keep domain pure

Pure domain modules are easier to unit test and easier to port.

### 30.3 Keep repository boundaries explicit

Typed results and repository interfaces reduce mocking complexity.

For Room-backed feature data modules, common tests should not depend on Android-only database setup. Prefer:

- pure entity-to-domain and domain-to-entity mapping tests in `test`
- repository tests against fake DAO or fake database interfaces when the repository can depend on a narrow boundary
- integration tests with a real Room database only where the target setup is known to run reliably

Do not claim a Room repository is fully covered by a presentation test that mocks the repository.

### 30.4 Prefer flows for observable state sources

Flows make settings, logs, and derived state easier to observe consistently in both production and tests.

### 30.5 Keep shared test utilities in shared/core-testing

Tests live in `src/commonTest/kotlin` (common) and `src/androidHostTest/kotlin` (Android host tests) inside each module. Run them with `./gradlew testAndroidHostTest` and `./gradlew iosSimulatorArm64Test`, or one module with `./gradlew :feature:<name>-impl:testAndroidHostTest`.

Reusable fake providers and coroutine-aware helpers should live in a shared testing module instead of being recreated in each feature.

Best practice:

- keep fake time and dispatcher providers in `shared/core-testing`
- declare test helper classes (fakes, builders, fixtures) as `internal` rather than `private` when they may be shared across test files in the same module
- add coroutine test dependencies once in the shared testing module and reuse them from feature tests
- test feature behavior at the feature layer and queue semantics at the shared presentation layer
- use `@BeforeTest` and `@AfterTest` for repeated main dispatcher setup in ViewModel tests instead of inlining `Dispatchers.setMain(...)` in every test
- prefer explicit flow/state testing such as Turbine where transition order matters
- construct meaningful date, month, and time cases with `kotlinx-datetime` helpers instead of unexplained raw epoch values

### 30.6 Use Mokkery for mocks

The project bundles [Mokkery](https://mokkery.dev) (version `mokkery` in `gradle/libs.versions.toml`, currently 3.7.0) as the KMP-native mocking library. It uses a Kotlin compiler plugin (not reflection), so it works on all targets including iOS and Wasm.

- **No per-module setup** — the `dream.kmp.android` convention plugin (`build-logic`) applies the `dev.mokkery` Gradle plugin and adds `mokkery-coroutines` to `commonTest`; use it only in tests, never in main code
- **Suspend-friendly** — use `everySuspend` for coroutine methods and `verifySuspend` for interaction checks
- **Mock at method level** — create mocks inside individual test methods rather than as shared fields to keep tests isolated

```kotlin
val repository = mock<SampleRepository> {
    everySuspend { loadItems() } returns Result.Success(listOf(...))
}
val viewModel = SampleViewModel(repository = repository)
```

For paused or conditional answers, use `calls`:

```kotlin
val repository = mock<SampleRepository> {
    everySuspend { loadItems() } calls {
        releaseLoad.await()
        Result.Success(emptyList())
    }
}
```

Interaction verification is available when needed:

```kotlin
verifySuspend(exhaustiveOrder) {
    repository.loadItems()
}
```

Defaults to strict mode (un-stubbed calls throw). For very simple interfaces (single method), anonymous objects remain acceptable. Complex reusable fakes belong in `shared/core-testing`.

# 9. Domain Layer Practices

The domain layer in this architecture style contains some of the most reusable patterns.

### 9.1 Pure Kotlin domain

The domain layer should remain platform-agnostic and framework-light.

Good rules to preserve:

- domain models describe business meaning, not storage shape
- use cases express user or system actions clearly
- repository interfaces live in domain, implementations live in data

### 9.2 Explicit result modeling

`shared/core-domain` defines the result type every feature uses:

```kotlin
sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>
    data class Failure(val error: AppError) : Result<Nothing>
}

sealed interface AppError {
    data object Unknown : AppError
    data class Message(val value: String) : AppError
}
```

Operations with no value return `Result<Unit>`.

Why this is valuable:

- expected failures are typed
- business logic does not rely on unchecked exceptions for normal flow
- callers must handle success and failure deliberately

Best practice to copy:

- return `Result<T>` from domain-facing operations that can fail expectedly
- express failures as `AppError` (`Unknown` or `Message`); `Failure` holds an `AppError`, so a feature cannot plug its own error type into `Result` without changing `shared/core-domain`

### 9.3 Cancellation-safe suspend result helpers

If a shared helper wraps suspend infrastructure work into a typed result, it must preserve structured concurrency.

Best practice:

- use the shared `runSuspendCatching` helper in `shared/core-domain` (`Result.kt`) instead of ad hoc `runCatching` in repositories
- always rethrow `CancellationException`
- map only real failures into domain or app errors

### 9.4 Use case naming

Good use case names are generally action-oriented and readable:

- `ObserveQuranStateUseCase`
- `TogglePrayerStatusUseCase`
- `SetDynamicThemeUseCase`
- `SeedPrayerHabitsUseCase`

Best practice:

- name use cases after clear business intent
- prefer `ObserveX`, `SetX`, `ToggleX`, `MarkX`, `ComputeX`, `AdvanceX`

### 9.5 Time access through a contract

This is one of the strongest rules in the repository:

- domain and feature code must not call `Clock.System.now()` directly
- current time, current date, logical year/month, and shared date formatting flow through `TimeProvider`

Why it matters:

- testability
- deterministic logic
- centralized rollover behavior
- easier support for religious or product-specific day boundaries

> **See also:** [10. Time And Logical Date Practices](10-time-and-logical-date-practices.md) for the full `TimeProvider` API and verification rules.

### 9.6 Degrade gracefully on expected failures

- return typed failures (`Result.Failure(AppError)`) instead of crashing normal app flow
- invalid stored values fall back to safe, explicit defaults
- map infrastructure problems into business-level outcomes at the repository boundary

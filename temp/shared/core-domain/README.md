# :shared:core-domain

Pure Kotlin types every feature domain builds on. No UI, persistence, network or DI.

## Contents

- `Result<T>` — success / failure wrapper returned by repositories and use cases
- `AppError` — sealed error type shared by all layers
- `TimeProvider` and `SystemTimeProvider` — the only source of time: `nowMillis()`, `today()`, `currentYearMonth()`, `formatDate()`, `formatDateTime()`; plus `YearMonth`, `DateFormatStyle`, `DateTimeFormatStyle`, `LocalDate.toYearMonth()`
- `session/SessionInfo`, `session/SessionStorage` — session model and storage interface
- Tests: `Result` behavior, `TimeProvider` formatting and dates

## Uses

- Libraries: kotlinx-coroutines, kotlinx-datetime

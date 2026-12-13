# :shared:core-domain

Pure Kotlin types every feature domain builds on. No UI, persistence, network or DI.

## Contents

- `Result<T>` — success / failure wrapper returned by repositories and use cases
- `AppError` — sealed error type shared by all layers
- Tests: `Result` behavior

No `TimeProvider` yet: the first feature that needs time adds it here (best-practices 10.1).

## Uses

- Libraries: kotlinx-coroutines

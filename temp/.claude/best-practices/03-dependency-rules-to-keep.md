# 3. Dependency Rules To Keep

These are among the most valuable practices to carry into another project.

### 3.1 Strict dependency direction

- `:feature:x-domain` should depend only on shared pure core modules such as `shared/core-domain`
- `:feature:x-data` should depend on its own `domain` plus shared runtime infrastructure
- `:feature:x-api` should depend only on the KMP Navigation 3 runtime (`api(libs.navigation3.runtime)`, for `NavKey`) and minimal shared contracts; not on `compose/navigation` (a Compose module), no Compose, no Koin module definitions
- `:feature:x-impl` should depend on its own `api`, its own `domain`, `compose/navigation`, `compose/core-presentation`, `compose/designsystem`, and `compose/core-strings`
- no module outside a feature should depend on `:feature:x-impl`
- other features that navigate to feature X depend on `:feature:x-api` only

### 3.2 Aggregator exception pattern

A useful exception pattern is allowing one aggregator-style feature:

- `:feature:dashboard-impl`

This module depends on other features' `domain` modules only, never their `impl` modules. That is a good pattern for a dashboard or overview feature.

Best rule to copy:

- if a feature aggregates other features, let it depend only on their pure domain contracts

### 3.3 Project-specific exception to review before copying

In some codebases, one feature data module may end up depending on another feature's data and domain modules.

This is a coupling worth reviewing before reusing the pattern in another project. In a new app, prefer one of these alternatives:

- move shared logic into a shared core module
- expose a domain contract instead of depending on another feature's data implementation
- isolate setup or seeding responsibilities behind a dedicated shared service

Treat cross-feature data-module coupling as an exception, not a standard.

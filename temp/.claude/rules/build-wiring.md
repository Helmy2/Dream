---
paths:
  - "**/build.gradle.kts"
  - "settings.gradle.kts"
  - "gradle/libs.versions.toml"
  - "shared/umbrella-*/**"
---

# Build and wiring rules

Full rules: `.claude/guidance/gradle-build.md`, `.claude/best-practices/03-dependency-rules-to-keep.md` and `04-feature-module-template.md`. Enforced by archtest M1-M3, D1-D5, X1-X2, R2, W1-W4, I4.

- One `include(":feature:<name>-<layer>")` per module; the Gradle path mirrors the directory; leaf names unique (M2, M3)
- Apply one convention plugin (`dream.kmp.library`, `dream.compose`, `dream.feature.impl`); shared build settings go in `build-logic`, not module scripts (`[anti-7]`); versions only in `gradle/libs.versions.toml`
- Dependency direction: domain → `shared/core-domain` only; data → its domain + shared runtime; api → `libs.navigation3.runtime` only; impl → its api, domain, `compose/navigation`, `core-presentation`, `designsystem`, `core-strings` (`[dep-1]`-`[dep-4]`)
- Nothing but `compose/umbrella-ui` depends on a feature's `-impl` (X1); another feature's `-data` is an exception recorded in `archtest` `Exceptions.kt` (X2)
- `compose/umbrella-ui`: the feature's `-impl` and `-api` dependencies (W1) and its Koin modules in `appModules` (W2, W4)
- `shared/umbrella-core`: `api(projects.feature.<x>Data)` and a `configure(...) { rootPackage = ... }` line for each feature Swift uses (I4)
- `alias(libs.plugins.koin.compiler)` in every module that uses the Koin DSL
- Every `projects.*` dependency is named in the module README's `## Uses` (R2)

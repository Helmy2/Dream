---
paths:
  - "feature/*-impl/**"
  - "compose/**"
---

# Compose and presentation rules

Full rules: `.claude/best-practices/17-presentation-layer-practices.md` (19 UI states, 20 forms, 21 design system, 22 navigation). Enforced by archtest D5, P1, W1-W3, S1-S3 and detekt's Compose rules.

- MVI: `UiState` (long-lived), `UiAction` (inputs), `UiEvent` (one-off) on the `MviViewModel` base (`[pres-1]`); state holds UI models, never domain types (`[feat-7]`)
- `XxxScreen` collects the ViewModel; `XxxContent(state, onAction, modifier)` is pure and previewable (`[pres-5]`, `[pres-6]`)
- Every screen implements Loading, Empty, Content and Error as the impl README lists them
- ViewModels: `viewModel<T>()` from `org.koin.plugin.module.dsl.viewModel`, never a `viewModel { }` lambda or Koin annotations (`[di-2]`, `[di-3]`); mappers by Koin `factory` (`[feat-6]`)
- Navigation: `navigation<Route> { }` entries in the impl Koin module, routes from `-api` only (`[nav-2]`, `[nav-4]`, W3)
- `DreamTheme` design-system components and tokens before raw Material3; a raw Material3 use is documented (S2)
- No hardcoded text: keys `<feature>_<purpose>` in `compose/core-strings`, mirrored in `iosApp/src/Localizable.xcstrings` (`[res-1]`-`[res-4]`, S1, S4)
- Multiplatform: `commonMain` uses no Android-only API (`android.*`, `LocalContext`, `testTagsAsResourceId`, `androidx.activity`/`core`); that code goes in `androidMain` or `androidApp` (`[arch-8]`, P1)
- Composables: stable parameters (no `List`/`Map`/`Set` without an immutable wrapper), `modifier: Modifier = Modifier` applied at the root, nothing built during composition (`[comp-1]`, detekt Compose rules)
- Presentation tests cover each state, action and event (T1)

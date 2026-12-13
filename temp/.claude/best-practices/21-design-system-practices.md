# 21. Design System Practices

A shared design system provides reusable UI primitives for all feature modules.

### 21.1 Shared tokens beyond colors and typography

A shared theme can expose composition locals for:

- spacing
- elevation
- size
- border radius
- motion

Best practice:

- treat spacing, size, radius, and motion as first-class tokens
- avoid scattering raw `dp` values everywhere
- use `DreamTheme` tokens for spacing, shape, size, and color decisions in feature UI unless a documented exception is required

### 21.2 Reusable app-wide components

All shared components live under `designsystem/components/`, one file per component or family. The starter ships the set every screen needs:

- `AppBar` — M3 `TopAppBar` wrapper
- `Button` — primary/secondary/destructive/outlined/tertiary variants via `ButtonVariant`
- `IconButton` — M3 IconButton wrapper
- `TextField` — `OutlinedTextField` with Dream color styling
- `Card` — elevated/outlined/filled variants via `CardVariant`; slot-based (title, body, accent, leading, action, content)
- `ProgressIndicator` — `LinearProgressIndicator` (determinate/indeterminate) and `CircularProgressIndicator` (three sizes)

When a feature needs one that is missing (dialog, sheet, snackbar, switch, tabs, navigation bar...), add it here as a thin M3 wrapper using `DreamTheme` tokens and the same patterns, with a preview, and list it in the module README.

Key patterns:
- 24dp corner radius for cards and bottom sheets
- `titleMedium`/`bodyMedium` typography convention
- `DreamTheme.spacing.md` (16dp) inner padding
- `ComponentSize` enum (Small/Medium/Large) for size variants
- Variant enums (`ButtonVariant`, `CardVariant`) map to different M3 implementations internally

### 21.3 Prefer design-system components in features

Feature UI should use Dream design-system components before raw Material or ad hoc Compose components.

Default rule:

- use `compose/designsystem` components where one exists
- when none exists, add the wrapper to `compose/designsystem` (21.2) rather than using raw Material3 in the feature; raw Material3 stays only for a documented behavior a wrapper cannot express
- do not build one-off local button/card/text-field styles inside feature modules when an existing design-system component covers the need
- keep screen-specific layout in the feature, but keep reusable visual primitives in `compose/designsystem`

> **See also:** [19. UI Quality And State Design Practices](19-ui-quality-and-state-design-practices.md) for state-specific UX expectations.

### 21.4 Keep design-system components layout-agnostic where possible

Components define surface behavior and semantics, not screen-specific layout.

Best practice:
- slot-based APIs (leading, trailing, content, action) let callers supply layout
- avoid hardcoding outer padding or fixed widths

### 21.5 Preview every component

Every public composable in the design system has a `private` preview annotated with `@PreviewLightDark`. This ensures visual coverage across light/dark modes without polluting the public API.

Prefer slot-based previews that demonstrate the component with realistic sample content.

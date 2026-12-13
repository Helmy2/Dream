# :compose:navigation

Central Navigation 3 runtime: the back stack and the app shell. Features contribute entries through Koin; they never own a back stack.

## Contents

- `Navigator` — back stack of `NavKey`s with `goTo` / `goBack`
- `AppNavigation` — `NavDisplay` built from the Koin-provided entry providers
- `AppShell` — wraps `AppNavigation` in `AppTheme`
- Tests: `Navigator` stack behavior

## Uses

- `:compose:designsystem` — shell components
- Libraries: Navigation 3 runtime (exported) and UI, Koin Compose and Koin Navigation 3, Material 3

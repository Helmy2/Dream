# :androidApp

Thin Android host: starts Koin and shows the shared Compose app. No product behavior lives here.

## Contents

- `MainActivity` — installs the splash screen, calls `initKoin(applicationContext)`, sets `DreamApp` as content with `testTagsAsResourceId` on (Android-only: Compose test tags become resource ids for Maestro `id:` selectors)
- `AndroidManifest.xml`, launcher strings, light/night colors and styles

## Uses

- `:shared:umbrella-core` — Koin core module and data layer
- `:compose:umbrella-ui` — `DreamApp`, `initKoin`, every feature's UI
- Libraries: AndroidX Activity Compose, SplashScreen, Compose runtime and UI

# :androidApp

Thin Android host: starts Koin and shows the shared Compose app. No product behavior lives here.

## Contents

- `MainActivity` — installs the splash screen, calls `initKoin(applicationContext)`, sets `DreamApp()` as content
- `AndroidManifest.xml`, launcher strings, light/night colors and styles

## Uses

- `:shared:umbrella-core` — Koin core module and data layer
- `:shared:umbrella-ui` — `DreamApp`, `initKoin`, every feature's UI
- Libraries: AndroidX Activity Compose, SplashScreen, Lifecycle Compose, Compose UI

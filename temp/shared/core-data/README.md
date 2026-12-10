# :shared:core-data

Shared persistence and network plumbing for feature `-data` modules.

## Contents

- `buildBundledRoomDatabase()` — Room builder on the bundled SQLite driver; `androidDatabaseDirectory()` / `iosDatabaseDirectory()` for the file location
- `createDataStore()` — expect/actual Preferences DataStore factory
- `session/DataStoreSessionStorage` — `SessionStorage` backed by DataStore
- `network/HttpClientFactory` — Ktor client with JSON, logging, auth (OkHttp on Android, Darwin on iOS)
- `network/RemoteErrorMapper` — `Throwable.toAppError()`

## Uses

- `:shared:core-domain` — `AppError`, `SessionStorage`
- Libraries: Room (exported), DataStore Preferences (exported), Ktor client (exported), SQLite bundled, kotlinx-coroutines

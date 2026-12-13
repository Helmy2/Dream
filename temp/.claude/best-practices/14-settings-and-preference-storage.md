# 14. Settings And Preference Storage

Settings can be stored through DataStore Preferences and mapped into a domain model.

### 14.1 Observe one typed settings object

A settings repository can expose `Flow<AppSettings>` instead of many unrelated flows.

This is a strong practice because:

- consumers read one coherent settings snapshot
- defaults are centralized
- invalid stored enum values are safely recovered with fallback logic

### 14.2 Convert primitive storage into domain types at the repository boundary

Examples:

- strings into `CalculationMethod`
- strings into `AppTheme`
- strings into `AppLanguage`
- booleans and coordinates into `LocationMode`

Best practice:

- never let UI or use cases parse raw preference keys directly

### 14.3 Adding DataStore to a feature

The starter ships no DataStore: an app without settings carries nothing. A feature that stores settings (or auth tokens, 12.4 step 5) adds it to its own `-data` module. When a second feature needs it, move the factory into a new `shared/core-data` module (add it to `settings.gradle.kts` and, if Swift needs it, export it from `shared/umbrella-core`) and give each feature its own file name.

**1. Dependency** (`feature/<name>-data/build.gradle.kts`; the version is already in the catalog):

```kotlin
commonMain.dependencies { implementation(libs.androidx.datastore.preferences.core) }
```

Use `datastore-preferences-core` (not `datastore-preferences`): it is the multiplatform artifact.

**2. Factory** (expect/actual, one file per feature so features never share keys):

```kotlin
// commonMain
internal const val <NAME>_PREFS_FILE = "<name>.preferences_pb"

expect fun create<Name>DataStore(context: Any?): DataStore<Preferences>

// androidMain
actual fun create<Name>DataStore(context: Any?): DataStore<Preferences> {
    val appContext = (context as Context).applicationContext
    return PreferenceDataStoreFactory.create { appContext.filesDir.resolve(<NAME>_PREFS_FILE) }
}

// iosMain
@OptIn(ExperimentalForeignApi::class)
actual fun create<Name>DataStore(context: Any?): DataStore<Preferences> = DataStoreFactory.create(
    storage = OkioStorage(
        fileSystem = FileSystem.SYSTEM,
        serializer = PreferencesSerializer,
        producePath = {
            val documents = requireNotNull(
                NSFileManager.defaultManager.URLForDirectory(NSDocumentDirectory, NSUserDomainMask, null, true, null)?.path,
            )
            "$documents/$<NAME>_PREFS_FILE".toPath()
        },
    ),
)
```

**3. Wiring**: create exactly one instance per file (DataStore fails if two instances open the same file). Android, the data Koin module takes the app context, `fun <name>DataModule(appContext: Any?) = module { single { create<Name>DataStore(appContext) }; ... }`, added to `appModules(appContext)` in `compose/umbrella-ui` (`MainActivity` already passes `applicationContext`); iOS, `ios<Name>Repository()` creates it once with `null` and keeps it (15.6).

**4. Repository**: one typed settings `Flow` with defaults (14.1), keys private to the repository, raw values parsed into domain types there (14.2).

**5. Tests**: test the repository against a DataStore on a temporary file (`PreferenceDataStoreFactory.createWithPath { tmpPath }`) or a fake behind the repository's own interface; cover defaults and invalid stored values.

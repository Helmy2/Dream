# 13. Offline-First Storage Practices (Room)

The starter ships no database: an app that only needs a few settings uses DataStore (14.3), and an app that needs none carries nothing. A feature that stores lists or records adds Room to its own `-data` module. The feature owns its database class, entities, DAOs and schema export; nothing of it goes into `shared/core-data`. When a second feature needs Room, the shared builder policy (step 3) may move into a `shared/core-data` module (create it as in 14.3).

### 13.1 Adding a Room database

**1. Build setup** (`feature/<name>-data/build.gradle.kts`; versions are already in the catalog):

```kotlin
plugins {
    id("dream.kmp.library")
    alias(libs.plugins.koin.compiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.sqlite.bundled)
        }
    }
}

dependencies {
    listOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64")
        .forEach { add(it, libs.androidx.room.compiler) }
}

room { schemaDirectory("$projectDir/schemas") }
```

Commit the `schemas/` directory.

**2. Database, entities, DAOs** (`src/commonMain/kotlin/.../local/`):

```kotlin
@Entity(tableName = "<name>_item")
data class <Name>ItemEntity(@PrimaryKey val id: String, val title: String, val updatedAtMillis: Long)

@Dao
interface <Name>ItemDao {
    @Query("SELECT * FROM <name>_item ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<<Name>ItemEntity>>

    @Upsert
    suspend fun upsert(item: <Name>ItemEntity)
}

@Database(entities = [<Name>ItemEntity::class], version = 1, exportSchema = true)
@ConstructedBy(<Name>DatabaseConstructor::class)
abstract class <Name>Database : RoomDatabase() {
    abstract fun itemDao(): <Name>ItemDao
}

@Suppress("KotlinNoActualForExpect") // Room's KSP generates the actuals
expect object <Name>DatabaseConstructor : RoomDatabaseConstructor<<Name>Database> {
    override fun initialize(): <Name>Database
}
```

**3. Builder** (expect/actual, same shape as `create<Name>DataStore(context: Any?)` in 14.3): the bundled SQLite driver and `Dispatchers.Default` on both platforms, so Android and iOS behave the same.

```kotlin
// commonMain
expect fun <name>DatabaseBuilder(context: Any?): RoomDatabase.Builder<<Name>Database>

fun build<Name>Database(context: Any?): <Name>Database = <name>DatabaseBuilder(context)
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.Default)
    .build()

// androidMain
actual fun <name>DatabaseBuilder(context: Any?): RoomDatabase.Builder<<Name>Database> {
    val appContext = (context as Context).applicationContext
    return Room.databaseBuilder<<Name>Database>(
        context = appContext,
        name = appContext.getDatabasePath("<name>.db").absolutePath,
    )
}

// iosMain
@OptIn(ExperimentalForeignApi::class)
actual fun <name>DatabaseBuilder(context: Any?): RoomDatabase.Builder<<Name>Database> {
    val documents = requireNotNull(
        NSFileManager.defaultManager.URLForDirectory(NSDocumentDirectory, NSUserDomainMask, null, true, null)?.path,
    )
    return Room.databaseBuilder<<Name>Database>(name = "$documents/<name>.db")
}
```

**4. Wiring**: Android, the data Koin module takes the app context, `fun <name>DataModule(appContext: Any?) = module { single { build<Name>Database(appContext) }; single { get<<Name>Database>().itemDao() }; ... }`, added to `appModules(appContext)` in `compose/umbrella-ui`; iOS, `ios<Name>Repository()` calls `build<Name>Database(null)` once and keeps the instance (15.6). Expose DAOs individually so repositories depend only on the DAO they need.

**5. Repository**: map entity ↔ domain in `mapper/` (12.5); return `Flow` of domain models for observed data; wrap writes so failures become `Result.Failure(AppError)` and `CancellationException` is rethrown (12.2).

**6. Tests**: test the repository against a fake DAO (an in-memory map behind the DAO interface) in `commonTest`; add real-database tests only where they run reliably on the host (30).

> **Reference:** [Android Room KMP documentation](https://developer.android.com/kotlin/multiplatform/room)

### 13.2 Entity design follows feature boundaries

- let entities model stable persistence needs, not temporary UI shapes
- use singleton rows when the business object is logically singular, such as a goal or a bookmark
- prefix table names with the feature so two features never collide

### 13.3 Migrations

- during first-pass iteration `fallbackToDestructiveMigration(dropAllTables = true)` on the builder is acceptable to recover from stale local schemas
- once users have real data, remove it: bump `version`, prefer additive changes with `@AutoMigration`, and write explicit `Migration`s only when a transformation needs it
- keep exported schemas in version control

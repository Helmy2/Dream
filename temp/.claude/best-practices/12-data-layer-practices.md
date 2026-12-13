# 12. Data Layer Practices

The data layer is designed to translate external systems into domain-safe behavior.

### 12.1 Repository implementations own translation

Repositories should:

- talk to Room, DataStore, APIs, sensors, or platform adapters
- map DTOs/entities into domain models
- convert infrastructure failures into domain errors
- expose domain-friendly return types

### 12.2 Use `safeCall` for local writes and exception mapping

One good pattern is using `safeCall` to catch non-cancellation exceptions and map them into typed failures.

Why this is good:

- reduces repeated `try/catch`
- preserves coroutine cancellation
- creates a standard repository error boundary

Rule to copy exactly:

- always rethrow `CancellationException`
- never swallow coroutine cancellation in repository helpers

### 12.3 Cache before network when appropriate

A repository implementation can check cached data first, then fetch remote data only if needed.

Reusable lesson:

- prefer local cache as the first read path in offline-first or low-churn features
- persist normalized data after remote fetch
- return domain models, not raw remote objects

### 12.4 Adding network access (Ktor)

The starter ships no network code: an app that does not talk to a backend carries no HTTP client. The first feature that needs one adds it to its own `-data` module. When a second feature needs the same client setup, move the shared part (`HttpClientFactory`, `toAppError()`) into a `shared/core-data` module (create it as in 14.3) and list it in its README.

**1. Dependencies** (`feature/<name>-data/build.gradle.kts`; versions are already in the catalog):

```kotlin
commonMain.dependencies {
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.logging)
    // implementation(libs.ktor.client.auth)  // only with bearer tokens (step 5)
}
androidMain.dependencies { implementation(libs.ktor.client.okhttp) }
iosMain.dependencies { implementation(libs.ktor.client.darwin) }
```

Android also needs `<uses-permission android:name="android.permission.INTERNET" />` in `androidApp/src/main/AndroidManifest.xml`.

**2. Client** (`src/commonMain/kotlin/.../remote/<Name>HttpClient.kt`; the engine comes from the platform dependency):

```kotlin
fun create<Name>HttpClient(baseUrl: String): HttpClient = HttpClient {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    install(Logging) {
        level = LogLevel.INFO // never BODY/HEADERS in release: it logs tokens and personal data
        sanitizeHeader { it == HttpHeaders.Authorization }
    }
    defaultRequest {
        url(baseUrl)
        contentType(ContentType.Application.Json)
    }
}
```

**3. Remote source and DTOs** (`remote/`): `@Serializable` DTOs, one class that makes the calls and returns DTOs. DTOs never leave the data module; map them to domain models in `mapper/` (12.5).

**4. Errors**: the repository catches failures and returns `Result.Failure(AppError)`; rethrow `CancellationException` (12.2):

```kotlin
private fun Throwable.toAppError(): AppError = when (this) {
    is ResponseException -> AppError.Message("Remote error: ${response.status.value}")
    is SerializationException -> AppError.Message("Serialization error")
    is IOException -> AppError.Message("Network error")
    else -> AppError.Unknown
}
```

**5. Auth (only if the backend needs tokens)**: keep tokens in the feature's DataStore (14.3; never in URLs or logs) behind a small interface, and install Ktor `Auth { bearer { loadTokens { ... } refreshTokens { ... } } }` reading from it.

**6. Wiring**: Android, in the feature's data Koin module, `single { create<Name>HttpClient(BASE_URL) }` plus the remote source and repository; iOS, build the same client inside `ios<Name>Repository()` (15.6). Each backend gets its own client: logging, timeouts and auth stay per feature.

**7. Tests**: test the repository with Ktor `MockEngine` (`ktor-client-mock`, add it to the catalog) or a mocked remote source; cover success, HTTP error and malformed JSON.

### 12.5 Mappers belong near their boundary

The repository uses dedicated mapper files for DTO/entity conversion.

Best practice:

- keep mapping logic out of UI and use cases
- separate storage shape from domain shape
- use dedicated mapper classes at important boundaries

Recommended mapper placement:

- data layer: DTO <-> entity <-> domain mapping stays in the **feature's** data layer, not the shared data layer
- presentation layer: domain -> UI mapping stays in presentation

Anti-example: mappers that convert `Entity → FeatureDomainModel` belong in `feature/<name>-data/.../mapper/`, not in `shared/core-data/mapper/`. Feature entities, DAOs, and the Room database live in the feature's own `-data` module too; a `shared/core-data` module, once it exists, keeps only feature-independent infrastructure. Placing feature mappers in shared data creates unnecessary coupling and breaks the feature boundary.

Recommended mapper style:

- prefer mapper classes over extension functions for presentation mapping
- keep one mapper focused on one transformation direction or one feature area
- make mapper dependencies explicit through constructor injection when needed

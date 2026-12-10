# 4. Feature Module Template

The canonical feature shape in Dream is:

```text
feature/
  <name>-domain/
  <name>-data/
  <name>-api/
  <name>-impl/        # Android-only (Compose)
```

Gradle names a project after its leaf directory, so leaf names must be unique: `<name>-domain`, `<name>-data`, `<name>-api`, `<name>-impl`. Each is included in `settings.gradle.kts` as `include(":feature:<name>-impl")` and referenced as `projects.feature.<name>Impl` in dependencies. Kotlin packages are unchanged (`com.example.feature.<name>.domain`).

Typical `build.gradle.kts` shapes:

```kotlin
// <name>-domain / <name>-data (Android + iOS)
plugins { id("dream.kmp.library") }
kotlin {
    android { namespace = "com.example.feature.<name>.domain" }
    sourceSets {
        commonMain.dependencies { api(projects.shared.coreDomain) }
    }
}

// <name>-api (Android + iOS): NavKey only, no Compose, no shared/navigation (check D2)
plugins { id("dream.kmp.library") }
kotlin {
    android { namespace = "com.example.feature.<name>.api" }
    sourceSets {
        commonMain.dependencies { api(libs.navigation3.runtime) }
    }
}

// <name>-impl (Android-only)
plugins {
    id("dream.feature.impl")
    alias(libs.plugins.koin.compiler)
}
kotlin {
    android { namespace = "com.example.feature.<name>.impl" }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.<name>Api)
            implementation(projects.feature.<name>Domain)
            implementation(projects.shared.navigation)
            implementation(projects.shared.corePresentation)
            implementation(projects.shared.designsystem)
            implementation(projects.shared.coreStrings)
        }
    }
}
```

Compose and the `impl` module are Android-only; iOS uses SwiftUI plus the `domain`/`data` modules.

Multi-word features must use one consistent naming convention across module names (which equal directory names) and Kotlin packages. Use a single slug consistently, such as `expense-details-impl` (accessor `projects.feature.expenseDetailsImpl`) with `com.example.feature.expense.details...`, and document the mapping between slug and package segments. Module names must stay unique across the project.

### 4.1 Domain module responsibilities

`domain` should contain:

- domain models
- repository interfaces
- use cases
- domain-specific errors
- pure business rules

`domain` should not contain:

- Compose
- Android APIs
- iOS APIs
- Room annotations
- Ktor clients
- DataStore (setup lives in `shared/core-data` with expect/actual)

### 4.2 Data module responsibilities

`data` should contain:

- repository implementations
- DAO usage
- DTOs
- mappers
- remote calls
- local caching logic
- exception-to-domain-error mapping

### 4.3 API module responsibilities

`api` defines the public surface of the feature. Other modules navigate to this feature through its `api` without knowing anything about its implementation.

`api` should contain:

- feature `NavKey` route types (e.g. `data object SampleRoute : NavKey`)
- any other minimal public presentation contracts needed by the app shell or other features

`api` should not contain:

- screens or composables
- ViewModels
- Koin module definitions
- Room, Ktor, or data-layer code

Dependency rule: any module that needs to navigate to this feature depends on `projects.feature.<name>Api`, never on `projects.feature.<name>Impl`.

### 4.4 Impl module responsibilities

`impl` provides the full feature implementation. Nothing outside this feature should depend on it directly.

`impl` should contain:

- screens and content composables
- UI models: state, action, event, item, content
- mapper classes that map domain models into UI models
- ViewModels
- Koin module that registers the ViewModel and installs Navigation 3 entry providers via `navigation<Route> { FeatureScreen() }`
- platform UI effects only when needed

Presentation mapper rule:

- map from domain models to UI models inside the impl layer
- implement presentation mappers as classes, not extension functions
- keep mapping logic explicit so it is easy to inject, test, replace, and review

Mapper invocation rule:

- inject PresentationMapper into ViewModels via Koin `factory` — do not create mappers in composables via `remember { }`
- ViewModels must use the injected mapper to convert domain models into UI models before exposing them in state
- composable views must receive already-mapped UI models and perform zero domain-to-UI transformation

UI state rule:

- ViewModel state fields must use UI model types, not domain types
- domain models must not appear in state classes — they must be stopped at the ViewModel boundary
- UI model classes live in `feature/<name>-impl` alongside state, action, and event definitions

`impl` depends on:

- `projects.feature.<name>Api`
- `projects.feature.<name>Domain`
- `projects.shared.navigation`, `projects.shared.corePresentation`, `projects.shared.designsystem`, `projects.shared.coreStrings`
- never `projects.feature.<name>Data` (check D5); the data Koin module is registered in `initKoin` instead

### 4.5 Why this template scales

This split keeps the public navigation contract stable and small. Other features and the app shell depend only on `api`. The `impl` can be replaced, refactored, or tested in isolation without affecting callers. Review discussions are clearer because every class has an obvious home and cross-feature coupling is easy to detect from the dependency graph.

### 4.6 Feature DI Module boilerplate

Every feature `impl` module needs a Koin module that registers ViewModels and installs Navigation 3 entry providers. The pattern is identical across features:

```kotlin
// feature/<name>-impl/src/commonMain/kotlin/com/.../di/<Name>Module.kt
import org.koin.compose.koinInject
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import org.koin.plugin.module.dsl.viewModel

@OptIn(KoinExperimentalAPI::class)
val <name>UiModule = module {
    factory { FeaturePresentationMapper(get()) }
    viewModel<FeatureViewModel>()

    navigation<FeatureListRoute> {
        val navigator = koinInject<Navigator>()
        FeatureListScreen(
            onNavigateDetail = { id -> navigator.goTo(FeatureDetailRoute(id)) },
        )
    }

    navigation<FeatureDetailRoute> { route ->
        val navigator = koinInject<Navigator>()
        FeatureDetailScreen(
            selectedId = route.id,
            onNavigateBack = { navigator.goBack() },
        )
    }
}
```

Registration steps for a new feature:

1. Create the DI module file in `feature/<name>-impl/src/commonMain/kotlin/.../di/`
2. Add the feature dependencies to `shared/umbrella-ui/build.gradle.kts`:
   ```kotlin
   commonMain.dependencies {
       implementation(projects.feature.<name>Impl)
       api(projects.feature.<name>Api)
   }
   ```
3. Import and add `<name>UiModule` to the `modules(...)` call in `UiModule.kt`
4. Run `./gradlew :shared:umbrella-core:testAndroidHostTest`; its `CoreModuleTest` only checks that `coreModule()` resolves `TimeProvider`, so it does not cover feature registrations (umbrella-ui has no tests)

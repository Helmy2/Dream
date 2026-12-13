# 15. Dependency Injection Practices

This approach uses Koin with a composition-root mindset.

Dream-generated modules should use the Koin compiler plugin with Koin DSL registrations for compile-time safety. Do not use annotation-based DI such as `@KoinViewModel`, `@Module`, or `@ComponentScan` in generated feature code unless the user explicitly requests annotation style.

### 15.1 DI starts at the top

Best practice:

- call `startKoin` only from top-level app initialization paths
- call the guarded `initKoin` once from the host (the starter does it in `MainActivity.onCreate`); its `if (hasStartedKoin) return` guard makes repeated calls harmless
- expose a shared guarded startup helper for host apps so repeated Android, iOS, preview, or test entry points do not accidentally start Koin twice
- let modules contribute registrations, but do not let features bootstrap DI themselves

Move the call to a custom `Application.onCreate()` only if a Service, BroadcastReceiver, or `ContentProvider` (e.g., WorkManager init) needs DI before the first Activity starts.

### 15.2 Split DI by layer and platform

Good reusable pattern:

- non-Compose shared modules provide domain/data registrations
- feature `impl` modules provide ViewModel and Navigation 3 entry-provider registrations
- feature `api` modules contain no Koin definitions; they are pure public contracts
- Android and iOS provide product runtime platform factories or implementations through dedicated startup paths
- composition roots assemble everything together without making exported core modules depend on Compose

### 15.3 Constructor injection everywhere possible

Most of the codebase follows constructor injection for repositories, use cases, and view models.

That remains the cleanest default.

### 15.4 Prefer DI-managed ViewModel creation

If a screen state holder is a lifecycle `ViewModel`, register it with the DI container through the dedicated view-model DSL instead of a plain factory.

Best practice:

- register view models with `viewModel<FeatureViewModel>()` inside the feature `impl` Koin module
- let Compose retrieve view models through `koinViewModel()` instead of building them from `rememberCoroutineScope()`
- keep runtime parameters explicit and rare
- keep ViewModel and Navigation 3 entry-provider modules out of SwiftUI-facing `umbrella-core` modules
- import it as `org.koin.plugin.module.dsl.viewModel`; the Koin compiler plugin resolves the constructor at compile time, so there is no lambda
- do not use annotation-based DI such as `@KoinViewModel`, `@Module`, or `@ComponentScan` unless the user explicitly requests annotation style

### 15.5 Feature impl installs Navigation 3 entry providers

The feature `impl` Koin module uses the Navigation 3 DSL to register entry provider installers for the feature's screens.

Best practice:

- use `navigation<Route> { FeatureScreen() }` inside the `impl` module's Koin module
- the route type comes from `feature/<name>-api`; the screen comes from `feature/<name>-impl`
- `compose/umbrella-ui` imports feature `impl` Koin modules so all navigation installers are available before `NavDisplay` renders
- do not register navigation entry providers in shared core, app shells, or feature `api` modules

> **See also:** [22. Navigation Practices](22-navigation-practices.md) for the full Navigation 3 architecture and [4.6 Feature DI Module boilerplate](04-feature-module-template.md) for the Koin module template.

### 15.6 iOS gets dependencies without Koin

iOS never starts Koin. Each feature's `-data` module exposes an `ios<Feature>Repository()` factory (`src/iosMain/kotlin`) that builds the repository and its dependencies; the SwiftUI bridge calls it (see [27](27-ios-kmp-bridge-practices.md)).

Best practice:

- pass platform services (encryptor, location, notifications) into the factory through shared interfaces instead of reaching across boundaries directly

### 15.7 Koin compiler plugin setup reference

**Plugin setup** (per module in `build.gradle.kts`, only in modules that use the Koin compiler-plugin DSL, such as `viewModel<T>()`; plain `module { single { } }` needs no plugin):
```kotlin
plugins {
    id("dream.feature.impl")
    alias(libs.plugins.koin.compiler)
}
```

The plugin needs no per-module id under Gradle.

**Module dependencies** (in `feature/<name>-impl/build.gradle.kts`):
```kotlin
commonMain.dependencies {
    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.koin.composeNavigation3)
}
```

**Compiler DSL registrations** (in `feature/<name>-impl/src/commonMain/kotlin/.../di/FeatureModule.kt`):
```kotlin
import org.koin.compose.koinInject
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation
import org.koin.plugin.module.dsl.viewModel

@OptIn(KoinExperimentalAPI::class)
val featureModule = module {
    // ViewModel (lifecycle-backed; constructor resolved by the compiler plugin)
    viewModel<FeatureViewModel>()

    // PresentationMapper (factory — new instance per injection)
    factory { FeaturePresentationMapper(get()) }

    // Navigation 3 entry providers
    navigation<FeatureListRoute> {
        val navigator = koinInject<Navigator>()
        FeatureListScreen(
            onNavigateDetail = { id -> navigator.goTo(FeatureDetailRoute(id)) }
        )
    }
}
```

The repository binding does not belong here: `impl` never depends on its own `-data` (check D5).

**Data module** (in `feature/<name>-data/src/commonMain/kotlin/.../di/FeatureDataModule.kt`):
```kotlin
import org.koin.dsl.module

fun featureDataModule() = module {
    // Repository (singleton)
    single<FeatureRepository> { FeatureRepositoryImpl(get(), get()) }
}
```

**Umbrella import** (in `compose/umbrella-ui/src/commonMain/kotlin/.../di/UiModule.kt`): add both to `appModules`, the list `initKoin` starts and `KoinGraphTest` verifies:
```kotlin
fun appModules(appContext: Any? = null): List<Module> = listOf(
    featureDataModule(),
    featureModule,
    navigatorModule,
)
```

Best practice:

- use `viewModel<T>()` for ViewModels, never a `viewModel { }` lambda ([di-3])
- use `factory { }` for stateless helpers like mappers (new instance per injection)
- use `single { }` for repositories and shared services (one instance per app)
- import `viewModel` from `org.koin.plugin.module.dsl.viewModel` only
- do not use `@KoinViewModel`, `@Module`, `@ComponentScan`, or `@ComponentWithoutAnnotation` unless the user explicitly requests annotation style
- run `./gradlew :compose:umbrella-ui:testAndroidHostTest`; `KoinGraphTest` verifies that every definition in `appModules()` has a definition for each constructor parameter, so a module missing from `appModules` or a dependency nobody provides fails here, not at launch


### 15.8 Stable composition root

- do not create repositories, use cases or ViewModels in a composable body that may recompose; root composables retrieve DI-managed ViewModels (`koinViewModel()`), they do not build them
- do not pair `rememberCoroutineScope()` with manual ViewModel factories for screen lifetime
- start initial loading from a stable lifecycle-aware entry point (see 17.7), not from repeated construction

> **Reference:** [Koin KMP documentation](https://insert-koin.io/docs/reference/koin-mp/kmp/)

package com.dream.template.compose.di

import com.dream.template.compose.home.HomeRoute
import com.dream.template.compose.home.placeholderHomeModule
import com.dream.template.compose.navigation.Navigator
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val navigatorModule = module {
    single { Navigator(startDestination = HomeRoute) }
}

private var hasStartedKoin = false

// Feature data modules that need the Android Context (Room, DataStore) take appContext from here.
@Suppress("UnusedParameter")
fun appModules(appContext: Any? = null): List<Module> = listOf(
    placeholderHomeModule,
    navigatorModule,
)

fun initKoin(appContext: Any? = null, appDeclaration: KoinAppDeclaration = {}) {
    if (hasStartedKoin) return

    startKoin {
        appDeclaration()
        modules(appModules(appContext))
    }
    hasStartedKoin = true
}

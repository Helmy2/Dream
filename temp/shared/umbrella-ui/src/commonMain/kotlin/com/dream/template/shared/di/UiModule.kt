package com.dream.template.shared.di

import com.dream.template.shared.home.HomeRoute
import com.dream.template.shared.home.placeholderHomeModule
import com.dream.template.shared.navigation.Navigator
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val navigatorModule = module {
    single { Navigator(startDestination = HomeRoute) }
}

private var hasStartedKoin = false

fun appModules(appContext: Any? = null): List<Module> = listOf(
    coreModule(appContext),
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

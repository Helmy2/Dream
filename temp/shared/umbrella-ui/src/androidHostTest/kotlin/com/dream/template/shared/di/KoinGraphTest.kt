package com.dream.template.shared.di

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

/**
 * Verifies the whole graph `initKoin` starts: every constructor parameter of every definition has a definition.
 * The Koin compiler plugin checks only the definitions inside one Gradle module, so a feature module left out of
 * [appModules], or a dependency another module was meant to provide, otherwise fails only at launch.
 */
class KoinGraphTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `every definition in appModules resolves`() {
        appModules().forEach { module ->
            // Types passed in by hand rather than resolved from Koin.
            module.verify(extraTypes = listOf(NavKey::class, String::class, Any::class))
        }
    }
}

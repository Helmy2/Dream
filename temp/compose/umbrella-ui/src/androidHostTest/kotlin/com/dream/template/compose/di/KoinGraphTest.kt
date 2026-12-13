package com.dream.template.compose.di

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

/** The Koin compiler plugin checks one Gradle module at a time; this checks the graph across all of them. */
class KoinGraphTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `every definition in appModules resolves`() {
        appModules().forEach { module ->
            module.verify(extraTypes = listOf(NavKey::class, String::class, Any::class))
        }
    }
}

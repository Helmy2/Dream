package com.dream.template.shared.di

import com.dream.template.shared.core.domain.TimeProvider
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.koin.dsl.koinApplication

class CoreModuleTest {
    @Test
    fun resolvesTimeProvider() {
        val koin = koinApplication {
            modules(coreModule())
        }.koin

        assertNotNull(koin.get<TimeProvider>())
    }
}

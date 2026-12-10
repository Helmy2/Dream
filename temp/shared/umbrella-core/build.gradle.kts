plugins {
    id("dream.kmp.library")
    alias(libs.plugins.koin.compiler)
}

kotlin {
    android { namespace = "com.dream.template.shared.umbrella.core" }

    sourceSets {
        commonMain.dependencies {
            api(projects.shared.coreData)
            api(projects.shared.coreDomain)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}

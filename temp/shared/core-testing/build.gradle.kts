plugins {
    id("dream.kmp.library")
}

kotlin {
    android { namespace = "com.dream.template.shared.core.testing" }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.coreData)
            implementation(projects.shared.coreDomain)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

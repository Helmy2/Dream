plugins {
    id("dream.kmp.library")
}

kotlin {
    android { namespace = "com.dream.template.shared.core.data" }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.coreDomain)
            api(libs.androidx.room.runtime)
            api(libs.androidx.datastore.preferences.core)
            api(libs.ktor.client.core)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.auth)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}

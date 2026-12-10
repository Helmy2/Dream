// Shared module that runs on Android and iOS (pure Kotlin: domain, data, presentation logic).
plugins {
    id("dream.kmp.android")
    id("org.jetbrains.kotlinx.kover")
}

kotlin {
    iosArm64()
    iosSimulatorArm64()
}

// Coverage floor for the layers that hold the logic: `./gradlew koverVerify` fails a feature's domain or data
// module under 70% line coverage (host tests). Other modules are measured but not judged.
// ponytail: one fixed floor; ratchet it per module once apps grow, so coverage that exists cannot be deleted silently.
if (Regex(""":feature:.+-(domain|data)""").matches(path)) {
    kover {
        reports {
            verify {
                rule { minBound(70) }
            }
        }
    }
}

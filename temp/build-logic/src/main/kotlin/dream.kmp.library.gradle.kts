plugins {
    id("dream.kmp.android")
    id("org.jetbrains.kotlinx.kover")
}

kotlin {
    iosArm64()
    iosSimulatorArm64()
}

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

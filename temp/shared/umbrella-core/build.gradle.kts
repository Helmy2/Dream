import org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl

plugins {
    id("dream.kmp.library")
    alias(libs.plugins.koin.compiler)
}

kotlin {
    android { namespace = "com.dream.template.shared.umbrella.core" }

    // Each api() project dependency is exported as its own Swift module named after its Gradle path;
    // rootPackage lifts its package to the top level (SharedCoreDomain.AppError).
    export {
        @OptIn(ExperimentalSwiftExportDsl::class)
        swift {
            moduleName = "KotlinModules"
            rootPackage = "com.dream.template.shared.di"
            xcodeIntegration {
                configure(projects.shared.coreDomain) { rootPackage = "com.dream.template.shared.core.domain" }
                configure(projects.shared.coreData) { rootPackage = "com.dream.template.shared.core.data" }
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.shared.coreData)
            api(projects.shared.coreDomain)
            implementation(libs.koin.core)
        }
    }
}

package com.dream.template.archtest

import kotlin.test.Test

class ModuleGraphTest {
    private val features = Project.features

    @Test
    fun `M2 every feature module on disk is included`() = check {
        for (f in features) {
            for (layer in Feature.LAYERS) {
                if (f.exists(layer) && f.path(layer) !in Project.modules) {
                    add("M2", f.path(layer), "not included; add include(\"${f.path(layer)}\") to settings.gradle.kts")
                }
            }
        }
    }

    @Test
    fun `M3 leaf module names are unique`() = check {
        Project.modules.groupBy { it.substringAfterLast(':') }.filterValues { it.size > 1 }.forEach { (leaf, paths) ->
            add("M3", leaf, "used by ${paths.joinToString()}; rename so every leaf directory is unique")
        }
    }

    @Test
    fun `D1 domain is pure Kotlin`() = check {
        val bannedDeps =
            listOf(
                "-data",
                "-impl",
                "-api",
                ":core-data",
                ":designsystem",
                ":navigation",
                ":core-presentation",
                ":umbrella-",
            )
        for (f in features.filter { it.exists("domain") }) {
            val path = f.path("domain")
            Project.projectDeps(path).filter { dep -> bannedDeps.any { it in dep } }
                .forEach { add("D1", path, "depends on $it; domain depends only on other domain modules") }
            libraries(path, "compose", "room", "ktor", "koin").forEach { add("D1", path, "uses library $it") }
            Project.imports(path).filter { (_, imp) -> PLATFORM_IMPORTS.any { imp.startsWith(it) } }
                .forEach { (file, imp) -> add("D1", Project.relative(file), "imports $imp; domain is pure Kotlin") }
        }
    }

    @Test
    fun `D2 api holds routes only`() = check {
        for (f in features.filter { it.exists("api") }) {
            val path = f.path("api")
            Project.projectDeps(path).filter { it.startsWith(":feature:") }
                .forEach { add("D2", path, "depends on $it; api depends on no feature module") }
            libraries(path, "compose", "koin", "room").forEach { add("D2", path, "uses library $it") }
            Project.imports(path).filter { (_, imp) -> imp.startsWith("org.koin") }
                .forEach { (file, imp) -> add("D2", Project.relative(file), "imports $imp; no Koin in api") }
        }
    }

    @Test
    fun `D3 api declares a NavKey route`() = check {
        for (f in features.filter { it.exists("api") }) {
            if (Project.sources(f.path("api")).none { "NavKey" in it.readText() }) {
                add("D3", f.path("api"), "declares no NavKey route type")
            }
        }
    }

    @Test
    fun `D4 data does not depend on presentation`() = check {
        for (f in features.filter { it.exists("data") }) {
            val path = f.path("data")
            Project.projectDeps(path).filter { dep ->
                dep.endsWith("-impl") ||
                    listOf(":core-presentation", ":designsystem", ":navigation").any { dep.endsWith(it) }
            }.forEach { add("D4", path, "depends on $it") }
            libraries(path, "compose").forEach { add("D4", path, "uses library $it") }
        }
    }

    @Test
    fun `D5 impl depends on its own api and domain, never its own data`() = check {
        for (f in features.filter { it.exists("impl") }) {
            val path = f.path("impl")
            val deps = Project.projectDeps(path)
            for (layer in listOf("api", "domain")) {
                if (f.path(layer) !in deps) add("D5", path, "does not depend on ${f.path(layer)}")
            }
            if (f.path("data") in
                deps
            ) {
                add("D5", path, "depends on ${f.path("data")}; data is wired in compose/umbrella-ui")
            }
        }
    }

    @Test
    fun `X1 only umbrella-ui depends on a feature impl`() = check {
        for (f in features) {
            for (module in Project.modules) {
                if (module in f.ownModules || module == ":compose:umbrella-ui") continue
                if (f.path("impl") in Project.projectDeps(module)) {
                    add("X1", module, "depends on ${f.path("impl")}; callers use ${f.path("api")}")
                }
            }
        }
    }

    @Test
    fun `X2 no other module depends on a feature's data (warning)`() {
        for (f in features) {
            for (module in Project.modules) {
                if (module in f.ownModules || module.substringAfterLast(":").startsWith("umbrella-")) continue
                if (f.path("data") in Project.projectDeps(module)) {
                    warn(
                        "X2",
                        module,
                        "depends on ${f.path("data")}; record it in Exceptions.kt with the user's yes",
                    )
                }
            }
        }
    }

    @Test
    fun `P1 compose code stays multiplatform`() = check {
        val composeModules = Project.modules.filter { it.startsWith(":compose:") } +
            features.filter { it.exists("impl") }.map { it.path("impl") }
        for (module in composeModules) {
            Project.imports(module)
                .filter { (file, _) -> "/src/commonMain/" in file.invariantSeparatorsPath }
                .filter { (_, imp) -> ANDROID_ONLY_IMPORTS.any { imp.startsWith(it) } }
                .forEach { (file, imp) ->
                    add("P1", Project.relative(file), "imports Android-only $imp in commonMain; move it out")
                }
        }
    }

    private fun libraries(path: String, vararg families: String) =
        Regex("""libs\.([\w.]+)""").findAll(Project.buildText(path)).map { it.groupValues[1] }
            .filter { alias -> families.any { alias.contains(it) } && !alias.startsWith("plugins.") }
            .distinct().toList()

    private companion object {
        val PLATFORM_IMPORTS = listOf("android.", "androidx.", "io.ktor", "org.koin", "java.", "javax.")

        // ponytail: a known-API list, not a compiler check; a jvm() target in dream.compose would catch every case.
        val ANDROID_ONLY_IMPORTS = listOf(
            "android.",
            "java.",
            "javax.",
            "androidx.activity.",
            "androidx.core.",
            "androidx.compose.ui.platform.LocalContext",
            "androidx.compose.ui.platform.LocalView",
            "androidx.compose.ui.semantics.testTagsAsResourceId",
            "androidx.compose.ui.res.",
        )
    }
}

fun check(block: Violations.() -> Unit) = Violations().apply(block).assertNone()

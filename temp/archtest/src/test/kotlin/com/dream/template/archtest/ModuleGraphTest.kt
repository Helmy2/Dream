package com.dream.template.archtest

import kotlin.test.Test

/**
 * Structure Checks M1-M3, D1-D5, X1 (X2 as a warning): which modules exist and which may depend on which.
 * `Presentation -> Domain <- Data` holds only if the build files say so; nothing else enforces it.
 */
class ModuleGraphTest {
    private val features = Project.features

    @Test
    fun `M1 every feature has domain, api and impl modules`() = check {
        for (f in features) {
            for (layer in listOf("domain", "api", "impl")) {
                if (!f.exists(layer)) {
                    add(
                        "M1",
                        f.path(layer),
                        "missing; create feature/${f.name}-$layer/build.gradle.kts",
                    )
                }
            }
        }
    }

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
                add("D5", path, "depends on ${f.path("data")}; data is wired in shared/umbrella-ui")
            }
        }
    }

    @Test
    fun `X1 only umbrella-ui depends on a feature impl`() = check {
        for (f in features) {
            for (module in Project.modules) {
                if (module in f.ownModules || module == ":shared:umbrella-ui") continue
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
                if (module in f.ownModules || module.startsWith(":shared:umbrella-")) continue
                if (f.path("data") in Project.projectDeps(module)) {
                    warn(
                        "X2",
                        module,
                        "depends on ${f.path("data")}; record the cross-feature reuse in specs/decisions.yaml",
                    )
                }
            }
        }
    }

    /** Catalog libraries (`libs.compose.ui`) a build file names whose alias contains one of [families]. */
    private fun libraries(path: String, vararg families: String) =
        Regex("""libs\.([\w.]+)""").findAll(Project.buildText(path)).map { it.groupValues[1] }
            .filter { alias -> families.any { alias.contains(it) } && !alias.startsWith("plugins.") }
            .distinct().toList()

    private companion object {
        val PLATFORM_IMPORTS = listOf("android.", "androidx.", "io.ktor", "org.koin", "java.", "javax.")
    }
}

fun check(block: Violations.() -> Unit) = Violations().apply(block).assertNone()

package com.dream.template.archtest

import java.io.File
import kotlin.test.Test

/**
 * Structure Checks W1-W4, I4: a feature is reachable only when the umbrellas wire it. An unwired Koin module
 * compiles and passes every test, then fails at launch with "No definition found".
 */
class WiringTest {
    private val features = Project.features
    private val umbrellaUi = ":shared:umbrella-ui"
    private val umbrellaCore = ":shared:umbrella-core"

    @Test
    fun `W1 umbrella-ui depends on the feature's impl and api`() = check {
        val deps = Project.projectDeps(umbrellaUi)
        for (f in features.filter { it.exists("impl") }) {
            for (layer in listOf("impl", "api")) {
                if (f.path(layer) !in deps) add("W1", umbrellaUi, "does not depend on ${f.path(layer)}")
            }
        }
    }

    @Test
    fun `W2 every impl Koin module is installed in umbrella-ui`() = check {
        val umbrella = text(Project.dir(umbrellaUi).resolve("src/commonMain"))
        for (f in features.filter { it.exists("impl") }) {
            declared(f.path("impl"), Regex("""^val\s+(\w+)\s*=\s*module\b""", RegexOption.MULTILINE))
                .filter { !Regex("""\b$it\b""").containsMatchIn(umbrella) }
                .forEach {
                    add("W2", f.path("impl"), "Koin module `$it` is not installed in appModules (shared/umbrella-ui)")
                }
        }
    }

    @Test
    fun `W3 impl installs Navigation 3 entry providers`() = check {
        for (f in features.filter { it.exists("impl") }) {
            if (Project.sources(f.path("impl")).none { "navigation<" in it.readText() }) {
                add("W3", f.path("impl"), "installs no `navigation<Route> { }` entry provider")
            }
        }
    }

    @Test
    fun `W4 every data Koin module function is called from an umbrella`() = check {
        val umbrellas = text(Project.dir(umbrellaUi).resolve("src")) + text(Project.dir(umbrellaCore).resolve("src"))
        for (f in features.filter { it.exists("data") }) {
            declared(f.path("data"), Regex("""\bfun\s+(\w+Module)\s*\(""")).filter { "$it(" !in umbrellas }
                .forEach {
                    add("W4", f.path("data"), "`$it()` is not called from shared/umbrella-ui or shared/umbrella-core")
                }
        }
    }

    @Test
    fun `I4 umbrella-core exports the feature's data to Swift`() = check {
        val build = Project.buildText(umbrellaCore)
        for (f in features.filter { it.exists("data") && it.hasIos }) {
            val accessor = f.accessor("data")
            if ("api($accessor)" !in build) add("I4", umbrellaCore, "has no `api($accessor)`")
            if ("configure($accessor)" !in build) add("I4", umbrellaCore, "has no `configure($accessor) { ... }`")
        }
    }

    private fun declared(module: String, pattern: Regex) = Project.sources(module)
        .flatMap { file -> pattern.findAll(file.readText()).map { it.groupValues[1] }.toList() }
        .distinct()

    private fun text(dir: File) =
        dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.joinToString("\n") { it.readText() }
}

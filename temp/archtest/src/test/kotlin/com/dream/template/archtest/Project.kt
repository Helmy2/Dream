package com.dream.template.archtest

import java.io.File
import kotlin.test.fail

object Project {
    val root: File = File(System.getProperty("project.root") ?: "..").canonicalFile

    val modules: List<String> by lazy {
        Regex("""^\s*include\(\s*"([^"]+)"\s*\)""", RegexOption.MULTILINE)
            .findAll(file("settings.gradle.kts").readText())
            .map { it.groupValues[1] }
            .toList()
    }

    val features: List<Feature> by lazy {
        val fromSettings = modules.mapNotNull { FEATURE_PATH.matchEntire(it)?.groupValues?.get(1) }
        val fromDisk = file("feature").listFiles().orEmpty()
            .filter { File(it, "build.gradle.kts").isFile }
            .mapNotNull { FEATURE_DIR.matchEntire(it.name)?.groupValues?.get(1) }
        (fromSettings + fromDisk).distinct().sorted().map(::Feature)
    }

    val applicationId: String? by lazy {
        val build = file("androidApp/build.gradle.kts").readText()
        Regex("""applicationId\s*=\s*"([^"]+)"""").find(build)?.groupValues?.get(1)
    }

    fun file(relative: String) = File(root, relative)

    fun dir(gradlePath: String) = file(gradlePath.removePrefix(":").replace(':', '/'))

    fun buildFile(gradlePath: String) = File(dir(gradlePath), "build.gradle.kts")

    fun buildText(gradlePath: String) = buildFile(gradlePath).takeIf { it.isFile }?.readText().orEmpty()

    fun projectDeps(gradlePath: String): List<String> = Regex("""projects((?:\.\w+)+)""").findAll(buildText(gradlePath))
        .map { accessorToPath(it.groupValues[1]) }
        .distinct()
        .toList()

    fun sources(gradlePath: String, tests: Boolean = false): List<File> = File(dir(gradlePath), "src").walkTopDown()
        .filter { it.isFile && it.extension == "kt" }
        .filter { isTestSource(it) == tests }
        .toList()

    fun isTestSource(file: File) = file.invariantSeparatorsPath.substringAfter("/src/").substringBefore('/')
        .let { it.endsWith("Test") || it == "test" }

    fun imports(gradlePath: String): List<Pair<File, String>> = sources(gradlePath).flatMap { source ->
        source.readLines().filter { it.startsWith("import ") }.map { source to it.removePrefix("import ").trim() }
    }

    fun relative(file: File) = file.relativeTo(root).invariantSeparatorsPath

    fun accessorToPath(accessor: String) = accessor.trimStart('.').split('.').joinToString("") { ":" + kebab(it) }

    fun kebab(camel: String) = camel.replace(Regex("([a-z0-9])([A-Z])"), "$1-$2").lowercase()

    fun camel(kebab: String) = kebab.split('-').mapIndexed { i, part ->
        if (i == 0) part else part.replaceFirstChar(Char::uppercase)
    }.joinToString("")

    private val FEATURE_PATH = Regex(""":feature:(.+)-(domain|data|api|impl)""")
    private val FEATURE_DIR = Regex("""(.+)-(domain|data|api|impl)""")
}

class Feature(val name: String) {
    val stem = Project.camel(name)

    val iosDir = stem.replaceFirstChar(Char::uppercase)

    fun path(layer: String) = ":feature:$name-$layer"

    fun accessor(layer: String) = "projects.feature.$stem${layer.replaceFirstChar(Char::uppercase)}"

    fun exists(layer: String) = Project.buildFile(path(layer)).isFile

    val hasIos get() = Project.file("iosApp/src/$iosDir").isDirectory

    val ownModules get() = LAYERS.map(::path)

    override fun toString() = name

    companion object {
        val LAYERS = listOf("domain", "data", "api", "impl")
    }
}

class Violations {
    private val found = mutableListOf<String>()

    fun add(id: String, where: String, message: String) {
        Exceptions.reason(id, where)?.let {
            println("EXCEPTION $id $where: $it")
            return
        }
        found += "$id $where: $message"
    }

    fun assertNone() {
        if (found.isNotEmpty()) fail("${found.size} Structure Check failure(s):\n" + found.joinToString("\n"))
    }
}

fun warn(id: String, where: String, message: String) {
    if (Exceptions.reason(id, where) == null) println("WARNING $id $where: $message")
}

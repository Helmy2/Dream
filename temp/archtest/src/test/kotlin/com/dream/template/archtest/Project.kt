package com.dream.template.archtest

import java.io.File
import kotlin.test.fail

/** The project as the checks see it: files on disk, read fresh for every test run. */
object Project {
    val root: File = File(System.getProperty("dream.root") ?: "..").canonicalFile

    /** Gradle paths from `include("...")` lines in `settings.gradle.kts`, in file order. */
    val modules: List<String> by lazy {
        Regex("""^\s*include\(\s*"([^"]+)"\s*\)""", RegexOption.MULTILINE)
            .findAll(file("settings.gradle.kts").readText())
            .map { it.groupValues[1] }
            .toList()
    }

    /** Feature names, from included modules and from `feature/<f>-<layer>/build.gradle.kts` on disk. */
    val features: List<Feature> by lazy {
        val fromSettings = modules.mapNotNull { FEATURE_PATH.matchEntire(it)?.groupValues?.get(1) }
        val fromDisk = file("feature").listFiles().orEmpty()
            .filter { File(it, "build.gradle.kts").isFile }
            .mapNotNull { FEATURE_DIR.matchEntire(it.name)?.groupValues?.get(1) }
        (fromSettings + fromDisk).distinct().sorted().map(::Feature)
    }

    val applicationId: String? by lazy {
        Regex("""applicationId\s*=\s*"([^"]+)"""").find(file("androidApp/build.gradle.kts").readText())?.groupValues?.get(1)
    }

    fun file(relative: String) = File(root, relative)

    fun dir(gradlePath: String) = file(gradlePath.removePrefix(":").replace(':', '/'))

    fun buildFile(gradlePath: String) = File(dir(gradlePath), "build.gradle.kts")

    fun buildText(gradlePath: String) = buildFile(gradlePath).takeIf { it.isFile }?.readText().orEmpty()

    /** `projects.shared.coreDomain` accessors a build file names, as Gradle paths (`:shared:core-domain`). */
    fun projectDeps(gradlePath: String): List<String> =
        Regex("""projects((?:\.\w+)+)""").findAll(buildText(gradlePath))
            .map { accessorToPath(it.groupValues[1]) }
            .distinct()
            .toList()

    /** Kotlin source files under `src/`, main sources only unless [tests] is true. */
    fun sources(gradlePath: String, tests: Boolean = false): List<File> =
        File(dir(gradlePath), "src").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { isTestSource(it) == tests }
            .toList()

    /** The source set is the folder right under `src/`: `commonTest`, `androidHostTest`, `test`. */
    fun isTestSource(file: File) = file.invariantSeparatorsPath.substringAfter("/src/").substringBefore('/')
        .let { it.endsWith("Test") || it == "test" }

    fun imports(gradlePath: String): List<Pair<File, String>> =
        sources(gradlePath).flatMap { source ->
            source.readLines().filter { it.startsWith("import ") }.map { source to it.removePrefix("import ").trim() }
        }

    fun relative(file: File) = file.relativeTo(root).invariantSeparatorsPath

    fun accessorToPath(accessor: String) =
        accessor.trimStart('.').split('.').joinToString("") { ":" + kebab(it) }

    fun kebab(camel: String) = camel.replace(Regex("([a-z0-9])([A-Z])"), "$1-$2").lowercase()

    fun camel(kebab: String) = kebab.split('-').mapIndexed { i, part ->
        if (i == 0) part else part.replaceFirstChar(Char::uppercase)
    }.joinToString("")

    private val FEATURE_PATH = Regex(""":feature:(.+)-(domain|data|api|impl)""")
    private val FEATURE_DIR = Regex("""(.+)-(domain|data|api|impl)""")
}

class Feature(val name: String) {
    /** Accessor stem: `expense-details` → `expenseDetails`. */
    val stem = Project.camel(name)

    /** iOS folder: `expense-details` → `ExpenseDetails`. */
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

/** Collects violations; a test fails once, listing all of them. */
class Violations {
    private val found = mutableListOf<String>()

    /** [id] is the Structure Check ID (`D1`); [where] the module or file it is about. */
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

/** A `warning` check: reported, never failing the build; the checker fixes or explains each one. */
fun warn(id: String, where: String, message: String) {
    if (Exceptions.reason(id, where) == null) println("WARNING $id $where: $message")
}

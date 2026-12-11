package com.dream.template.archtest

import kotlin.test.Test

/**
 * Structure Checks R1-R2: every module's README is its spec, so it must exist and name what the module uses.
 * R3 (Contents matches the code) needs judgment and stays with the dream-checker review.
 */
class ReadmeTest {
    private val modules = Project.modules.map { it to Project.dir(it) } + ("iosApp" to Project.file("iosApp"))

    @Test
    fun `R1 every module has a README with Contents and Uses`() = check {
        for ((module, dir) in modules) {
            val readme = dir.resolve("README.md")
            if (!readme.isFile) {
                add("R1", module, "no README.md; use .claude/guidance/templates/module-readme-template.md")
                continue
            }
            val lines = readme.readLines().map { it.trim() }
            for (heading in listOf("## Contents", "## Uses")) {
                if (heading !in lines) add("R1", module, "README.md has no `$heading` heading")
            }
        }
    }

    @Test
    fun `R2 every README names its project dependencies`() = check {
        for (module in Project.modules) {
            val readme = Project.dir(module).resolve("README.md").takeIf { it.isFile }?.readText() ?: continue
            Project.projectDeps(module).filter { "`$it`" !in readme }
                .forEach { add("R2", module, "README.md does not name `$it` under ## Uses") }
        }
    }
}

package com.dream.template.archtest

import kotlin.test.Test
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Structure Check S4 (S1-S3 as warnings): Android and iOS show the same copy under the same keys.
 * Android keys live in shared/core-strings, iOS keys in iosApp/src/Localizable.xcstrings.
 */
class StringsTest {
    private val androidFile = Project.file("shared/core-strings/src/commonMain/composeResources/values/strings.xml")
    private val iosFile = Project.file("iosApp/src/Localizable.xcstrings")

    private val android: Map<String, String> by lazy {
        Regex("""<string\s+name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(androidFile.readText())
            .associate { it.groupValues[1] to unescapeXml(it.groupValues[2]) }
    }

    private val ios: Map<String, String?> by lazy {
        val strings = Json.parseToJsonElement(iosFile.readText()).jsonObject["strings"]?.jsonObject.orEmpty()
        strings.mapValues { (key, entry) ->
            entry.jsonObject["localizations"]?.jsonObject?.get("en")?.jsonObject?.get("stringUnit")
                ?.jsonObject?.get("value")?.jsonPrimitive?.content ?: key.takeIf { entry.jsonObject.isEmpty() }
        }
    }

    @Test
    fun `S4 every Android key exists on iOS with the same English value`() = check {
        for ((key, value) in android) {
            val iosValue = ios[key]
            when {
                key !in ios -> add("S4", key, "missing from iosApp/src/Localizable.xcstrings")

                iosValue == null || normalize(iosValue) != normalize(value) ->
                    add("S4", key, "Android \"$value\" but iOS \"$iosValue\" (`%1\$s` maps to `%@`)")
            }
        }
        ios.keys.filter { it !in android && "_ios_" !in it && !it.startsWith("ios_") }
            .forEach {
                add("S4", it, "iOS-only key without an `ios_` infix; add it to shared/core-strings or rename it")
            }
    }

    @Test
    fun `S1 to S3 impl text comes from core-strings (warnings)`() {
        for (f in Project.features.filter { it.exists("impl") }) {
            for (source in Project.sources(f.path("impl"))) {
                val text = source.readText()
                if ("Text(\"" in text) {
                    warn("S1", Project.relative(source), "hardcoded Text(\"...\"); use a shared/core-strings key")
                }
                if ("import androidx.compose.material3" in text) {
                    warn(
                        "S2",
                        Project.relative(source),
                        "raw Material3 import; use shared/designsystem or document the exception",
                    )
                }
            }
            val prefix = f.name.replace('-', '_') + "_"
            if (android.keys.none { it.startsWith(prefix) }) warn("S3", f.name, "no string key starts with `$prefix`")
        }
    }

    /** Placeholders compared by kind: `%1$s` == `%@`, `%d` == `%lld`. */
    private fun normalize(value: String) = value
        .replace(Regex("""%(\d+\$)?(s|@)"""), "%@")
        .replace(Regex("""%(\d+\$)?(l{0,2}d)"""), "%d")

    private fun unescapeXml(value: String) = value.trim()
        .replace("\\'", "'").replace("\\\"", "\"").replace("\\n", "\n")
        .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&")
}

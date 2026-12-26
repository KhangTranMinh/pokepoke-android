package com.khangtm.pokepoke.buildlogic.structure

import org.tomlj.Toml
import org.tomlj.TomlArray
import org.tomlj.TomlTable

/**
 * Module structure read from `configs/build/structure.toml` (docs/design/build.md §3a).
 *
 * Everything in this file is a pure function (text in, value out, no Gradle),
 * so it is unit tested without a build. Plugins receive a [ModuleStructure] instead of hardcoded project paths.
 */

internal class ModuleStructureException(message: String) : RuntimeException(message)

private fun structureFail(message: String): Nothing = throw ModuleStructureException(message)

private val SECTIONS = mapOf(
    "library" to setOf("testImplementation", "excludeAutoDependencies"),
    "feature" to setOf("api", "impl"),
    "app" to setOf("debugTool"),
    "kover" to setOf("minLineCoverage", "modules"),
)
private val RULE_KEYS = setOf("from", "except", "to", "reason")

/**
 * Parses and validates [text]. [projects] is every project path of the build (without the root project);
 * a path without wildcard must be one of them (catches typos), a pattern with wildcard must match at least one
 * (no dead rule).
 */
internal fun parseModuleStructure(text: String, projects: Set<String>): ModuleStructure {
    val file = STRUCTURE_FILE
    val toml = Toml.parse(text)
    if (toml.hasErrors()) {
        val first = toml.errors().first()
        structureFail("$file: TOML syntax error: ${first.message} (${first.position()}).")
    }
    val allowedTop = SECTIONS.keys + "rules"
    for (key in toml.keySet()) {
        if (key !in allowedTop) {
            structureFail("$file: unknown top-level key '$key'; allowed: ${allowedTop.joinToString { "'$it'" }}.")
        }
    }

    fun table(name: String, parent: TomlTable = toml, label: String = name): TomlTable {
        val raw = parent.get(name) ?: structureFail("$file: missing section [$label].")
        return raw as? TomlTable ?: structureFail("$file: [$label] must be a table.")
    }

    fun checkKeys(table: TomlTable, label: String, allowed: Set<String>, required: Set<String> = allowed) {
        for (key in table.keySet()) {
            if (key !in allowed) structureFail("$file [$label]: unknown key '$key'; allowed: ${allowed.joinToString { "'$it'" }}.")
        }
        for (key in required) {
            if (table.get(key) == null) structureFail("$file [$label]: missing key '$key'.")
        }
    }

    fun strings(table: TomlTable, label: String, key: String): List<String> {
        val array = table.get(key) as? TomlArray ?: structureFail("$file [$label]: '$key' must be an array of strings.")
        return (0 until array.size()).map { i ->
            val value = array.get(i) as? String ?: structureFail("$file [$label]: '$key[$i]' must be a string.")
            if (value.isBlank()) structureFail("$file [$label]: '$key[$i]' must not be blank.")
            value
        }
    }

    /** Checks syntax and existence of one path / pattern. [wildcard] false means only an exact project path is accepted. */
    fun check(label: String, key: String, value: String, wildcard: Boolean) {
        val where = "$file [$label] $key = '$value'"
        if (value != "**" && !value.startsWith(":")) structureFail("$where: a project path starts with ':' (or is '**').")
        val segments = value.split(':').drop(if (value.startsWith(":")) 1 else 0)
        if (segments.any { it.isEmpty() }) structureFail("$where: empty path segment.")
        for (segment in segments) {
            if (segment.contains('*') && segment != "*" && segment != "**") {
                structureFail("$where: segment '$segment' is invalid; a wildcard segment must be exactly '*' or '**'.")
            }
        }
        if (hasWildcard(value)) {
            if (!wildcard) structureFail("$where: wildcards are not allowed here, use an exact project path.")
            if (projects.none { matches(value, it) }) structureFail("$where: the pattern matches no project in settings.gradle.kts.")
        } else if (value !in projects) {
            structureFail("$where: no such project in settings.gradle.kts (typo?).")
        }
    }

    fun paths(table: TomlTable, label: String, key: String, wildcard: Boolean): List<String> =
        strings(table, label, key).onEach { check(label, key, it, wildcard) }

    val library = table("library").also { checkKeys(it, "library", SECTIONS.getValue("library")) }
    val feature = table("feature").also { checkKeys(it, "feature", SECTIONS.getValue("feature")) }
    val featureApi = table("api", feature, "feature.api").also { checkKeys(it, "feature.api", setOf("api")) }
    val featureImpl = table("impl", feature, "feature.impl").also {
        checkKeys(it, "feature.impl", setOf("implementation", "testFixtures"))
    }
    val app = table("app").also { checkKeys(it, "app", SECTIONS.getValue("app")) }
    val kover = table("kover").also { checkKeys(it, "kover", SECTIONS.getValue("kover")) }

    val debugTool = app.get("debugTool") as? String ?: structureFail("$file [app]: 'debugTool' must be a string.")
    check("app", "debugTool", debugTool, wildcard = false)

    val minLine = kover.get("minLineCoverage") as? Long
        ?: structureFail("$file [kover]: 'minLineCoverage' must be an integer.")
    if (minLine !in 0..100) structureFail("$file [kover]: 'minLineCoverage' = $minLine is out of range 0..100.")

    val rules = toml.get("rules")?.let { raw ->
        val array = raw as? TomlArray ?: structureFail("$file: 'rules' must be an array of tables ([[rules]]).")
        (0 until array.size()).map { i ->
            val label = "rules #${i + 1}"
            val rule = array.get(i) as? TomlTable ?: structureFail("$file: rules[$i] must be a table.")
            checkKeys(rule, label, RULE_KEYS, required = setOf("from", "to", "reason"))
            val reason = rule.get("reason") as? String ?: structureFail("$file [$label]: 'reason' must be a string.")
            if (reason.isBlank()) structureFail("$file [$label]: 'reason' must not be blank.")
            ArchitectureRule(
                from = paths(rule, label, "from", wildcard = true),
                except = if (rule.get("except") == null) emptyList() else paths(rule, label, "except", wildcard = true),
                to = paths(rule, label, "to", wildcard = true),
                reason = reason,
            )
        }
    }.orEmpty()

    return ModuleStructure(
        libraryTestImplementation = paths(library, "library", "testImplementation", wildcard = false),
        libraryExcludeAutoDependencies = paths(library, "library", "excludeAutoDependencies", wildcard = true),
        featureApiApi = paths(featureApi, "feature.api", "api", wildcard = false),
        featureImplImplementation = paths(featureImpl, "feature.impl", "implementation", wildcard = false),
        featureImplTestFixtures = paths(featureImpl, "feature.impl", "testFixtures", wildcard = false),
        appDebugTool = debugTool,
        koverMinLineCoverage = minLine.toInt(),
        koverModules = paths(kover, "kover", "modules", wildcard = true),
        rules = rules,
    )
}

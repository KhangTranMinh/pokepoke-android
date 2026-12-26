package com.khangtm.pokepoke.buildlogic.structure

import org.gradle.api.Project

internal const val STRUCTURE_FILE = "configs/build/structure.toml"

internal data class ModuleStructure(
    val libraryTestImplementation: List<String>,
    val libraryExcludeAutoDependencies: List<String>,
    val featureApiApi: List<String>,
    val featureImplImplementation: List<String>,
    val featureImplTestFixtures: List<String>,
    val appDebugTool: String,
    val koverMinLineCoverage: Int,
    val koverModules: List<String>,
    val rules: List<ArchitectureRule>,
) {
    /** Whether `pokepoke.android.library` adds [libraryTestImplementation] to the module at [path]. */
    fun receivesLibraryAutoDependencies(path: String): Boolean =
        libraryExcludeAutoDependencies.none { matches(it, path) }

    /** Whether the module at [path] must reach [koverMinLineCoverage] (Kover verify rule). */
    fun requiresCoverageThreshold(path: String): Boolean = koverModules.any { matches(it, path) }
}

private const val STRUCTURE_EXTRA_KEY = "pokepoke.moduleStructure"

/**
 * The structure of the whole build, parsed once and shared by every module.
 *
 * Gradle lifecycle: this runs in phase 2 (configuration), the first time any convention plugin is applied to
 * any module. By then settings are evaluated, so every project already exists and `allprojects` gives the full
 * project list needed to validate the file. The file is read via `providers.fileContents` from the root project,
 * so it is a configuration cache input: editing it invalidates the cache. The parsed result is cached on the root
 * project, so later modules do not parse again. An invalid file fails the build at this point (every Gradle command
 * that configures a module), because a wrong structure makes every module wrong.
 */
internal fun Project.moduleStructure(): ModuleStructure = synchronized(rootProject) {
    val extra = rootProject.extensions.extraProperties
    if (extra.has(STRUCTURE_EXTRA_KEY)) return@synchronized extra.get(STRUCTURE_EXTRA_KEY) as ModuleStructure
    val text = providers.fileContents(rootProject.layout.projectDirectory.file(STRUCTURE_FILE)).asText.get()
    val projects = rootProject.allprojects.map { it.path }.filter { it != rootProject.path }.toSet()
    val structure = try {
        parseModuleStructure(text, projects)
    } catch (e: ModuleStructureException) {
        throw org.gradle.api.GradleException(e.message ?: "Invalid $STRUCTURE_FILE", e)
    }
    extra.set(STRUCTURE_EXTRA_KEY, structure)
    structure
}

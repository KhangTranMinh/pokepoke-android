package com.khangtm.pokepoke.buildlogic.verify

import com.khangtm.pokepoke.buildlogic.structure.moduleStructure
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.component.ProjectComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Cheap check, nothing to cache")
abstract class VerifyReleaseHasNoDebugToolTask : DefaultTask() {
    @get:Input
    abstract val releaseProjectPaths: SetProperty<String>

    /** `[app].debugTool` of configs/build/structure.toml. */
    @get:Input
    abstract val debugToolPath: Property<String>

    @TaskAction
    fun verify() {
        val debugTool = debugToolPath.get()
        if (debugTool in releaseProjectPaths.get()) {
            throw GradleException(
                "A prod variant (prodDebug / prodRelease) runtime classpath contains $debugTool. " +
                    "Declare it with devImplementation / qaImplementation / stgImplementation only (docs/design/build.md §4a, §5).",
            )
        }
    }
}

/** Registers `verifyReleaseHasNoDebugTool` for the application module. */
internal fun Project.registerVerifyReleaseHasNoDebugTool() {
    val debugTool = moduleStructure().appDebugTool
    val verify = tasks.register<VerifyReleaseHasNoDebugToolTask>("verifyReleaseHasNoDebugTool") {
        group = "verification"
        description = "Fails when the debug tool module ($debugTool) is on the prodDebug or prodRelease runtime classpath."
        debugToolPath.set(debugTool)
    }
    afterEvaluate {
        // The prod flavor never has :debugtool (dev / qa / stg have it on purpose), in either build type.
        fun root(name: String) = configurations.getByName(name).incoming.resolutionResult.rootComponent
        val paths = root("prodDebugRuntimeClasspath").zip(root("prodReleaseRuntimeClasspath")) { debug, release ->
            collectProjectPaths(debug) + collectProjectPaths(release)
        }
        verify.configure { releaseProjectPaths.set(paths) }
    }
    val prodTasks = setOf("check", "assembleProdDebug", "assembleProdRelease", "bundleProdDebug", "bundleProdRelease")
    tasks.matching { it.name in prodTasks }.configureEach { dependsOn(verify) }
}

private fun collectProjectPaths(root: ResolvedComponentResult): Set<String> {
    val visited = mutableSetOf<ResolvedComponentResult>()
    val paths = mutableSetOf<String>()
    val queue = ArrayDeque<ResolvedComponentResult>().apply { add(root) }
    while (queue.isNotEmpty()) {
        val component = queue.removeFirst()
        if (!visited.add(component)) continue
        (component.id as? ProjectComponentIdentifier)?.let { paths += it.projectPath }
        component.dependencies.filterIsInstance<ResolvedDependencyResult>().forEach { queue.add(it.selected) }
    }
    return paths
}

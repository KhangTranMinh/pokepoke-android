package com.khangtm.pokepoke.buildlogic.verify

import com.khangtm.pokepoke.buildlogic.structure.ArchitectureRule
import com.khangtm.pokepoke.buildlogic.structure.ModuleDependencyRules
import com.khangtm.pokepoke.buildlogic.structure.moduleStructure
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Cheap check, nothing to cache")
abstract class VerifyModuleDependenciesTask : DefaultTask() {
    @get:Input
    abstract val modulePath: Property<String>

    @get:Input
    abstract val declaredProjectDependencies: ListProperty<String>

    /** `[[rules]]` of configs/build/structure.toml. */
    @get:Input
    abstract val rules: ListProperty<ArchitectureRule>

    @TaskAction
    fun verify() {
        val violations = ModuleDependencyRules.violations(rules.get(), modulePath.get(), declaredProjectDependencies.get())
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Architecture violation(s):\n" + violations.joinToString("\n") { " - $it" } +
                    "\nSee docs/design/build.md §5.",
            )
        }
    }
}

/** Registers `verifyModuleDependencies` and hooks it into `preBuild` and `check`. */
internal fun Project.registerVerifyModuleDependencies() {
    val projectPath = path // not `path` inside the lambda below: there it is the task's path
    val structure = moduleStructure()
    val verify = tasks.register<VerifyModuleDependenciesTask>("verifyModuleDependencies") {
        group = "verification"
        description = "Fails when the module breaks the architecture dependency rules."
        modulePath.set(projectPath)
        rules.set(structure.rules)
    }
    afterEvaluate {
        // Collected eagerly into plain strings so the task stays configuration-cache friendly.
        val declared = configurations
            .flatMap { configuration -> configuration.dependencies.withType(ProjectDependency::class.java) }
            .map { it.path }
            .distinct()
        verify.configure { declaredProjectDependencies.set(declared) }
    }
    tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(verify) }
    tasks.matching { it.name == "check" }.configureEach { dependsOn(verify) }
}

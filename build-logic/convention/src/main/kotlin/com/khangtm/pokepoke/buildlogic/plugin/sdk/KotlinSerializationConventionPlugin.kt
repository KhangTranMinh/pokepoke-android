package com.khangtm.pokepoke.buildlogic.plugin.sdk

import com.khangtm.pokepoke.buildlogic.catalog.addDep
import org.gradle.api.Plugin
import org.gradle.api.Project

class KotlinSerializationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        addDep("implementation", "kotlinx-serialization-json")
    }
}

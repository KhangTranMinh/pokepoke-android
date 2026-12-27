package com.khangtm.pokepoke.buildlogic.plugin.jvm

import com.khangtm.pokepoke.buildlogic.android.configureJvmToolchain
import com.khangtm.pokepoke.buildlogic.android.configureUnitTestTasks
import com.khangtm.pokepoke.buildlogic.catalog.addDep
import com.khangtm.pokepoke.buildlogic.verify.registerVerifyModuleDependencies
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.withType

class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        pluginManager.apply("java-test-fixtures")
        pluginManager.apply("pokepoke.kover")

        configureJvmToolchain()
        registerVerifyModuleDependencies()
        configureUnitTestTasks()
        tasks.withType<Test>().configureEach { failOnNoDiscoveredTests.set(false) }

        addDep("testImplementation", "junit")
        addDep("testImplementation", "kotlinx-coroutines-test")
        addDep("testImplementation", "turbine")
        addDep("testImplementation", "mockk")
    }
}

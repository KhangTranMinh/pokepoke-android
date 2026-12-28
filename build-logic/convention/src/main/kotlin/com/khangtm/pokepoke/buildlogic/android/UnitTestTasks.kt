package com.khangtm.pokepoke.buildlogic.android

import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.withType

/**
 * Unit tests run on IPv4 only, so `localhost` of a `MockWebServer` is 127.0.0.1 and nothing else. The mock server listens
 * on 127.0.0.1; another process (an emulator, for one) may hold the same port on [::1], and OkHttp tries that address
 * first, so the test would talk to it and hang (docs/decisions.md T71).
 */
internal fun Project.configureUnitTestTasks() {
    tasks.withType<Test>().configureEach { systemProperty("java.net.preferIPv4Stack", "true") }
}

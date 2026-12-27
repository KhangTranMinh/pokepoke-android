plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.feature.appearance.impl"
}

dependencies {
    implementation(projects.feature.appearance.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.featureflag.api)
    implementation(projects.feature.main.api)
    implementation(projects.feature.me.api)
    implementation(projects.feature.payment.api)
    implementation(projects.business.pokemon.api)
    implementation(projects.core.network)
    implementation(projects.core.storage.api)
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(testFixtures(projects.business.pokemon.api))
    testImplementation(testFixtures(projects.core.navigation))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

// Robolectric native rendering degrades inside one test JVM and later screenshots come out blank (decisions.md T21).
tasks.withType<Test>().configureEach { forkEvery = 1 }

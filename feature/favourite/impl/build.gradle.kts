plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.room)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.feature.favourite.impl"
}

dependencies {
    implementation(projects.feature.favourite.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.business.pokemon.api)
    implementation(projects.feature.details.api)
    implementation(projects.feature.auth.api)
    implementation(projects.core.deeplink)
    implementation(projects.core.network)
    implementation(projects.core.connectivity)
    testImplementation(testFixtures(projects.business.pokemon.api))
    testImplementation(testFixtures(projects.feature.favourite.api))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.core.connectivity))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

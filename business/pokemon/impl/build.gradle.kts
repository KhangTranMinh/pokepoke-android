plugins {
    alias(pokepoke.plugins.pokepoke.android.library)
    alias(pokepoke.plugins.pokepoke.hilt)
    alias(pokepoke.plugins.pokepoke.room)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.business.pokemon.impl"
}

dependencies {
    api(projects.business.pokemon.api)
    implementation(projects.core.commonKotlin)
    implementation(projects.core.network)
    implementation(projects.core.connectivity)
    implementation(pokepoke.kotlinx.coroutines.core)

    testImplementation(testFixtures(projects.business.pokemon.api))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.core.connectivity))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
    alias(pokepoke.plugins.pokepoke.room)
}

android {
    namespace = "com.khangtm.pokepoke.feature.analytics.impl"
}

dependencies {
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.featureflag.api)
    implementation(projects.feature.main.api)
    implementation(projects.core.network)
    implementation(projects.core.storage.api)
    implementation(pokepoke.androidx.lifecycle.process)
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

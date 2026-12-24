plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.feature.appupdate.impl"
}

dependencies {
    implementation(projects.core.network)
    implementation(projects.core.storage.api)
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

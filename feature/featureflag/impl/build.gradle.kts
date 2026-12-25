plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.feature.featureflag.impl"
}

dependencies {
    implementation(projects.feature.featureflag.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.home.api)
    implementation(projects.feature.main.api)
    implementation(projects.core.network)
    implementation(projects.core.storage.api)
    implementation(pokepoke.androidx.lifecycle.process)
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.core.commonKotlin))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

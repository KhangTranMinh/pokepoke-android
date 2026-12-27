plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.feature.pushnotification.impl"
}

dependencies {
    implementation(projects.feature.pushnotification.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.heartbeat.api)
    implementation(projects.core.network)
    implementation(projects.feature.main.api)
    implementation(projects.business.pokemon.api)
    implementation(projects.core.storage.api)
    implementation(projects.core.deeplink)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.coil.compose)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    testImplementation(testFixtures(projects.core.commonKotlin))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

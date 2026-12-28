plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
}

android {
    namespace = "com.khangtm.pokepoke.feature.home.impl"
}

dependencies {
    implementation(projects.feature.home.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.details.api)
    implementation(projects.business.pokemon.api)
    implementation(projects.core.deeplink)
    implementation(libs.androidx.activity.compose)
    testImplementation(testFixtures(projects.business.pokemon.api))
}

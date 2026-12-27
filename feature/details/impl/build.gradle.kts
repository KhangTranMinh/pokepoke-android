plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
}

android {
    namespace = "com.khangtm.pokepoke.feature.details.impl"
}

dependencies {
    implementation(projects.feature.details.api)
    implementation(projects.feature.favourite.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.home.api)
    implementation(projects.business.pokemon.api)
    implementation(projects.core.deeplink)
    testImplementation(testFixtures(projects.business.pokemon.api))
    testImplementation(testFixtures(projects.feature.favourite.api))
}

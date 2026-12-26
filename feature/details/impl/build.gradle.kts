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
    implementation(projects.business.domain)
    implementation(projects.core.deeplink)
    testImplementation(testFixtures(projects.business.domain))
    testImplementation(testFixtures(projects.feature.favourite.api))
}

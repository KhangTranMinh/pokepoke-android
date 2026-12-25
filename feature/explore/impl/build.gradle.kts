plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
}

android {
    namespace = "com.khangtm.pokepoke.feature.explore.impl"
}

dependencies {
    implementation(projects.feature.explore.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.featureflag.api)
    implementation(projects.feature.home.api)
    implementation(projects.core.deeplink)
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(testFixtures(projects.core.commonKotlin))
}

// Robolectric native rendering degrades inside one test JVM and later screenshots come out blank (decisions.md T21).
tasks.withType<Test>().configureEach { forkEvery = 1 }

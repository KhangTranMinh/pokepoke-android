plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
}

android {
    namespace = "com.khangtm.pokepoke.feature.crossplatform.impl"
}

dependencies {
    implementation(projects.feature.appearance.api)
    implementation(projects.feature.crossplatform.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.credit.api)
    implementation(projects.feature.explore.api)
    implementation(projects.feature.home.api)
    implementation(projects.feature.shop.api)
    implementation(projects.core.deeplink)
    implementation(projects.core.network)
    // The Compose Multiplatform page, from the file repository libs-repo/ (libs-repo/README.md).
    implementation(libs.pokepoke.rewards)
    // The Flutter page of the card collection, from the same repository; its engine comes from download.flutter.io.
    implementation(libs.pokepoke.collection)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.runtime.retain)
    testImplementation(libs.coil.compose)
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

// Robolectric native rendering degrades inside one test JVM and later screenshots come out blank (decisions.md T21).
tasks.withType<Test>().configureEach { forkEvery = 1 }

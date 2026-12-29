plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.feature.payment.impl"
}

dependencies {
    implementation(projects.feature.payment.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.credit.api)
    implementation(projects.feature.featureflag.api)
    implementation(projects.feature.main.api)
    implementation(projects.feature.me.api)
    implementation(projects.feature.onboarding.api)
    implementation(projects.core.deeplink)
    implementation(projects.core.network)
    implementation(projects.core.storage.api)
    // The payment page opens in a Custom Tab, never in a WebView (backend docs/api.md §19.2).
    implementation(libs.androidx.browser)
    testImplementation(testFixtures(projects.core.commonKotlin))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.core.storage.api))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

// Robolectric native rendering degrades inside one test JVM and later screenshots come out blank (decisions.md T21).
tasks.withType<Test>().configureEach { forkEvery = 1 }

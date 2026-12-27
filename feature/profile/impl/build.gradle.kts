plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
}

android {
    namespace = "com.khangtm.pokepoke.feature.profile.impl"
}

dependencies {
    implementation(projects.feature.profile.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.appearance.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.credit.api)
    implementation(projects.feature.inapp.api)
    implementation(projects.feature.payment.api)
    implementation(projects.core.deeplink)
    implementation(libs.androidx.appcompat)
    testImplementation(testFixtures(projects.feature.auth.api))
}

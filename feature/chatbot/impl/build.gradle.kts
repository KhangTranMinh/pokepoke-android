plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.impl)
    alias(pokepoke.plugins.pokepoke.kotlin.serialization)
}

android {
    namespace = "com.khangtm.pokepoke.feature.chatbot.impl"
}

dependencies {
    implementation(projects.feature.chatbot.api)
    implementation(projects.business.pokemon.api)
    implementation(projects.feature.details.api)
    implementation(projects.feature.analytics.api)
    implementation(projects.feature.auth.api)
    implementation(projects.feature.credit.api)
    implementation(projects.feature.featureflag.api)
    implementation(projects.feature.home.api)
    implementation(projects.feature.main.api)
    implementation(projects.feature.quiz.api)
    implementation(projects.core.deeplink)
    implementation(projects.core.network)
    testImplementation(testFixtures(projects.core.commonKotlin))
    testImplementation(testFixtures(projects.core.network))
    testImplementation(testFixtures(projects.feature.auth.api))
    testImplementation(coreLibs.okhttp.mockwebserver)
}

// Robolectric native rendering degrades inside one test JVM and later screenshots come out blank (decisions.md T21).
tasks.withType<Test>().configureEach { forkEvery = 1 }

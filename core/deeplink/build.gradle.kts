plugins {
    alias(pokepoke.plugins.pokepoke.android.library)
}

android {
    namespace = "com.khangtm.pokepoke.core.deeplink"
    testFixtures.enable = true
}

dependencies {
    // NavRequest is part of the DeepLinkHandler signature.
    api(projects.core.navigation)

    testImplementation(testFixtures(projects.core.navigation))
}

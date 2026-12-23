plugins {
    alias(pokepoke.plugins.pokepoke.android.library)
    alias(pokepoke.plugins.pokepoke.hilt)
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

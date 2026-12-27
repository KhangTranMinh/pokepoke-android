plugins {
    alias(pokepoke.plugins.pokepoke.android.library)
}

android {
    namespace = "com.khangtm.pokepoke.core.connectivity"
    testFixtures.enable = true
}

dependencies {
    api(pokepoke.kotlinx.coroutines.core)
    implementation(pokepoke.kotlinx.coroutines.android)
}

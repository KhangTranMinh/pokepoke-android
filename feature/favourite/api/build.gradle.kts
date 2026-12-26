plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.api)
}

android {
    namespace = "com.khangtm.pokepoke.feature.favourite.api"
}

dependencies {
    testFixturesApi(pokepoke.kotlinx.coroutines.core)
}

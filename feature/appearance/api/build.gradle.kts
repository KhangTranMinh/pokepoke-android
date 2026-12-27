plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.api)
}

android {
    namespace = "com.khangtm.pokepoke.feature.appearance.api"
}

dependencies {
    api(projects.feature.featureflag.api)
}

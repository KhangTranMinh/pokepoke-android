plugins {
    alias(pokepoke.plugins.pokepoke.android.library)
    alias(pokepoke.plugins.pokepoke.android.compose)
}

android {
    namespace = "com.khangtm.pokepoke.ui.state"
}

dependencies {
    api(projects.core.commonKotlin)
    implementation(projects.ui.translation)
}

plugins {
    alias(pokepoke.plugins.pokepoke.android.library)
}

android {
    namespace = "com.khangtm.pokepoke.core.common.android"
}

dependencies {
    implementation(projects.core.commonKotlin)
    implementation(pokepoke.kotlinx.coroutines.android)
}

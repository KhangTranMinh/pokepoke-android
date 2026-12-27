plugins {
    alias(pokepoke.plugins.pokepoke.android.library)
    alias(pokepoke.plugins.pokepoke.android.compose)
}

android {
    namespace = "com.khangtm.pokepoke.ui.designsystem"
}

dependencies {
    api(projects.ui.state)
    implementation(projects.ui.translation)
    implementation(libs.coil.compose)
}

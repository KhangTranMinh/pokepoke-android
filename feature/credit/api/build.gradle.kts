plugins {
    alias(pokepoke.plugins.pokepoke.android.feature.api)
    // Compiler plugin only: CreditTopUp.content is @Composable.
    alias(pokepoke.plugins.kotlin.compose)
}

android {
    namespace = "com.khangtm.pokepoke.feature.credit.api"
}

dependencies {
    api(projects.feature.featureflag.api)
    api(platform(pokepoke.androidx.compose.bom))
    api(pokepoke.androidx.compose.ui)
}

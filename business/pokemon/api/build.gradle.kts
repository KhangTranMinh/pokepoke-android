plugins {
    alias(pokepoke.plugins.pokepoke.jvm.library)
}

dependencies {
    api(projects.core.commonKotlin)
    api(pokepoke.kotlinx.coroutines.core)

    testFixturesApi(pokepoke.junit)
    testFixturesApi(pokepoke.kotlinx.coroutines.test)
}

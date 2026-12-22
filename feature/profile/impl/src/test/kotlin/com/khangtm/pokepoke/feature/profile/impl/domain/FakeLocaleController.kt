package com.khangtm.pokepoke.feature.profile.impl.domain

internal class FakeLocaleController(var language: AppLanguage = AppLanguage.SYSTEM) : AppLocaleController {
    override fun current() = language
    override fun set(language: AppLanguage) {
        this.language = language
    }
}

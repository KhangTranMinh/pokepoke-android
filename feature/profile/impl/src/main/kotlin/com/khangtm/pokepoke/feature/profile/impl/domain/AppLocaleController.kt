package com.khangtm.pokepoke.feature.profile.impl.domain

import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage

/** Reads and changes the per-app language. The real one wraps `AppCompatDelegate`; tests use a fake. */
internal interface AppLocaleController {
    fun current(): AppLanguage
    fun set(language: AppLanguage)
}

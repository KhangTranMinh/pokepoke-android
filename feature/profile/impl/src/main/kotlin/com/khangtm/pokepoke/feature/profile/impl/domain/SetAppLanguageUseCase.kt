package com.khangtm.pokepoke.feature.profile.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import javax.inject.Inject

internal fun interface SetAppLanguageUseCase {
    operator fun invoke(language: AppLanguage): AppResult<Unit>
}

// The controller does not throw (layers.md section 1), so this always succeeds.
internal class SetAppLanguageUseCaseImpl @Inject constructor(
    private val controller: AppLocaleController,
) : SetAppLanguageUseCase {
    override fun invoke(language: AppLanguage): AppResult<Unit> {
        controller.set(language)
        return AppResult.Success(Unit)
    }
}

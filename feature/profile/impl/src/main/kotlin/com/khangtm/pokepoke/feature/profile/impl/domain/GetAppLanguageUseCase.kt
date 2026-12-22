package com.khangtm.pokepoke.feature.profile.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import javax.inject.Inject

internal fun interface GetAppLanguageUseCase {
    operator fun invoke(): AppResult<AppLanguage>
}

// The controller does not throw (layers.md section 1), so this always succeeds.
internal class GetAppLanguageUseCaseImpl @Inject constructor(
    private val controller: AppLocaleController,
) : GetAppLanguageUseCase {
    override fun invoke(): AppResult<AppLanguage> = AppResult.Success(controller.current())
}

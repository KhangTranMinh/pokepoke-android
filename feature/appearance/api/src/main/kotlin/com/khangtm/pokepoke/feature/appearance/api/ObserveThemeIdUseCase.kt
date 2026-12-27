package com.khangtm.pokepoke.feature.appearance.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/**
 * The `themeId` to draw now: the effective one of the saved copy of the signed-in user. Null (the default theme) when
 * signed out, when the `appearance` flag is off and when nothing is saved.
 */
fun interface ObserveThemeIdUseCase {
    operator fun invoke(): Flow<AppResult<String?>>
}

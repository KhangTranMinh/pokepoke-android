package com.khangtm.pokepoke.feature.appearance.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.appearance.api.Appearance
import com.khangtm.pokepoke.feature.appearance.api.AppearanceSelection
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceDetails
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveThemeIdUseCaseTest {

    private val saved = MutableStateFlow<AppearanceDetails?>(null)
    private val flag = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(true))
    private val observeThemeId = ObserveThemeIdUseCaseImpl(
        observeDetails = { kotlinx.coroutines.flow.flow { saved.collect { emit(AppResult.Success(it)) } } },
        observeFeatureEnabled = ObserveFeatureEnabledUseCase { flag },
    )

    private suspend fun now() = (observeThemeId().first() as AppResult.Success).value

    private fun details(selected: String?, effective: String?) = AppearanceDetails(
        Appearance(
            AppearanceSelection(null, null, selected, null),
            AppearanceSelection(null, null, effective, null),
            avatarImageUrl = null,
        ),
        frames = emptyList(),
    )

    @Test
    fun `the effective theme is drawn, not the picked one`() = runTest {
        saved.value = details(selected = "dragon", effective = "water")
        assertEquals("water", now())

        saved.value = details(selected = "dragon", effective = null)
        assertEquals(null, now())
    }

    @Test
    fun `without a saved copy, as after a sign-out, and with the flag off it is the default`() = runTest {
        saved.value = details("water", "water")
        flag.value = AppResult.Success(false)
        assertEquals(null, now())

        flag.value = AppResult.Success(true)
        saved.value = null
        assertEquals(null, now())
    }
}

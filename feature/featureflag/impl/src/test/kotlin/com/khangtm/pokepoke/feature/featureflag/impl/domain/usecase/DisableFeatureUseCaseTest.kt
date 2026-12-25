package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test


class DisableFeatureUseCaseTest {

    private val repository = FakeFeatureFlagRepository()

    @Test
    fun `passes the feature, or null for an unknown one`() = runTest {
        val disable = DisableFeatureUseCaseImpl(repository)

        assertEquals(AppResult.Success(Unit), disable(AppFeature.QUIZ))
        disable(null)

        assertEquals(listOf(AppFeature.QUIZ, null), repository.disabled)
    }
}

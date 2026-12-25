package com.khangtm.pokepoke.feature.explore.impl.domain.usecase

import app.cash.turbine.test
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.explore.impl.FakeFlags
import com.khangtm.pokepoke.feature.explore.impl.UngatedKey
import com.khangtm.pokepoke.feature.explore.impl.fakeCard
import com.khangtm.pokepoke.feature.explore.impl.quizCard
import com.khangtm.pokepoke.feature.explore.impl.rewardsCard
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveExploreCardsUseCaseTest {

    @Test
    fun `no contributed card gives an empty list at once`() = runTest {
        val observe = ObserveExploreCardsUseCaseImpl(emptySet(), FakeFlags().observe)

        assertEquals(AppResult.Success(emptyList<Any>()), observe().first())
    }

    @Test
    fun `cards follow the flag of their target and come in order`() = runTest {
        val flags = FakeFlags()
        val observe = ObserveExploreCardsUseCaseImpl(setOf(rewardsCard, quizCard), flags.observe)

        observe().test {
            assertEquals(AppResult.Success(emptyList<Any>()), awaitItem())
            flags.enabled.value = setOf(AppFeature.REWARDS)
            assertEquals(AppResult.Success(listOf(rewardsCard)), awaitItem())
            flags.enabled.value = setOf(AppFeature.REWARDS, AppFeature.QUIZ)
            assertEquals(AppResult.Success(listOf(quizCard, rewardsCard)), awaitItem())
        }
    }

    @Test
    fun `a card whose target is behind no flag is always shown`() = runTest {
        val card = fakeCard("open", 1, UngatedKey)
        val observe = ObserveExploreCardsUseCaseImpl(setOf(card, quizCard), FakeFlags().observe)

        assertEquals(AppResult.Success(listOf(card)), observe().first())
    }

    @Test
    fun `an unreadable flag counts as off`() = runTest {
        val failing = ObserveFeatureEnabledUseCase { flowOf(AppResult.Failure(AppError.Unknown())) }
        val observe = ObserveExploreCardsUseCaseImpl(setOf(quizCard), failing)

        assertEquals(AppResult.Success(emptyList<Any>()), observe().first())
    }
}

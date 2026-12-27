package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test


@OptIn(ExperimentalCoroutinesApi::class)
class CheckFeatureAccessUseCaseTest {

    private val repository = FakeFeatureFlagRepository()
    private val auth = FakeAuthSession()
    private val check = CheckFeatureAccessUseCaseImpl(repository, auth.observeAuthState, ObserveFeatureEnabledUseCaseImpl(repository))

    private val quiz = setOf(setOf(AppFeature.QUIZ))

    private fun signIn() {
        auth.state.value = AppResult.Success(loggedIn("u1"))
    }

    @Test
    fun `signed out decides with the saved copy without loading`() = runTest {
        repository.saved.value = mapOf(AppFeature.QUIZ to true)

        assertEquals(AppResult.Success(true), check(quiz))
        assertEquals(emptyList<String?>(), repository.refreshedFor)
    }

    @Test
    fun `every feature must be on`() = runTest {
        repository.saved.value = mapOf(AppFeature.QUIZ to true)

        assertEquals(AppResult.Success(false), check(setOf(setOf(AppFeature.QUIZ), setOf(AppFeature.REWARDS))))
        // One gate with two flags, as the Credit page has: either is enough.
        assertEquals(AppResult.Success(true), check(setOf(setOf(AppFeature.REWARDS, AppFeature.QUIZ))))
    }

    @Test
    fun `right after sign in it waits for the load of that user`() = runTest {
        signIn()
        val answer = repository.holdRefresh()

        val result = async { check(quiz) }
        runCurrent()
        assertFalse(result.isCompleted)
        repository.saved.value = mapOf(AppFeature.QUIZ to true)
        answer.complete(DataResult.Success(Unit))

        assertEquals(AppResult.Success(true), result.await())
        assertEquals(listOf<String?>("u1"), repository.refreshedFor)
    }

    @Test
    fun `it waits at most 3 seconds, then uses the saved copy`() = runTest {
        signIn()
        repository.saved.value = mapOf(AppFeature.QUIZ to true)
        repository.holdRefresh()

        val result = async { check(quiz) }
        advanceTimeBy(FEATURE_WAIT_MILLIS - 1)
        assertFalse(result.isCompleted)

        assertEquals(AppResult.Success(true), result.await())
        assertEquals(FEATURE_WAIT_MILLIS, currentTime)
    }

    @Test
    fun `no network uses the saved copy`() = runTest {
        signIn()
        repository.saved.value = mapOf(AppFeature.QUIZ to true)
        repository.onRefresh = { DataResult.Failure(DataError.Network.NoConnection) }

        assertEquals(AppResult.Success(true), check(quiz))
    }

    @Test
    fun `no wait once a load of this user has finished`() = runTest {
        signIn()
        repository.finishedUserId = "u1"

        check(quiz)

        assertEquals(emptyList<String?>(), repository.refreshedFor)
    }

    @Test
    fun `after a failed load of this user it decides at once, without loading again`() = runTest {
        signIn()
        repository.saved.value = mapOf(AppFeature.QUIZ to true)
        repository.onRefresh = { DataResult.Failure(DataError.Network.NoConnection) }
        check(quiz)
        repository.holdRefresh()

        assertEquals(AppResult.Success(true), check(quiz))

        assertEquals(listOf<String?>("u1"), repository.refreshedFor)
        assertEquals(0, currentTime)
    }

    @Test
    fun `after a switch of user it waits again`() = runTest {
        signIn()
        check(quiz)
        auth.state.value = AppResult.Success(loggedIn("u2"))
        val answer = repository.holdRefresh()

        val result = async { check(quiz) }
        runCurrent()
        assertFalse(result.isCompleted)
        answer.complete(DataResult.Success(Unit))
        result.await()

        assertEquals(listOf<String?>("u1", "u2"), repository.refreshedFor)
    }
}

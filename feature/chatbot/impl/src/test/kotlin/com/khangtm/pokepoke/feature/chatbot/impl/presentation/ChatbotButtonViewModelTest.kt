package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import androidx.compose.runtime.snapshots.Snapshot
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatbotButtonViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val flag = MutableStateFlow<AppResult<Boolean>>(AppResult.Success(true))
    private val navigator = FakeNavigator(listOf(HomeNavKey))

    private fun TestScope.viewModel(): ChatbotButtonViewModel {
        val vm = ChatbotButtonViewModel(
            ObserveFeatureEnabledUseCase {
                assertEquals(AppFeature.CHATBOT, it)
                flag
            },
            navigator,
        )
        runCurrent()
        return vm
    }

    private fun TestScope.settle() {
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    @Test
    fun `follows the flag and whether a tab itself is on top`() = runTest {
        val vm = viewModel()
        assertEquals(ChatbotButtonUiState(isEnabled = true, isAtTabRoot = true), vm.uiState.value)

        navigator.execute(NavRequest.Push(QuizNavKey))
        settle()
        assertEquals(false, vm.uiState.value.isAtTabRoot)

        flag.value = AppResult.Success(false)
        runCurrent()
        assertEquals(false, vm.uiState.value.isEnabled)
    }

    @Test
    fun `opens the chatbot once for two taps and again after coming back`() = runTest {
        val vm = viewModel()

        vm.open()
        vm.open()
        settle()
        assertEquals(listOf<NavRequest>(NavRequest.Push(ChatbotNavKey)), navigator.requests)

        navigator.goBack()
        settle()
        vm.open()

        assertEquals(2, navigator.requests.size)
    }
}

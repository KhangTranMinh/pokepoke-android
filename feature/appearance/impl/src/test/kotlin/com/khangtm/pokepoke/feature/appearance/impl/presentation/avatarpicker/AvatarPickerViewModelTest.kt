package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.usecase.LoadPokemonPageUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.ObservePokemonListUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.PageResult
import com.khangtm.pokepoke.business.domain.pokemon.usecase.SearchOutcome
import com.khangtm.pokepoke.business.domain.pokemon.usecase.SearchPokemonUseCase
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.ui.common.LoadMoreState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AvatarPickerViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val all = (1..4).map { PokemonSummary(it, "p$it", "", "") }
    private var pageFailure: AppError? = null

    @Before
    fun setMain() = Dispatchers.setMain(dispatcher)

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel() = AvatarPickerViewModel(
        observePokemonList = ObservePokemonListUseCase { limit -> flowOf(AppResult.Success(all.take(limit))) },
        loadPokemonPage = LoadPokemonPageUseCase { offset ->
            pageFailure?.let { AppResult.Failure(it) }
                ?: AppResult.Success(PageResult(offset + 2, isOffline = false, endReached = offset > 0))
        },
        searchPokemon = SearchPokemonUseCase { query ->
            AppResult.Success(
                if (query == "p3") SearchOutcome.Found(listOf(all[2]), isOffline = false) else SearchOutcome.NotFound,
            )
        },
    )

    private fun AvatarPickerViewModel.ids() = (uiState.value.content as PickerContent.Items).items.map { it.id }

    @Test
    fun `pages are added at the end, and a search covers them until cleared`() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(listOf(1, 2), vm.ids())

        vm.onAction(AvatarPickerUiAction.ReachEnd)
        advanceUntilIdle()
        assertEquals(listOf(1, 2, 3, 4), vm.ids())
        assertEquals(LoadMoreState.EndReached, vm.uiState.value.loadMore)

        vm.onAction(AvatarPickerUiAction.QueryChanged("p3"))
        vm.onAction(AvatarPickerUiAction.SubmitSearch)
        advanceUntilIdle()
        assertEquals(listOf(3), vm.ids())

        vm.onAction(AvatarPickerUiAction.QueryChanged("zzz"))
        vm.onAction(AvatarPickerUiAction.SubmitSearch)
        advanceUntilIdle()
        assertEquals(PickerContent.NotFound, vm.uiState.value.content)

        vm.onAction(AvatarPickerUiAction.ClearSearch)
        assertEquals(listOf(1, 2, 3, 4), vm.ids())
    }

    @Test
    fun `a first page that fails can be retried`() = runTest(dispatcher) {
        pageFailure = AppError.NoConnection
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(PickerContent.Error(AppError.NoConnection), vm.uiState.value.content)

        pageFailure = null
        vm.onAction(AvatarPickerUiAction.Retry)
        advanceUntilIdle()
        assertEquals(listOf(1, 2), vm.ids())
    }
}

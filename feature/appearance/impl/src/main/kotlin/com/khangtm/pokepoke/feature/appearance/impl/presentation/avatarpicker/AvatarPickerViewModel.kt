package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.usecase.LoadPokemonPageUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.ObservePokemonListUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.SearchOutcome
import com.khangtm.pokepoke.business.domain.pokemon.usecase.SearchPokemonUseCase
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.ui.common.LoadMoreState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The grid and search of Home, to choose a Pokémon instead of opening it. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class AvatarPickerViewModel @Inject constructor(
    private val observePokemonList: ObservePokemonListUseCase,
    private val loadPokemonPage: LoadPokemonPageUseCase,
    private val searchPokemon: SearchPokemonUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AvatarPickerUiState())
    val uiState: StateFlow<AvatarPickerUiState> = _uiState.asStateFlow()

    private val visibleCount = MutableStateFlow(0)
    private var listed: List<PokemonSummary> = emptyList()
    private var isListLoaded = false
    private var listError: PickerContent.Error? = null

    /** Non-null while a search covers the list. */
    private var searched: PickerContent? = null
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            visibleCount.flatMapLatest { observePokemonList(it) }.collect { result ->
                if (result is AppResult.Success) {
                    listed = result.value
                    render()
                }
            }
        }
        loadFirst()
    }

    fun onAction(action: AvatarPickerUiAction) {
        when (action) {
            is AvatarPickerUiAction.QueryChanged ->
                if (action.query.isBlank()) clearSearch() else _uiState.update { it.copy(query = action.query) }
            AvatarPickerUiAction.SubmitSearch -> search()
            AvatarPickerUiAction.ClearSearch -> clearSearch()
            AvatarPickerUiAction.ReachEnd -> {
                val more = _uiState.value.loadMore
                if (searched == null && isListLoaded && more == LoadMoreState.Idle) loadMore()
            }
            AvatarPickerUiAction.Retry -> if (searched != null) search() else loadFirst()
            AvatarPickerUiAction.RetryLoadMore -> loadMore()
        }
    }

    private fun loadFirst() {
        listError = null
        render()
        viewModelScope.launch { load(0) }
    }

    private fun loadMore() {
        _uiState.update { it.copy(loadMore = LoadMoreState.Loading) }
        viewModelScope.launch { load(visibleCount.value) }
    }

    private suspend fun load(offset: Int) {
        when (val result = loadPokemonPage(offset)) {
            is AppResult.Success -> {
                isListLoaded = true
                visibleCount.value = result.value.visibleCount
                _uiState.update {
                    it.copy(loadMore = if (result.value.endReached) LoadMoreState.EndReached else LoadMoreState.Idle)
                }
            }
            is AppResult.Failure -> if (isListLoaded) {
                _uiState.update { it.copy(loadMore = LoadMoreState.Error(result.error)) }
            } else {
                listError = PickerContent.Error(result.error)
            }
        }
        render()
    }

    private fun search() {
        val query = _uiState.value.query.trim()
        if (query.isEmpty()) return
        searchJob?.cancel()
        searched = PickerContent.Loading
        render()
        searchJob = viewModelScope.launch {
            searched = when (val result = searchPokemon(query)) {
                is AppResult.Success -> when (val outcome = result.value) {
                    is SearchOutcome.Found -> PickerContent.Items(outcome.items, isSearch = true)
                    SearchOutcome.NotFound -> PickerContent.NotFound
                }
                is AppResult.Failure -> PickerContent.Error(result.error)
            }
            render()
        }
    }

    private fun clearSearch() {
        searchJob?.cancel()
        searched = null
        _uiState.update { it.copy(query = "") }
        render()
    }

    private fun render() {
        val content = searched
            ?: listError
            ?: if (isListLoaded) PickerContent.Items(listed, isSearch = false) else PickerContent.Loading
        _uiState.update { it.copy(content = content) }
    }
}

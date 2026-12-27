package com.khangtm.pokepoke.ui.state

import com.khangtm.pokepoke.core.common.AppError

/** Where the next page of a paged list is. */
sealed interface LoadMoreState {
    data object Idle : LoadMoreState
    data object Loading : LoadMoreState
    data class Error(val error: AppError) : LoadMoreState
    data object EndReached : LoadMoreState
}

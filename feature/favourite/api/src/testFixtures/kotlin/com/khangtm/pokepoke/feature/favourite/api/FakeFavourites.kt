package com.khangtm.pokepoke.feature.favourite.api

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * The public favourite use cases over one state, for the tests of other modules. A class cannot implement both
 * `fun interface`s directly (their `invoke` signatures clash on the JVM), so each one is a property.
 *
 * - [ids]: favourite ids, newest first.
 * - [failWith] (not null): every use case returns this failure (read when the flow is collected / the call runs).
 */
class FakeFavourites {

    val ids = MutableStateFlow<List<Int>>(emptyList())
    var failWith: AppError? = null

    private fun failure(): AppResult.Failure? = failWith?.let { AppResult.Failure(it) }

    val observeIsFavourite: ObserveIsFavouriteUseCase = ObserveIsFavouriteUseCase { id ->
        ids.map { list -> failure() ?: AppResult.Success(id in list) }
    }

    val toggle: ToggleFavouriteUseCase = ToggleFavouriteUseCase { id ->
        failure() ?: run {
            val added = id !in ids.value
            ids.value = if (added) listOf(id) + ids.value else ids.value - id
            AppResult.Success(added)
        }
    }
}

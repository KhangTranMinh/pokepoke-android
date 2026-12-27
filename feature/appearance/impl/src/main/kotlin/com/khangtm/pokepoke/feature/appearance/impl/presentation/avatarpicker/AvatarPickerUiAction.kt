package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

internal sealed interface AvatarPickerUiAction {
    data class QueryChanged(val query: String) : AvatarPickerUiAction
    data object SubmitSearch : AvatarPickerUiAction
    data object ClearSearch : AvatarPickerUiAction
    data object ReachEnd : AvatarPickerUiAction
    data object Retry : AvatarPickerUiAction
    data object RetryLoadMore : AvatarPickerUiAction
}

package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

/** The two callbacks of the page (`CollectionCallbacks`). */
internal sealed interface CollectionUiAction {
    data object Close : CollectionUiAction
    data class ScreenViewed(val screen: String) : CollectionUiAction
}

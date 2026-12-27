package com.khangtm.pokepoke.feature.inapp.impl.presentation

internal sealed interface InAppUiAction {
    /** The app came to the front. */
    data object Foreground : InAppUiAction

    /** The app went to the background (not a rotation). */
    data object Background : InAppUiAction

    /** False while a dialog, a sheet or a system panel is over the app. */
    data class WindowFocus(val isFocused: Boolean) : InAppUiAction
    data object Clicked : InAppUiAction
    data object Dismissed : InAppUiAction
}

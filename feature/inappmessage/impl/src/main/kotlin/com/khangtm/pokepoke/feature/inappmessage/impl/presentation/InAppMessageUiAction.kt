package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

internal sealed interface InAppMessageUiAction {
    /** The app came to the front. */
    data object Foreground : InAppMessageUiAction

    /** The app went to the background (not a rotation). */
    data object Background : InAppMessageUiAction

    /** False while a dialog, a sheet or a system panel is over the app. */
    data class WindowFocus(val isFocused: Boolean) : InAppMessageUiAction
    data object Clicked : InAppMessageUiAction
    data object Dismissed : InAppMessageUiAction
}

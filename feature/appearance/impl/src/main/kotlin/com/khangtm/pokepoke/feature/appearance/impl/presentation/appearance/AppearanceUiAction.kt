package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

internal sealed interface AppearanceUiAction {
    /** The screen is in front again. */
    data object Shown : AppearanceUiAction
    data object Retry : AppearanceUiAction
    data object Back : AppearanceUiAction
    data object ChooseAvatar : AppearanceUiAction
    data object ClosePicker : AppearanceUiAction
    data class PickAvatar(val pokemonId: Int?) : AppearanceUiAction
    data class PickFrame(val frameId: String?) : AppearanceUiAction
    data class PickTheme(val themeId: String?) : AppearanceUiAction
    data object DismissPlanRequired : AppearanceUiAction
    data object SeePlans : AppearanceUiAction
    data object MessageShown : AppearanceUiAction
}

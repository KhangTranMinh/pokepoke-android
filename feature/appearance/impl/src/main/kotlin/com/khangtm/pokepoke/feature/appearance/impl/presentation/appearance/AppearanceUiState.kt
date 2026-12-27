package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.payment.api.PlanTier
import com.khangtm.pokepoke.ui.common.UiMessage

internal data class AppearanceUiState(
    val content: AppearanceContent = AppearanceContent.Loading,
    val name: String = "",
    val isSaving: Boolean = false,
    /** The Pokémon picker covers the screen. */
    val isPicking: Boolean = false,
    /** The plan of the refused change, in a dialog; null = no dialog. */
    val planRequired: PlanRequired? = null,
    val message: UiMessage? = null,
)

internal sealed interface AppearanceContent {
    data object Loading : AppearanceContent
    data class Error(val error: AppError) : AppearanceContent
    data class Ready(
        val avatarImageUrl: String?,
        /** The effective frame, the one that is drawn. */
        val frameId: String?,
        val frames: List<AppearanceChoice>,
        val themes: List<AppearanceChoice>,
        /** False while the `subscription` flag is off: a locked row leads nowhere. */
        val canSubscribe: Boolean,
    ) : AppearanceContent
}

internal data class PlanRequired(val tier: PlanTier?, val canSubscribe: Boolean)

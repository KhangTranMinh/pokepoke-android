package com.khangtm.pokepoke.feature.inapp.impl.presentation

import com.khangtm.pokepoke.feature.inapp.impl.domain.model.PreparedInAppMessage

internal data class InAppUiState(
    /** The message over the app now; at most one per app open. */
    val message: PreparedInAppMessage? = null,
)

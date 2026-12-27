package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.PreparedInAppMessage

internal data class InAppMessageUiState(
    /** The message over the app now; at most one per app open. */
    val message: PreparedInAppMessage? = null,
)

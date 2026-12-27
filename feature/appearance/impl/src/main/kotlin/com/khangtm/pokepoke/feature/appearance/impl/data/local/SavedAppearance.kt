package com.khangtm.pokepoke.feature.appearance.impl.data.local

import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceDto
import kotlinx.serialization.Serializable

/** The last answer of the server and whose it is. */
@Serializable
internal data class SavedAppearance(val userId: String, val answer: AppearanceDto)

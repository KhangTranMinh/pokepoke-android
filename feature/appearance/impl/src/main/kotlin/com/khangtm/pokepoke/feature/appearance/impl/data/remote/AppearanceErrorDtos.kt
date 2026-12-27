package com.khangtm.pokepoke.feature.appearance.impl.data.remote

import kotlinx.serialization.Serializable

/** The error body of a refused change (backend `docs/api.md` §7). */
@Serializable
internal data class AppearanceErrorDto(val error: AppearanceErrorBodyDto? = null)

@Serializable
internal data class AppearanceErrorBodyDto(val code: String? = null, val requiredPlan: String? = null)

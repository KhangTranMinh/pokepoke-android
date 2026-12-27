package com.khangtm.pokepoke.feature.inapp.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult

internal fun interface InAppImageRepository {
    /** Downloads the image so that drawing it later is immediate. */
    suspend fun load(url: String): DataResult<Unit>
}

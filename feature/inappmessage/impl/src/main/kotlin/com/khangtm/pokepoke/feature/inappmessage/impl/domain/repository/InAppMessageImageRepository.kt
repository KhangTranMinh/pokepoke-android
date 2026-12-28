package com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult

internal fun interface InAppMessageImageRepository {
    /** Downloads the image so that drawing it later is immediate. */
    suspend fun load(url: String): DataResult<Unit>
}

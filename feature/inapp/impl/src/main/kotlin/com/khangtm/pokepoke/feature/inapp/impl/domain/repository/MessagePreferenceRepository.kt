package com.khangtm.pokepoke.feature.inapp.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult

internal interface MessagePreferenceRepository {
    suspend fun getPromotions(): DataResult<Boolean>

    suspend fun setPromotions(enabled: Boolean): DataResult<Boolean>
}

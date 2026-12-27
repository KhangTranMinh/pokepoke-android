package com.khangtm.pokepoke.feature.inappmessage.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.inappmessage.impl.data.remote.MessagePreferencesApi
import com.khangtm.pokepoke.feature.inappmessage.impl.data.remote.MessagePreferencesDto
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.MessagePreferenceRepository
import javax.inject.Inject

internal class MessagePreferenceRepositoryImpl @Inject constructor(
    private val api: MessagePreferencesApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : MessagePreferenceRepository {

    override suspend fun getPromotions(): DataResult<Boolean> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.get().promotions }

    override suspend fun setPromotions(enabled: Boolean): DataResult<Boolean> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.put(MessagePreferencesDto(enabled)).promotions }
}

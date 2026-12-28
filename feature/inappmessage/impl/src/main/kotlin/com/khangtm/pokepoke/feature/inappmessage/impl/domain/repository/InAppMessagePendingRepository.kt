package com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.Flow

internal fun interface InAppMessagePendingRepository {
    /** A count that grows each time the server says a message is waiting. */
    fun observe(): Flow<DataResult<Long>>
}

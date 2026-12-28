package com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult

/** The ids of the CRM pushes this device has seen; only the last ones are kept. */
internal interface CrmPushHistoryRepository {
    /** True the first time [messageId] arrives, also across restarts of the process. */
    suspend fun markReceived(messageId: String): DataResult<Boolean>

    /** True the first time [messageId] is opened. */
    suspend fun markOpened(messageId: String): DataResult<Boolean>
}

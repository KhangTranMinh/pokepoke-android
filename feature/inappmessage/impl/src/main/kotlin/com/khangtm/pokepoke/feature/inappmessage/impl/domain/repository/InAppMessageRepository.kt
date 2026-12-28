package com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageAction
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage

internal interface InAppMessageRepository {

    /** What the server has for the signed-in user, highest priority first. */
    suspend fun getMessages(): DataResult<List<InAppMessage>>

    suspend fun getShownIds(userId: String): DataResult<Set<String>>

    /** Kept on the device until it is sent; also remembers a shown message. */
    suspend fun record(userId: String, messageId: String, action: InAppMessageAction): DataResult<Unit>

    /**
     * Sends what [userId] has waiting, oldest first, as long as [currentUserId] still gives that user. Stops at the
     * first failure that may pass; an entry the server refuses for good (404, 400) is dropped.
     */
    suspend fun flush(userId: String, currentUserId: suspend () -> String?): DataResult<Unit>
}

package com.khangtm.pokepoke.feature.pushnotification.api

import com.khangtm.pokepoke.core.common.AppResult

/** A CRM push was tapped. Records `push_opened` once, when [recipientUserId] is still the signed-in user. */
fun interface RecordCrmPushOpenedUseCase {
    suspend operator fun invoke(messageId: String, recipientUserId: String): AppResult<Unit>
}

package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.PreparedInAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageImageRepository
import com.khangtm.pokepoke.core.common.Clock
import javax.inject.Inject
import kotlinx.coroutines.withTimeoutOrNull

/** Loads the image of a message before it is shown. Null = it expired, meanwhile perhaps. */
internal fun interface PrepareInAppMessageUseCase {
    suspend operator fun invoke(message: InAppMessage): AppResult<PreparedInAppMessage?>
}

internal class PrepareInAppMessageUseCaseImpl @Inject constructor(
    private val images: InAppMessageImageRepository,
    private val clock: Clock,
) : PrepareInAppMessageUseCase {
    override suspend fun invoke(message: InAppMessage): AppResult<PreparedInAppMessage?> {
        if (isExpired(message)) return AppResult.Success(null)
        val hasImage = message.imageUrl != null &&
            withTimeoutOrNull(IMAGE_TIMEOUT_MILLIS) { images.load(message.imageUrl) } is DataResult.Success
        return AppResult.Success(PreparedInAppMessage(message, hasImage).takeUnless { isExpired(message) })
    }

    private fun isExpired(message: InAppMessage) = message.expiresAt.toEpochMilli() <= clock.nowMillis()

    private companion object {
        const val IMAGE_TIMEOUT_MILLIS = 5_000L
    }
}

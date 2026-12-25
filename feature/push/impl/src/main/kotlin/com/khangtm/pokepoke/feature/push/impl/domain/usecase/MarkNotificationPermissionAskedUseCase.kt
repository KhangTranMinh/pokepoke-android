package com.khangtm.pokepoke.feature.push.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.push.impl.domain.repository.PushPermissionRepository
import javax.inject.Inject

/** Remembers that the dialog was shown (the user answered, either way), so it never comes again. */
internal fun interface MarkNotificationPermissionAskedUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class MarkNotificationPermissionAskedUseCaseImpl @Inject constructor(
    private val repository: PushPermissionRepository,
) : MarkNotificationPermissionAskedUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.markAsked().toAppResult()
}

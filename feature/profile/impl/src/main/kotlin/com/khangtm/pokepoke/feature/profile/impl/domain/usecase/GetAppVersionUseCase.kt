package com.khangtm.pokepoke.feature.profile.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppInfo
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.AppVersion
import javax.inject.Inject

internal fun interface GetAppVersionUseCase {
    operator fun invoke(): AppResult<AppVersion>
}

// AppInfo does not throw (layers.md section 1), so this always succeeds.
internal class GetAppVersionUseCaseImpl @Inject constructor(
    private val appInfo: AppInfo,
) : GetAppVersionUseCase {
    override fun invoke(): AppResult<AppVersion> = AppResult.Success(appInfo.version)
}

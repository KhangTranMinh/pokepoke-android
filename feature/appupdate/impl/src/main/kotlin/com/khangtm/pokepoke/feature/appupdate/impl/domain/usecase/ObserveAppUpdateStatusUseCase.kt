package com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppInfo
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.AppConfig
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.parseAppVersion
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.AppUpdateRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** What the app has to tell the user about its own version. */
internal sealed interface AppUpdateStatus {
    data object UpToDate : AppUpdateStatus

    /** A newer version exists; the current one still works. */
    data class Available(val latestVersion: String, val updateUrl: String?) : AppUpdateStatus

    /** The server no longer serves this version: the app must be updated. */
    data class Required(val updateUrl: String?) : AppUpdateStatus
}

internal fun interface ObserveAppUpdateStatusUseCase {
    operator fun invoke(): Flow<AppResult<AppUpdateStatus>>
}

/**
 * Required: the server rejected a request, or the running version is below `minVersion`. Available: it is below
 * `latestVersion` and that version was not dismissed. Anything unknown or unreadable (no answer, invalid version,
 * storage error) gates nothing, so this never fails.
 */
internal class ObserveAppUpdateStatusUseCaseImpl @Inject constructor(
    private val repository: AppUpdateRepository,
    private val appInfo: AppInfo,
) : ObserveAppUpdateStatusUseCase {

    override fun invoke(): Flow<AppResult<AppUpdateStatus>> = combine(
        repository.observeConfig(),
        repository.observeRejection(),
        repository.observeDismissedVersion(),
    ) { config, rejection, dismissed ->
        val status = statusOf(config.valueOrNull(), rejection.valueOrNull(), dismissed.valueOrNull())
        AppResult.Success(status) as AppResult<AppUpdateStatus>
    }.distinctUntilChanged()

    private fun statusOf(config: AppConfig?, rejection: UpdateRejection?, dismissed: String?): AppUpdateStatus {
        val configUrl = config?.updateUrl.httpsOrNull()
        if (rejection != null) return AppUpdateStatus.Required(rejection.updateUrl.httpsOrNull() ?: configUrl)
        val current = parseAppVersion(appInfo.version.name) ?: return AppUpdateStatus.UpToDate
        val minimum = parseAppVersion(config?.minVersion)
        if (minimum != null && current < minimum) return AppUpdateStatus.Required(configUrl)
        val latestName = config?.latestVersion
        val latest = parseAppVersion(latestName)
        return if (latestName != null && latest != null && current < latest && latestName != dismissed) {
            AppUpdateStatus.Available(latestName, configUrl)
        } else {
            AppUpdateStatus.UpToDate
        }
    }

    private fun <T> DataResult<T>.valueOrNull(): T? = (this as? DataResult.Success)?.value

    /** The server only sends `https://` URLs; anything else is not opened. */
    private fun String?.httpsOrNull(): String? = this?.takeIf { it.startsWith("https://") }
}

package com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppInfo
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.AppVersion
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.AppConfig
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.FakeAppUpdateRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private const val URL = "https://play.google.com/store/apps/details?id=x"

class ObserveAppUpdateStatusUseCaseTest {

    private val repository = FakeAppUpdateRepository()
    private var versionName = "1.6.0-dev"
    private val useCase = ObserveAppUpdateStatusUseCaseImpl(
        repository,
        object : AppInfo {
            override val version get() = AppVersion(versionName, 1)
        },
    )

    private suspend fun status(): AppUpdateStatus = (useCase().first() as AppResult.Success).value

    private fun config(min: String? = "0.0.0", latest: String? = null, url: String? = URL) {
        repository.config.value = AppConfig(min, latest, url)
    }

    @Test
    fun `without an answer from the server nothing is gated`() = runTest {
        assertEquals(AppUpdateStatus.UpToDate, status())
    }

    @Test
    fun `below the minimum version an update is required`() = runTest {
        config(min = "1.6.1", latest = "1.7.0")
        assertEquals(AppUpdateStatus.Required(URL), status())
    }

    @Test
    fun `at the minimum version with a suffix nothing is required`() = runTest {
        config(min = "1.6.0")
        assertEquals(AppUpdateStatus.UpToDate, status())
    }

    @Test
    fun `an invalid running or minimum version gates nothing`() = runTest {
        config(min = "soon", latest = "later")
        assertEquals(AppUpdateStatus.UpToDate, status())

        config(min = "9.0.0", latest = "9.0.0")
        versionName = ""
        assertEquals(AppUpdateStatus.UpToDate, status())
    }

    @Test
    fun `a newer latest version is offered until that version is dismissed`() = runTest {
        config(latest = "1.10.0")
        assertEquals(AppUpdateStatus.Available("1.10.0", URL), status())

        repository.dismissVersion("1.10.0")
        assertEquals(AppUpdateStatus.UpToDate, status())

        config(latest = "1.11.0")
        assertEquals(AppUpdateStatus.Available("1.11.0", URL), status())
    }

    @Test
    fun `no banner for the same or an older latest version`() = runTest {
        config(latest = "1.6.0")
        assertEquals(AppUpdateStatus.UpToDate, status())
        config(latest = "1.5.9")
        assertEquals(AppUpdateStatus.UpToDate, status())
    }

    @Test
    fun `an unreadable dismissal shows the banner and does not break the gate`() = runTest {
        repository.failDismissedRead()
        config(latest = "1.7.0")
        assertEquals(AppUpdateStatus.Available("1.7.0", URL), status())
        config(min = "2.0.0")
        assertEquals(AppUpdateStatus.Required(URL), status())
    }

    @Test
    fun `a rejected request requires an update whatever the config says`() = runTest {
        config(min = "0.0.0")
        repository.rejection.value = UpdateRejection("2.0.0", null)
        assertEquals(AppUpdateStatus.Required(URL), status())

        repository.rejection.value = UpdateRejection("2.0.0", "https://example.com/new")
        assertEquals(AppUpdateStatus.Required("https://example.com/new"), status())
    }

    @Test
    fun `only https URLs are kept`() = runTest {
        config(min = "2.0.0", url = "intent://evil")
        assertEquals(AppUpdateStatus.Required(null), status())
    }
}

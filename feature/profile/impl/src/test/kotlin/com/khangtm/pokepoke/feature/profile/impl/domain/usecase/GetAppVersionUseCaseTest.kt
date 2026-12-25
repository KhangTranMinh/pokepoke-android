package com.khangtm.pokepoke.feature.profile.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppInfo
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.AppVersion
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAppVersionUseCaseTest {

    @Test
    fun `get version returns the app version`() {
        val info = object : AppInfo {
            override val version = AppVersion("1.2.3", 45)
        }

        assertEquals(AppResult.Success(AppVersion("1.2.3", 45)), GetAppVersionUseCaseImpl(info)())
    }
}

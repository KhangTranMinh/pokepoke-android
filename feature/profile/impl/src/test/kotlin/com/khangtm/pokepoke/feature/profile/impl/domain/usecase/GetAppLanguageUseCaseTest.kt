package com.khangtm.pokepoke.feature.profile.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.profile.impl.domain.FakeLocaleController
import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAppLanguageUseCaseTest {

    private val controller = FakeLocaleController(AppLanguage.VIETNAMESE)

    @Test
    fun `get language returns the current language`() {
        assertEquals(AppResult.Success(AppLanguage.VIETNAMESE), GetAppLanguageUseCaseImpl(controller)())
    }
}

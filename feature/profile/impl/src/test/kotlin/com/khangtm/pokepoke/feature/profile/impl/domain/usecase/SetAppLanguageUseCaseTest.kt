package com.khangtm.pokepoke.feature.profile.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.profile.impl.domain.FakeLocaleController
import com.khangtm.pokepoke.feature.profile.impl.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class SetAppLanguageUseCaseTest {

    private val controller = FakeLocaleController(AppLanguage.VIETNAMESE)

    @Test
    fun `set language applies it to the controller`() {
        val result = SetAppLanguageUseCaseImpl(controller)(AppLanguage.ENGLISH)

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(AppLanguage.ENGLISH, controller.language)
    }
}

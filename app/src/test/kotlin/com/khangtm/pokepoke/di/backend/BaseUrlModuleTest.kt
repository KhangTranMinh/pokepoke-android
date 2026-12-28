package com.khangtm.pokepoke.di.backend

import com.khangtm.pokepoke.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BaseUrlModuleTest {

    @Test
    fun `base url is the flavor BASE_URL and ends with a slash`() {
        val baseUrl = BaseUrlModule.provideBaseUrl()

        assertEquals(BuildConfig.BASE_URL, baseUrl)
        assertTrue(baseUrl.startsWith("https://"))
        assertTrue(baseUrl.endsWith("/"))
    }
}

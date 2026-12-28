package com.khangtm.pokepoke.di.config

import com.khangtm.pokepoke.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppConfigModuleTest {

    @Test
    fun `google web client id is the flavor GOOGLE_WEB_CLIENT_ID`() {
        val id = AppConfigModule.provideGoogleWebClientId()

        assertEquals(BuildConfig.GOOGLE_WEB_CLIENT_ID, id)
        assertTrue(id.endsWith(".apps.googleusercontent.com"))
    }

    @Test
    fun `deep link config is the flavor scheme and host from BuildConfig`() {
        val config = AppConfigModule.provideDeepLinkConfig()

        assertEquals(setOf(BuildConfig.DEEPLINK_SCHEME), config.schemes)
        assertEquals(setOf(BuildConfig.DEEPLINK_HOST), config.hosts)
    }
}

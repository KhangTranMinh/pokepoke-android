package com.khangtm.pokepoke.network

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.di.backend.NetworkHeadersModule
import com.khangtm.pokepoke.feature.analytics.api.UsageSessionIdProvider
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
// API 30: from API 33 AppCompat hands the per-app language to LocaleManager, which Robolectric does not model without an activity.
@Config(sdk = [30])
class ClientHeadersInterceptorTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer().apply {
            enqueue(MockResponse.Builder().code(200).build())
            enqueue(MockResponse.Builder().code(200).build())
            start()
        }
    }

    @After
    fun tearDown() {
        setAppLocales("")
        server.close()
    }

    /** The per-app language is a process-wide singleton in AppCompat, set on the main thread. */
    private fun setAppLocales(tags: String) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags))
        }
    }

    private val noSession = UsageSessionIdProvider { DataResult.Success(null) }

    private fun client(interceptor: ClientHeadersInterceptor) = OkHttpClient.Builder().addInterceptor(interceptor).build()

    private fun call(client: OkHttpClient) {
        client.newCall(Request.Builder().url(server.url("/v1/pokemon")).build()).execute().close()
    }

    @Test
    fun `every request carries Accept-Language and X-Device-Name but no Authorization`() {
        call(client(ClientHeadersInterceptor({ "vi" }, "Google Pixel 9", "1.6.0-dev", { null }, { null })))

        val request = server.takeRequest()
        assertEquals("vi", request.headers["Accept-Language"])
        assertEquals("Google Pixel 9", request.headers["X-Device-Name"])
        assertNull(request.headers["Authorization"])
    }

    @Test
    fun `every request says which platform and version of the app sent it`() {
        call(client(ClientHeadersInterceptor({ "en" }, "Google Pixel 9", "1.6.0-dev", { null }, { null })))

        val request = server.takeRequest()
        assertEquals("android", request.headers["X-App-Platform"])
        assertEquals("1.6.0-dev", request.headers["X-App-Version"])
    }

    @Test
    fun `sends the installation id, and no header when there is none`() {
        var id: String? = "0b7f3c1e-1111-4222-8333-444455556666"
        val client = client(ClientHeadersInterceptor({ "en" }, "Google Pixel 9", "1.6.0", { id }, { null }))

        call(client)
        id = null
        call(client)

        assertEquals("0b7f3c1e-1111-4222-8333-444455556666", server.takeRequest().headers["X-Installation-Id"])
        assertNull(server.takeRequest().headers["X-Installation-Id"])
    }

    @Test
    fun `an installation id that cannot be read leaves the header out`() {
        val ids = InstallationIdProvider { DataResult.Failure(DataError.Local.Read(IllegalStateException("disk"))) }

        call(OkHttpClient.Builder().addInterceptor(NetworkHeadersModule.provideClientHeadersInterceptor(ids, noSession)).build())

        assertNull(server.takeRequest().headers["X-Installation-Id"])
    }

    @Test
    fun `sends the usage session id, and no header while there is none`() {
        var session: String? = "c1a5f0c2-6a52-4c39-9a7a-4f1d2b8e7f33"
        val client = client(ClientHeadersInterceptor({ "en" }, "Google Pixel 9", "1.6.0", { null }, { session }))

        call(client)
        session = null
        call(client)

        assertEquals("c1a5f0c2-6a52-4c39-9a7a-4f1d2b8e7f33", server.takeRequest().headers["X-Session-Id"])
        assertNull(server.takeRequest().headers["X-Session-Id"])
    }

    @Test
    fun `changing the language changes the header on the next request`() {
        var language = "en"
        val client = client(ClientHeadersInterceptor({ language }, "Google Pixel 9", "1.6.0", { null }, { null }))

        call(client)
        language = "vi"
        call(client)

        assertEquals("en", server.takeRequest().headers["Accept-Language"])
        assertEquals("vi", server.takeRequest().headers["Accept-Language"])
    }

    @Test
    fun `the provided interceptor follows the app language set with AppCompatDelegate`() {
        val client = client(
            ClientHeadersInterceptor(::currentAppLanguage, deviceNameOf("Google", "Pixel 9"), "1.6.0", { null }, { null }),
        )

        setAppLocales("vi")
        call(client)
        setAppLocales("en")
        call(client)

        assertEquals("vi", server.takeRequest().headers["Accept-Language"])
        assertEquals("en", server.takeRequest().headers["Accept-Language"])
    }

    @Test
    fun `module provides the interceptor`() {
        val ids = InstallationIdProvider { DataResult.Success("id-1") }
        call(OkHttpClient.Builder().addInterceptor(NetworkHeadersModule.provideClientHeadersInterceptor(ids, noSession)).build())

        assertEquals("id-1", server.takeRequest().headers["X-Installation-Id"])
    }

    @Test
    fun `follow system uses the device language, only vi stays vi`() {
        val default = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("vi-VN"))
            assertEquals("vi", currentAppLanguage())
            Locale.setDefault(Locale.FRANCE)
            assertEquals("en", currentAppLanguage())
            Locale.setDefault(Locale.US)
            assertEquals("en", currentAppLanguage())
        } finally {
            Locale.setDefault(default)
        }
    }

    @Test
    fun `supportedLanguage maps to en or vi`() {
        assertEquals("vi", supportedLanguage("vi"))
        assertEquals("vi", supportedLanguage("VI-VN"))
        assertEquals("en", supportedLanguage("en"))
        assertEquals("en", supportedLanguage("ja"))
        assertEquals("en", supportedLanguage(null))
        assertEquals("en", supportedLanguage(""))
    }

    @Test
    fun `device name is manufacturer and model`() {
        assertEquals("Google Pixel 9", deviceNameOf("Google", "Pixel 9"))
        assertEquals("samsung SM-S918B", deviceNameOf("samsung", "SM-S918B"))
    }

    @Test
    fun `device name keeps printable ASCII only`() {
        assertEquals("Sony Xperia 1", deviceNameOf("Sony", "Xperia\n 1"))
        assertEquals("Xiaomi RedmiNote", deviceNameOf("Xiaomi", "Redmi\u00A0Note"))
        assertEquals("HMD Nokia", deviceNameOf("HMD", "Nokiaé中"))
    }

    @Test
    fun `device name is cut to 64 characters`() {
        val name = deviceNameOf("Maker", "M".repeat(100))
        assertEquals(64, name.length)
        assertTrue(name.startsWith("Maker MMM"))
    }

    @Test
    fun `blank device name falls back to Android`() {
        assertEquals("Android", deviceNameOf(null, null))
        assertEquals("Android", deviceNameOf("", "  "))
        assertEquals("Android", deviceNameOf("中", "é"))
    }
}

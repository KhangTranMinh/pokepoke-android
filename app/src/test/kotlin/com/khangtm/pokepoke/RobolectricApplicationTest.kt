package com.khangtm.pokepoke

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Guards robolectric.properties: a test without `@Config(application = ...)` must not start the real app. */
@RunWith(RobolectricTestRunner::class)
class RobolectricApplicationTest {

    @Test
    fun `the default application of the tests is a plain one, so nothing calls the real server`() {
        assertEquals(Application::class.java, ApplicationProvider.getApplicationContext<Application>().javaClass)
    }
}

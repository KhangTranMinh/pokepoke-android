package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import android.app.Application
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class CheckoutPageTest {

    private val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
    private val application = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun `the page is opened as a Custom Tab`() {
        assertTrue(openCheckout(activity, "https://pay.example/1"))

        val intent = shadowOf(application).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("https://pay.example/1", intent.dataString)
        assertTrue(intent.hasExtra("android.support.customtabs.extra.SESSION"))
    }

    @Test
    fun `without a browser it says so instead of crashing`() {
        shadowOf(application).checkActivities(true)

        assertFalse(openCheckout(activity, "https://pay.example/1"))
    }
}

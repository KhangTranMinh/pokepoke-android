package com.khangtm.pokepoke

import android.content.Context
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.LayerDrawable
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.feature.pushnotification.impl.R as PushNotificationR
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Flavor resources of docs/design/build.md §4a; runs once per debug variant (dev / qa / stg / prod). */
@RunWith(RobolectricTestRunner::class)
class EnvIconResourcesTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val isProd = BuildConfig.FLAVOR == "prod"

    @Test
    fun `only prod keeps the brand notification accent`() {
        val brand = 0xFFBE1E37.toInt()
        val accent = context.getColor(PushNotificationR.color.pushnotification_accent)

        if (isProd) assertEquals(brand, accent) else assertNotEquals(brand, accent)
    }

    @Test
    fun `the launcher icon is adaptive and only non-prod has a label layer`() {
        listOf(R.mipmap.ic_launcher, R.mipmap.ic_launcher_round).forEach { id ->
            val icon = context.getDrawable(id)

            assertTrue(icon is AdaptiveIconDrawable)
            val foreground = (icon as AdaptiveIconDrawable).foreground
            // prod: the ball alone; other flavors: the same ball with the label band over it.
            if (isProd) {
                assertTrue(foreground is InsetDrawable)
            } else {
                assertEquals(2, (foreground as LayerDrawable).numberOfLayers)
            }
        }
    }
}

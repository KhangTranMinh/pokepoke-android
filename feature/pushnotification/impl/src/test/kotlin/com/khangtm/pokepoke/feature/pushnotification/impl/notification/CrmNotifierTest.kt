package com.khangtm.pokepoke.feature.pushnotification.impl.notification

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkIntentFactory
import com.khangtm.pokepoke.feature.pushnotification.api.EXTRA_CRM_MESSAGE_ID
import com.khangtm.pokepoke.feature.pushnotification.api.EXTRA_CRM_USER_ID
import com.khangtm.pokepoke.feature.pushnotification.impl.message.CrmPush
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class CrmNotifierTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val uris = mutableListOf<String>()
    private val requestCodes = mutableListOf<Int>()
    private val extrasSeen = mutableListOf<Map<String, String>>()
    private val intentFactory = object : DeepLinkIntentFactory {
        override fun pendingIntent(uri: String, requestCode: Int, extras: Map<String, String>): PendingIntent {
            uris += uri
            requestCodes += requestCode
            extrasSeen += extras
            return PendingIntent.getActivity(
                app,
                requestCode,
                Intent(Intent.ACTION_VIEW, uri.toUri()),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }
    }
    private var imageResult: suspend (String) -> Bitmap? = { null }

    private fun TestScope.notifier() = CrmNotifier(
        context = app,
        deepLinkConfig = DeepLinkConfig(setOf("pokepoke-dev"), setOf("dev.pokepoke.com")),
        intentFactory = intentFactory,
        imageLoader = { imageResult(it) },
        dispatcher = StandardTestDispatcher(testScheduler),
    )

    private fun granted() = shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    private fun posted(messageId: String = "m1"): Notification? =
        shadowOf(manager).getNotification(messageId, CrmNotifier.NOTIFICATION_ID)

    private fun push(
        messageId: String = "m1",
        category: String = "promotion",
        imageUrl: String? = null,
        link: String? = "rewards/cart",
    ) = CrmPush(messageId, category, "Cart", "Something waits.", imageUrl, link)

    @Test
    fun `shows title and text, with a tap that opens the link`() = runTest {
        granted()

        notifier().show(push(), "u1")

        val notification = checkNotNull(posted())
        assertEquals("Cart", notification.extras.getString(NotificationCompat.EXTRA_TITLE))
        assertEquals("Something waits.", notification.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT).toString())
        assertEquals(listOf("pokepoke-dev://rewards/cart"), uris)
        assertEquals(listOf(mapOf(EXTRA_CRM_MESSAGE_ID to "m1", EXTRA_CRM_USER_ID to "u1")), extrasSeen)
        assertTrue(notification.flags and Notification.FLAG_AUTO_CANCEL != 0)
    }

    @Test
    fun `the category chooses the channel, an unknown one goes with the offers`() = runTest {
        granted()

        notifier().show(push("a", "promotion"), "u1")
        notifier().show(push("b", "service"), "u1")
        notifier().show(push("c", "news"), "u1")

        assertEquals("crm_promotion", posted("a")?.channelId)
        assertEquals("crm_service", posted("b")?.channelId)
        assertEquals("crm_promotion", posted("c")?.channelId)
        assertEquals(app.getString(R.string.pushnotification_crm_service_channel_name), manager.getNotificationChannel("crm_service").name)
    }

    @Test
    fun `every message has its own notification and pending intent`() = runTest {
        granted()

        notifier().show(push("a"), "u1")
        notifier().show(push("b"), "u1")

        assertNotNull(posted("a"))
        assertNotNull(posted("b"))
        assertEquals(2, requestCodes.distinct().size)
    }

    @Test
    fun `no link or an unknown one opens the app`() = runTest {
        granted()

        notifier().show(push("a", link = null), "u1")
        notifier().show(push("b", link = "https://evil.example"), "u1")

        assertEquals(listOf("", ""), uris)
    }

    @Test
    fun `an image that loads is shown, one that is too slow is left out`() = runTest {
        granted()
        imageResult = { Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888) }
        notifier().show(push("a", imageUrl = "https://example.com/a.png"), "u1")
        imageResult = { awaitCancellation() }
        notifier().show(push("b", imageUrl = "https://example.com/b.png"), "u1")

        assertNotNull(posted("a")?.getLargeIcon())
        assertNull(posted("b")?.getLargeIcon())
    }

    @Test
    fun `without the permission nothing is posted`() = runTest {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        notifier().show(push(), "u1")

        assertNull(posted())
    }
}

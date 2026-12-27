package com.khangtm.pokepoke.feature.pushnotification.impl.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkIntentFactory
import com.khangtm.pokepoke.feature.main.api.ServerLinks
import com.khangtm.pokepoke.feature.pushnotification.api.EXTRA_CRM_MESSAGE_ID
import com.khangtm.pokepoke.feature.pushnotification.api.EXTRA_CRM_USER_ID
import com.khangtm.pokepoke.feature.pushnotification.impl.R
import com.khangtm.pokepoke.feature.pushnotification.impl.message.CrmPush
import com.khangtm.pokepoke.ui.translation.R as Strings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Posts the notification of a [CrmPush]: the channel follows its category, each message has its own notification (the
 * message id is its tag), and a tap opens its link as a deeplink, or just the app.
 */
internal class CrmNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val deepLinkConfig: DeepLinkConfig,
    private val intentFactory: DeepLinkIntentFactory,
    private val imageLoader: NotificationImageLoader,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) {

    suspend fun show(push: CrmPush, userId: String) {
        val image = push.imageUrl?.let { url ->
            withContext(dispatcher) { withTimeoutOrNull(IMAGE_TIMEOUT_MILLIS) { imageLoader.load(url) } }
        }
        notify(push, build(push, userId, image))
    }

    private fun build(push: CrmPush, userId: String, image: Bitmap?): Notification {
        // No link, or one the app does not open: an empty address, which opens the app where it starts.
        val uri = push.link?.let { ServerLinks.uri(deepLinkConfig.schemes.first(), it) }.orEmpty()
        val builder = NotificationCompat.Builder(context, channelId(push))
            .setSmallIcon(R.drawable.pushnotification_ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.pushnotification_accent))
            .setContentTitle(push.title)
            .setContentText(push.body)
            .setContentIntent(
                intentFactory.pendingIntent(
                    uri,
                    // One pending intent per message, so each keeps its own extras.
                    push.messageId.hashCode(),
                    extras = mapOf(EXTRA_CRM_MESSAGE_ID to push.messageId, EXTRA_CRM_USER_ID to userId),
                ),
            )
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        if (image == null) {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(push.body))
        } else {
            builder.setLargeIcon(image)
            builder.setStyle(
                NotificationCompat.BigPictureStyle().bigPicture(image).bigLargeIcon(null as Bitmap?)
                    .setSummaryText(push.body),
            )
        }
        return builder.build()
    }

    // Permission is checked right here, as for the random Pokémon.
    @SuppressLint("MissingPermission")
    private fun notify(push: CrmPush, notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(channel(channelId(push)))
        manager.notify(push.messageId, NOTIFICATION_ID, notification)
    }

    /** A category this version does not know goes with the offers: that is the channel a user may want to silence. */
    private fun channelId(push: CrmPush) = if (push.category == CATEGORY_SERVICE) SERVICE_CHANNEL else PROMOTION_CHANNEL

    private fun channel(id: String): NotificationChannelCompat {
        val texts = context.inAppLanguage()
        val name = if (id == SERVICE_CHANNEL) {
            Strings.string.pushnotification_crm_service_channel_name
        } else {
            Strings.string.pushnotification_crm_promotion_channel_name
        }
        return NotificationChannelCompat.Builder(id, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(texts.getString(name))
            .build()
    }

    internal companion object {
        const val PROMOTION_CHANNEL = "crm_promotion"
        const val SERVICE_CHANNEL = "crm_service"
        const val NOTIFICATION_ID = 5601
        const val IMAGE_TIMEOUT_MILLIS = 5_000L
        private const val CATEGORY_SERVICE = "service"
    }
}

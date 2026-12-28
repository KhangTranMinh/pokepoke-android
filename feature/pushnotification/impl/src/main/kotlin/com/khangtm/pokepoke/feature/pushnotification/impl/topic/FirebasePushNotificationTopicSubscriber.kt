package com.khangtm.pokepoke.feature.pushnotification.impl.topic

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationConfig
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationTopicSubscriber
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Subscribes to the topic of the flavor; FCM queues the request and retries until it succeeds (also offline).
 * Does nothing when Firebase is not initialized (Robolectric does not run `FirebaseInitProvider`), so a test that starts
 * the real `Application` is not broken by it; every real build has `google-services.json`.
 */
internal class FirebasePushNotificationTopicSubscriber @Inject constructor(
    @ApplicationContext private val context: Context,
    private val config: PushNotificationConfig,
) : PushNotificationTopicSubscriber {
    override fun subscribe() {
        if (FirebaseApp.getApps(context).isEmpty()) return
        FirebaseMessaging.getInstance().subscribeToTopic(config.topic)
    }
}

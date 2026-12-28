package com.khangtm.pokepoke.feature.pushnotification.api

/** Subscribes this install to the topic of [PushNotificationConfig]. `:app` calls it on every start; FCM queues and retries. */
fun interface PushNotificationTopicSubscriber {
    fun subscribe()
}

package com.khangtm.pokepoke.feature.push.api

/** Subscribes this install to the topic of [PushConfig]. `:app` calls it on every start; FCM queues and retries. */
fun interface PushTopicSubscriber {
    fun subscribe()
}

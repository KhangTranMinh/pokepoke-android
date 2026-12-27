package com.khangtm.pokepoke.feature.pushnotification.impl.message

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationTopicSubscriber
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.ReceiveCrmPushUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.SyncPushTokenUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.notification.CrmNotifier
import com.khangtm.pokepoke.feature.pushnotification.impl.notification.RandomPokemonNotifier
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The app's one FCM service: the data-only pushes (also while the app is open, because there is no `notification`
 * block), the random Pokémon (T26) and the CRM messages (T56), and the new tokens. Only FCM binds to it
 * (`exported=false`). Public only so `:app` tests can start it; everything it uses is internal.
 */
@AndroidEntryPoint
class RandomPokemonMessagingService : FirebaseMessagingService() {

    @Inject lateinit var subscriber: PushNotificationTopicSubscriber
    @Inject internal lateinit var notifier: RandomPokemonNotifier
    @Inject internal lateinit var crmNotifier: CrmNotifier
    @Inject internal lateinit var receiveCrmPush: ReceiveCrmPushUseCase
    @Inject internal lateinit var syncToken: SyncPushTokenUseCase

    /** A new token does not change topic membership on the server side, but subscribing again is cheap and idempotent. */
    override fun onNewToken(token: String) {
        subscriber.subscribe()
        // A failure, or one that takes too long, is sent again when the app is opened.
        runBlocking { withTimeoutOrNull(TOKEN_TIMEOUT_MILLIS) { syncToken(newToken = token, afterSignIn = false) } }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // FCM calls this on a worker thread and expects it to finish before returning, so wait for the (time-limited) image.
        val random = RandomPokemonPushParser.parse(message.data)
        if (random != null) {
            runBlocking { notifier.show(random) }
            return
        }
        val crm = CrmPushParser.parse(message.data) ?: return
        runBlocking {
            val userId = (receiveCrmPush(crm.messageId) as? AppResult.Success)?.value ?: return@runBlocking
            crmNotifier.show(crm, userId)
        }
    }

    private companion object {
        const val TOKEN_TIMEOUT_MILLIS = 10_000L
    }
}

package com.khangtm.pokepoke.feature.pushnotification.impl.topic

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationConfig
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FirebasePushNotificationTopicSubscriberTest {

    @Test
    fun `subscribing without an initialized Firebase does nothing and does not throw`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        FirebasePushNotificationTopicSubscriber(context, PushNotificationConfig("random-pokemon-dev")).subscribe()
    }
}

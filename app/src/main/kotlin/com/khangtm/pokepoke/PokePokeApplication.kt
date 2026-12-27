package com.khangtm.pokepoke

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.khangtm.pokepoke.core.common.CrashReporter
import com.khangtm.pokepoke.crash.setAppKeys
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsStarter
import com.khangtm.pokepoke.feature.auth.api.SessionStartup
import com.khangtm.pokepoke.feature.featureflag.api.FeatureFlagStarter
import com.khangtm.pokepoke.network.currentAppLanguage
import com.khangtm.pokepoke.feature.heartbeat.api.HeartbeatStarter
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationTopicSubscriber
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import okhttp3.Call
import okhttp3.OkHttpClient

@HiltAndroidApp
class PokePokeApplication : Application(), SingletonImageLoader.Factory {

    @Inject lateinit var pushNotificationTopicSubscriber: PushNotificationTopicSubscriber
    @Inject lateinit var crashReporter: CrashReporter
    @Inject lateinit var heartbeatStarter: HeartbeatStarter
    @Inject lateinit var sessionStartup: SessionStartup
    @Inject lateinit var featureFlagStarter: FeatureFlagStarter
    @Inject lateinit var analyticsStarter: AnalyticsStarter

    override fun onCreate() {
        super.onCreate() // Hilt injects here
        // Keys first, so even a crash right at start carries them (docs/design/contracts.md §1.1).
        crashReporter.setAppKeys(BuildConfig.FLAVOR, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE.toLong(), currentAppLanguage())
        // Signs out a session left by a version before refresh tokens (docs/design/contracts.md §10); off the main thread.
        sessionStartup.start()
        // Every start: FCM keeps the subscription, asking again is cheap and repairs a failed earlier one (docs/design/contracts.md §13).
        pushNotificationTopicSubscriber.subscribe()
        // Reports this device to the backend dashboard when it is due (docs/design/contracts.md §12b).
        heartbeatStarter.start()
        // Loads which features are on; screens use the saved copy meanwhile (docs/design/contracts.md §12d).
        featureFlagStarter.start()
        // Opens the usage session and sends the queued events (docs/design/contracts.md §12f).
        analyticsStarter.start()
    }

    // A separate client from the API one (:core:network): images go through no debug interceptor.
    private val imageHttpClient: OkHttpClient by lazy { OkHttpClient.Builder().build() }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        createImageLoader(context, imageHttpClient)
}

internal fun createImageLoader(context: PlatformContext, httpClient: Call.Factory): ImageLoader =
    ImageLoader.Builder(context)
        .components { add(OkHttpNetworkFetcherFactory(callFactory = { httpClient })) }
        .crossfade(true)
        .build()

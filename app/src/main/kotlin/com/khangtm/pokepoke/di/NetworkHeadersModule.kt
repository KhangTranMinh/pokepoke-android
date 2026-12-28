package com.khangtm.pokepoke.di

import android.os.Build
import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.AppInterceptors
import com.khangtm.pokepoke.feature.analytics.api.UsageSessionIdProvider
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import com.khangtm.pokepoke.feature.inappmessage.api.InAppMessagePendingSignal
import com.khangtm.pokepoke.network.ClientHeadersInterceptor
import com.khangtm.pokepoke.network.InAppMessagePendingInterceptor
import com.khangtm.pokepoke.network.currentAppLanguage
import com.khangtm.pokepoke.network.deviceNameOf
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor

/** Separate from [AppModule] so the end-to-end tests (which replace [AppModule]) still send these headers. */
@Module
@InstallIn(SingletonComponent::class)
internal object NetworkHeadersModule {

    /**
     * `Accept-Language` + `X-Device-Name` (T25a) + `X-App-Platform` / `X-App-Version` (T35) + `X-Installation-Id` (T36)
     * + `X-Session-Id` (T38) on every request. `runBlocking` is fine on an OkHttp thread.
     */
    @Provides
    @IntoSet
    @AppInterceptors
    fun provideClientHeadersInterceptor(
        installationIds: InstallationIdProvider,
        sessionIds: UsageSessionIdProvider,
    ): Interceptor =
        ClientHeadersInterceptor(
            ::currentAppLanguage,
            deviceNameOf(Build.MANUFACTURER, Build.MODEL),
            BuildConfig.VERSION_NAME,
            installationId = { runBlocking { (installationIds.get() as? DataResult.Success)?.value } },
            sessionId = { runBlocking { (sessionIds.get() as? DataResult.Success)?.value } },
        )

    /** `X-InApp-Pending` of the responses (T55). */
    @Provides
    @IntoSet
    @AppInterceptors
    fun provideInAppMessagePendingInterceptor(signal: InAppMessagePendingSignal): Interceptor =
        InAppMessagePendingInterceptor(signal::onPending)
}

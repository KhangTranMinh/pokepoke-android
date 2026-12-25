package com.khangtm.pokepoke.di

import android.os.Build
import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.AppInterceptors
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import com.khangtm.pokepoke.network.ClientHeadersInterceptor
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
     * on every request. `runBlocking` is fine on an OkHttp thread; only the first request reads the disk.
     */
    @Provides
    @IntoSet
    @AppInterceptors
    fun provideClientHeadersInterceptor(installationIds: InstallationIdProvider): Interceptor =
        ClientHeadersInterceptor(
            ::currentAppLanguage,
            deviceNameOf(Build.MANUFACTURER, Build.MODEL),
            BuildConfig.VERSION_NAME,
        ) { runBlocking { (installationIds.get() as? DataResult.Success)?.value } }
}

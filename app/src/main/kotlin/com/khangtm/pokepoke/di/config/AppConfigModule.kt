package com.khangtm.pokepoke.di.config

import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.feature.auth.impl.google.GoogleWebClientId
import com.khangtm.pokepoke.feature.crossplatform.impl.di.ShowPageBadge
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object AppConfigModule {

    /** Web client ID of the Google Cloud project of the flavor: `serverClientId` of the Google sign-in (T25c). */
    @Provides
    @GoogleWebClientId
    fun provideGoogleWebClientId(): String = BuildConfig.GOOGLE_WEB_CLIENT_ID

    /** The badge of the two cross-platform pages for testers: `PAGE_BADGE_ENABLED`, off in prod (T73). */
    @Provides
    @ShowPageBadge
    fun provideShowPageBadge(): Boolean = BuildConfig.PAGE_BADGE_ENABLED

    /** Scheme / host per flavor from `configs/env/config.toml` (docs/design/deeplinks.md §1, build.md §4b). */
    @Provides
    fun provideDeepLinkConfig(): DeepLinkConfig =
        DeepLinkConfig(schemes = setOf(BuildConfig.DEEPLINK_SCHEME), hosts = setOf(BuildConfig.DEEPLINK_HOST))
}

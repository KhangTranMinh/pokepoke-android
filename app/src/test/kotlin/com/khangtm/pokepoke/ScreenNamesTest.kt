package com.khangtm.pokepoke

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.feature.appearance.api.AppearanceNavKey
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.chat.api.ChatNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.favourite.api.FavouriteNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.onboarding.api.OnboardingNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.profile.api.SessionsNavKey
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.shop.api.TransactionsNavKey
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import javax.inject.Inject
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Screen names of the whole app (backend `docs/api.md` §15.3). That no `NavKey` is left without a mapper is checked by
 * `:konsist`.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class ScreenNamesTest {

    @get:Rule
    val hilt = HiltAndroidRule(this)

    @Inject lateinit var mappers: Set<@JvmSuppressWildcards ScreenNameMapper>

    @Before
    fun inject() = hilt.inject()

    @Test
    fun `every screen of the app has exactly one name`() {
        val expected = mapOf<NavKey, ScreenView>(
            OnboardingNavKey(NavRequest.ResetTo(emptyList())) to ScreenView("onboarding"),
            LoginNavKey(pending = null) to ScreenView("login"),
            HomeNavKey to ScreenView("home"),
            DetailsNavKey(25) to ScreenView("details", 25),
            ExploreNavKey to ScreenView("explore"),
            QuizNavKey to ScreenView("quiz"),
            ChatNavKey to ScreenView("chat"),
            FavouriteNavKey to ScreenView("favourite"),
            ProfileNavKey to ScreenView("profile"),
            SessionsNavKey to ScreenView("sessions"),
            CreditHistoryNavKey to ScreenView("credit_history"),
            ShopNavKey to ScreenView("store"),
            SubscriptionNavKey to ScreenView("subscription"),
            TransactionsNavKey to ScreenView("transactions"),
            AppearanceNavKey to ScreenView("appearance"),
            CrossPlatformDemoNavKey to ScreenView("cross_platform_demo"),
        )

        expected.forEach { (key, view) -> assertEquals("$key", listOf(view), mappers.mapNotNull { it.map(key) }) }
    }

    /** The pages of the libraries report their own screens, so these keys have no name of their own. */
    @Test
    fun `the keys of the embedded pages are not named by any mapper`() {
        listOf(RewardsNavKey(), CollectionNavKey).forEach { key ->
            assertEquals("$key", emptyList<ScreenView>(), mappers.mapNotNull { it.map(key) })
        }
    }
}

package com.khangtm.pokepoke.ui.designsystem.component.state

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.core.testing.runComposeScreenshotLightDark
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class StateScreenshotTest {

    @Test
    fun loadingState() = runComposeScreenshotLightDark("component/state/loading_state") { dark ->
        PokeTheme(dark) { LoadingStateSample() }
    }

    @Test
    fun errorStateNoConnection() = runComposeScreenshotLightDark("component/state/error_state_no_connection") { dark ->
        PokeTheme(dark) { ErrorStateSample(AppError.NoConnection) }
    }

    @Test
    fun errorStateNotFound() = runComposeScreenshotLightDark("component/state/error_state_not_found") { dark ->
        PokeTheme(dark) { ErrorStateSample(AppError.NotFound) }
    }

    @Test
    fun errorStateServer() = runComposeScreenshotLightDark("component/state/error_state_server") { dark ->
        PokeTheme(dark) { ErrorStateSample(AppError.Server(503)) }
    }

    @Test
    fun errorStateServerCode() = runComposeScreenshotLightDark("component/state/error_state_server_code") { dark ->
        PokeTheme(dark) { ErrorStateSample(AppError.Server(429, "rate_limited")) }
    }

    @Test
    fun errorStateUnknown() = runComposeScreenshotLightDark("component/state/error_state_unknown") { dark ->
        PokeTheme(dark) { ErrorStateSample(AppError.Unknown()) }
    }

    @Test
    fun emptyState() = runComposeScreenshotLightDark("component/state/empty_state") { dark ->
        PokeTheme(dark) { EmptyStateSample() }
    }

    @Test
    fun emptyStateMinimal() = runComposeScreenshotLightDark("component/state/empty_state_minimal") { dark ->
        PokeTheme(dark) { EmptyStateMinimalSample() }
    }

    @Test
    fun offlineBanner() = runComposeScreenshotLightDark("component/state/offline_banner") { dark ->
        PokeTheme(dark) { OfflineBannerSample() }
    }

    @Test
    fun loadMoreFooter() = runComposeScreenshotLightDark("component/state/load_more_footer") { dark ->
        PokeTheme(dark) { LoadMoreFooterSample() }
    }
}

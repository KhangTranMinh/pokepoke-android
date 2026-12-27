package com.khangtm.pokepoke.feature.inapp.impl.presentation

import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.inapp.impl.domain.model.InAppTemplate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE, fontScale = 2f)
class InAppLargeFontBannerScreenshotTest {

    @Test
    fun banner() = captureInApp("inapp_banner_large_font", InAppTemplate.BANNER, hasImage = true)
}

package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class InAppMessageBannerImageScreenshotTest {

    @Test
    fun bannerWithImage() = captureInAppMessage("inappmessage_banner_image", InAppMessageTemplate.BANNER, hasImage = true)
}

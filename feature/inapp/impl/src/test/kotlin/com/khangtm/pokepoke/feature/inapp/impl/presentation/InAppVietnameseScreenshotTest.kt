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
@Config(qualifiers = "vi-" + ScreenshotDevices.PHONE)
class InAppVietnameseScreenshotTest {

    @Test
    fun popup() = captureInApp("inapp_popup_vi", InAppTemplate.POPUP, hasImage = true, vietnamese = true)
}

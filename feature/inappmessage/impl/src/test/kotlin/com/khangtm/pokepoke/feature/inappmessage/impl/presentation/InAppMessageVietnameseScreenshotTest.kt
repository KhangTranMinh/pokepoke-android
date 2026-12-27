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
@Config(qualifiers = "vi-" + ScreenshotDevices.PHONE)
class InAppMessageVietnameseScreenshotTest {

    @Test
    fun popup() = captureInAppMessage("inappmessage_popup_vi", InAppMessageTemplate.POPUP, hasImage = true, vietnamese = true)
}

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
@Config(qualifiers = ScreenshotDevices.PHONE, fontScale = 2f)
class InAppMessageLargeFontScreenshotTest {

    @Test
    fun popup() = captureInAppMessage("inappmessage_popup_large_font", InAppMessageTemplate.POPUP, hasImage = true)
}

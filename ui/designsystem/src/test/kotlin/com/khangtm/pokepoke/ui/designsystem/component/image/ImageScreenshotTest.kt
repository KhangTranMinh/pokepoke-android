package com.khangtm.pokepoke.ui.designsystem.component.image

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
class ImageScreenshotTest {

    @Test
    fun remoteImage() = runComposeScreenshotLightDark("component/image/remote_image") { dark ->
        PokeTheme(dark) { RemoteImageSample() }
    }

    @Test
    fun mediaCard() = runComposeScreenshotLightDark("component/image/media_card") { dark ->
        PokeTheme(dark) { MediaCardSample() }
    }
}

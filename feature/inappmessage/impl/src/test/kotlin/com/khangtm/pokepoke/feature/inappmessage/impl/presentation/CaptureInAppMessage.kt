package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import com.khangtm.pokepoke.feature.inappmessage.impl.presentation.components.InAppMessageCard
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

/**
 * The card as it lies on a screen, light then dark from one activity: with an activity each, or more than two cards in
 * a class, pictures come out blank (decisions.md T21, T37).
 */
@OptIn(ExperimentalTestApi::class)
internal fun captureInAppMessage(name: String, template: InAppMessageTemplate, hasImage: Boolean, vietnamese: Boolean = false) =
    runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent {
            PokeTheme(dark) {
                val alignment = if (template == InAppMessageTemplate.POPUP) Alignment.Center else Alignment.TopCenter
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = alignment) {
                    InAppMessageCard(
                        previewMessage(template, hasImage, vietnamese), onClick = {}, onDismiss = {},
                        image = PreviewImage, modifier = Modifier.padding(PokeSpacing.lg),
                    )
                }
            }
        }
        waitForIdle()
        onRoot().captureRoboImage("${name}_light.png")
        dark = true
        waitForIdle()
        onRoot().captureRoboImage("${name}_dark.png")
    }

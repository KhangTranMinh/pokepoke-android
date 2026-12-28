package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.PreparedInAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.presentation.components.InAppMessageCard
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import java.time.Instant

internal fun previewMessage(template: InAppMessageTemplate, hasImage: Boolean, vietnamese: Boolean = false) = PreparedInAppMessage(
    InAppMessage(
        id = "m1",
        template = template,
        title = if (vietnamese) "Hết credit rồi" else "Out of credit",
        body = if (vietnamese) "Chơi quiz để kiếm thêm nhé. Trả lời đúng là được cộng ngay." else
            "Play the quiz to earn more. Every right answer adds some at once.",
        imageUrl = if (hasImage) "https://example.com/message.png" else null,
        buttonText = if (vietnamese) "Chơi quiz" else "Play quiz",
        link = "quiz",
        expiresAt = Instant.parse("2030-01-01T00:00:00Z"),
    ),
    hasImage = hasImage,
)

/** Stands in for the picture, which needs the network. */
internal val PreviewImage: @Composable (String, Modifier) -> Unit = { _, modifier ->
    Box(modifier.background(Color(0xFF7FA8C9)))
}

@PreviewLightDark
@Composable
private fun InAppMessageCardPreview() = PokeTheme {
    InAppMessageCard(previewMessage(InAppMessageTemplate.POPUP, hasImage = true), {}, {}, PreviewImage)
}

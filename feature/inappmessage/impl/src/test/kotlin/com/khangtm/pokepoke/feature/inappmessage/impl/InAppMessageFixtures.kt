package com.khangtm.pokepoke.feature.inappmessage.impl

import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import java.time.Instant

internal fun message(
    id: String = "m1",
    imageUrl: String? = null,
    link: String? = "quiz",
    expiresAt: Instant = Instant.parse("2030-01-01T00:00:00Z"),
    template: InAppMessageTemplate = InAppMessageTemplate.POPUP,
) = InAppMessage(id, template, "Title $id", "Body", imageUrl, "Go", link, expiresAt)

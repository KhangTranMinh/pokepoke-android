package com.khangtm.pokepoke.feature.inappmessage.impl.domain.model

import java.time.Instant

internal data class InAppMessage(
    val id: String,
    val template: InAppMessageTemplate,
    val title: String,
    val body: String,
    val imageUrl: String?,
    val buttonText: String,
    /** The part after `://` of a deeplink (backend `docs/api.md` §22); null = the button only closes. */
    val link: String?,
    val expiresAt: Instant,
)

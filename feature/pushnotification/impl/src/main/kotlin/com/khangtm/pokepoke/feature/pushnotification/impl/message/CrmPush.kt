package com.khangtm.pokepoke.feature.pushnotification.impl.message

/**
 * A CRM push for one user (backend `docs/api.md` §21.4). The text is already written for them. [imageUrl] null = no
 * picture, [link] null = the tap just opens the app.
 */
internal data class CrmPush(
    val messageId: String,
    val category: String,
    val title: String,
    val body: String,
    val imageUrl: String?,
    val link: String?,
)

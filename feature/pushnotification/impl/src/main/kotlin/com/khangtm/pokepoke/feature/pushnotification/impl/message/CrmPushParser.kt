package com.khangtm.pokepoke.feature.pushnotification.impl.message

internal object CrmPushParser {

    const val TYPE_CRM_MESSAGE = "crm_message"

    /** Null for another `type`, a missing key, a `messageId` that is not a UUID or an empty title. */
    fun parse(data: Map<String, String>): CrmPush? {
        if (data["type"] != TYPE_CRM_MESSAGE) return null
        val messageId = data["messageId"]?.takeIf(UUID::matches) ?: return null
        return CrmPush(
            messageId = messageId,
            category = data["category"] ?: return null,
            title = data["title"]?.takeIf { it.isNotBlank() } ?: return null,
            body = data["body"] ?: return null,
            imageUrl = (data["imageUrl"] ?: return null).trim().takeIf { it.isNotEmpty() },
            link = (data["link"] ?: return null).trim().takeIf { it.isNotEmpty() },
        )
    }

    private val UUID = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
}

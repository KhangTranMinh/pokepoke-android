package com.khangtm.pokepoke.feature.pushnotification.impl.message

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CrmPushParserTest {

    private val data = mapOf(
        "type" to "crm_message",
        "messageId" to "0190d0f2-1111-7222-8333-444455556666",
        "category" to "promotion",
        "title" to "Cart",
        "body" to "Something waits.",
        "imageUrl" to "https://example.com/a.png",
        "link" to "rewards/cart",
    )

    @Test
    fun `reads the seven keys`() {
        val push = CrmPushParser.parse(data)

        assertEquals("0190d0f2-1111-7222-8333-444455556666", push?.messageId)
        assertEquals("promotion", push?.category)
        assertEquals("Cart", push?.title)
        assertEquals("Something waits.", push?.body)
        assertEquals("https://example.com/a.png", push?.imageUrl)
        assertEquals("rewards/cart", push?.link)
    }

    @Test
    fun `an empty image or link means none`() {
        val push = CrmPushParser.parse(data + ("imageUrl" to "") + ("link" to " "))

        assertNull(push?.imageUrl)
        assertNull(push?.link)
    }

    @Test
    fun `malformed data is dropped`() {
        data.keys.forEach { key -> assertNull("without $key", CrmPushParser.parse(data - key)) }
        assertNull(CrmPushParser.parse(data + ("type" to "random_pokemon")))
        assertNull(CrmPushParser.parse(data + ("messageId" to "not-a-uuid")))
        assertNull(CrmPushParser.parse(data + ("title" to " ")))
        assertNull(CrmPushParser.parse(emptyMap()))
    }
}

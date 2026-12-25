package com.khangtm.pokepoke.feature.appupdate.impl.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionNumberTest {

    @Test
    fun `reads the three numbers and ignores a suffix`() {
        listOf("1.6.0", "1.6.0-dev", "1.6.0-beta.2", "1.6.0+601").forEach { text ->
            assertEquals(text, AppVersionNumber(1, 6, 0), parseAppVersion(text))
        }
    }

    @Test
    fun `rejects anything that is not three numbers`() {
        listOf(
            null, "", "1", "1.6", "1.6.0.1", "v1.6.0", "1.6.x", "1..0", " 1.6.0", "1.6.0 ", "-1.6.0", "1.6.0dev",
            "99999999999999999999.0.0",
        ).forEach { text -> assertNull("$text", parseAppVersion(text)) }
    }

    @Test
    fun `compares numerically component by component`() {
        val ordered = listOf(
            "0.0.0" to "0.0.1", "1.9.0" to "1.10.0", "1.6.9" to "1.6.10", "1.99.99" to "2.0.0", "9.0.0" to "10.0.0",
        )
        ordered.forEach { (lower, higher) ->
            assertTrue("$lower < $higher", parseAppVersion(lower)!! < parseAppVersion(higher)!!)
            assertTrue("$higher > $lower", parseAppVersion(higher)!! > parseAppVersion(lower)!!)
        }
        assertEquals(0, parseAppVersion("1.6.0-beta")!!.compareTo(parseAppVersion("1.6.0")!!))
    }
}

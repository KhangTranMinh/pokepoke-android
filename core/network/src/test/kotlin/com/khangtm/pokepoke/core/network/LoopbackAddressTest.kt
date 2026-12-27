package com.khangtm.pokepoke.core.network

import java.net.Inet4Address
import java.net.InetAddress
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the `preferIPv4Stack` of the test tasks: a mock server is only ever reached on 127.0.0.1. */
class LoopbackAddressTest {

    @Test
    fun `localhost resolves to IPv4 only, so no other process on the same port of IPv6 is reached`() {
        val addresses = InetAddress.getAllByName("localhost")

        assertTrue(addresses.joinToString(), addresses.all { it is Inet4Address })
    }
}

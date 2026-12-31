package com.mingliqiye.utils.network

import com.mingliqiye.utils.network.NetworkAddress.AddressVersion.IPV4
import com.mingliqiye.utils.network.NetworkAddress.AddressVersion.IPV6
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class NetworkPortTest {

    @Test
    fun acceptsFullRange() {
        assertEquals(0x0, NetworkPort(0x0).value)
        assertEquals(0xFFFF, NetworkPort(0xFFFF).value)
        assertEquals(0x50, NetworkPort.of(0x50).value)
        assertEquals(0x1BB, NetworkPort.of(0x1BB).value)
    }

    @Test
    fun rejectsOutOfRange() {
        assertFailsWith<IllegalArgumentException> { NetworkPort(-0x1) }
        assertFailsWith<IllegalArgumentException> { NetworkPort(0x10000) }
    }

    @Test
    fun equalityAndString() {
        assertEquals(NetworkPort(0x50), NetworkPort.of(0x50))
        assertEquals("80", NetworkPort(0x50).toString())
        assertNotEquals(NetworkPort(0x50), NetworkPort(0x51))
    }
}

class NetworkAddressTest {

    @Test
    fun parsesIpv4() {
        val address = NetworkAddress.of("192.168.1.1")

        assertEquals("192.168.1.1", address.value)
        assertEquals(IPV4, address.version)
    }

    @Test
    fun parsesIpv6NormalizedToLowercase() {
        val address = NetworkAddress.of("FE80::1")

        assertEquals("fe80::1", address.value)
        assertEquals(IPV6, address.version)
    }

    @Test
    fun ipv6CaseInsensitiveEquality() {
        assertEquals(NetworkAddress.of("FE80::1"), NetworkAddress.of("fe80::1"))
    }

    @Test
    fun rejectsInvalidAddresses() {
        assertFailsWith<IllegalArgumentException> { NetworkAddress.of("") }
        assertFailsWith<IllegalArgumentException> { NetworkAddress.of("256.1.1.1") }
        assertFailsWith<IllegalArgumentException> { NetworkAddress.of("1.2.3") }
        assertFailsWith<IllegalArgumentException> { NetworkAddress.of("01.2.3.4") }
        assertFailsWith<IllegalArgumentException> { NetworkAddress.of("1:2:3:4:5:6:7:8:9") }
        assertFailsWith<IllegalArgumentException> { NetworkAddress.of("gggg::1") }
        assertFailsWith<IllegalArgumentException> { NetworkAddress.of("1::2::3") }
    }
}

class NetworkEndpointTest {

    @Test
    fun parsesIpv4Endpoint() {
        val endpoint = NetworkEndpoint.of("192.168.1.1:8080")

        assertEquals(NetworkAddress.of("192.168.1.1"), endpoint.address)
        assertEquals(NetworkPort(0x1F90), endpoint.port)
        assertEquals("192.168.1.1:8080", endpoint.toString())
    }

    @Test
    fun parsesIpv6EndpointWithBrackets() {
        val endpoint = NetworkEndpoint.of("[::1]:443")

        assertEquals(NetworkAddress.of("::1"), endpoint.address)
        assertEquals(NetworkPort.of(0x1BB), endpoint.port)
        assertEquals("[::1]:443", endpoint.toString())
    }

    @Test
    fun rejectsMalformedEndpoints() {
        assertFailsWith<IllegalArgumentException> { NetworkEndpoint.of("192.168.1.1") }
        assertFailsWith<IllegalArgumentException> { NetworkEndpoint.of("192.168.1.1:") }
        assertFailsWith<IllegalArgumentException> { NetworkEndpoint.of("::1:8080") }
        assertFailsWith<IllegalArgumentException> { NetworkEndpoint.of("[::1]8080") }
        assertFailsWith<IllegalArgumentException> { NetworkEndpoint.of("host:abc") }
    }
}

package com.mingliqiye.utils.system

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SystemValueTest {

    @Test
    fun systemValuesAreAvailableOnEveryPlatform() {
        assertTrue(availableProcessors > 0x0)
        assertTrue(platformName.isNotBlank())
        assertTrue(currentTarget.isNotBlank())
        assertEquals(currentTarget, targetName)
        assertEquals(0x6, macAddressBytes.size)
        assertEquals(0x6, macAddressStringList.size)
        assertEquals(0x6, macAddressFormattedString.split(':').size)
        assertTrue(loopbackIps.isNotEmpty())
        assertTrue(loopbackIpsByList.isNotEmpty())
        assertTrue(lineSeparator.isNotEmpty())
        assertTrue(fileSeparator.isNotEmpty())
        assertTrue(pidAsString.isNotEmpty())
        assertTrue(computerName.isNotBlank())
        assertTrue(userName.isNotBlank())
    }
}

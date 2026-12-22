package com.m3u.core.foundation.royal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RoyalIdentityGeneratorTest {
    @Test
    fun `mac and device key are deterministic for same android id`() {
        val mac1 = RoyalIdentityGenerator.deriveMacAddress("9774d56d682e549c")
        val mac2 = RoyalIdentityGenerator.deriveMacAddress("  9774D56D682E549C ")
        val key1 = RoyalIdentityGenerator.deriveDeviceKey("9774d56d682e549c")
        val key2 = RoyalIdentityGenerator.deriveDeviceKey("  9774D56D682E549C ")

        assertEquals(mac1, mac2)
        assertEquals(key1, key2)
        assertTrue(RoyalIdentityGenerator.isValidMacAddress(mac1))
        assertEquals(6, key1.length)
        assertTrue(key1.all(Char::isDigit))
    }

    @Test
    fun `different seeds produce distinct identities`() {
        val macA = RoyalIdentityGenerator.deriveMacAddress("device-alpha")
        val macB = RoyalIdentityGenerator.deriveMacAddress("device-beta")
        assertNotEquals(macA, macB)
    }

    @Test
    fun `mac validation rejects malformed values`() {
        assertFalse(RoyalIdentityGenerator.isValidMacAddress(""))
        assertFalse(RoyalIdentityGenerator.isValidMacAddress("00:11:22:33:44"))
        assertFalse(RoyalIdentityGenerator.isValidMacAddress("ZZ:11:22:33:44:55"))
        assertTrue(RoyalIdentityGenerator.isValidMacAddress("02:4A:9F:1C:88:E3"))
    }
}

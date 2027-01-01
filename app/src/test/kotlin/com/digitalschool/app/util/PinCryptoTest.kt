package com.digitalschool.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinCryptoTest {

    @Test
    fun `pin hash round trip verifies`() {
        val salt = PinCrypto.newSalt()
        val hash = PinCrypto.hash("123456".toCharArray(), salt)
        assertTrue(PinCrypto.verify("123456".toCharArray(), salt, hash))
        assertFalse(PinCrypto.verify("654321".toCharArray(), salt, hash))
    }

    @Test
    fun `same pin with different salt yields different hash`() {
        val hashA = PinCrypto.hash("1111".toCharArray(), PinCrypto.newSalt())
        val hashB = PinCrypto.hash("1111".toCharArray(), PinCrypto.newSalt())
        assertNotEquals(hashA.toList(), hashB.toList())
    }

    @Test
    fun `hash length matches key length`() {
        val hash = PinCrypto.hash("0000".toCharArray(), PinCrypto.newSalt())
        assertEquals(PinCrypto.KEY_LENGTH_BITS / 8, hash.size)
    }

    @Test
    fun `recovery code format and normalisation`() {
        val code = PinCrypto.newRecoveryCode()
        assertTrue(Regex("^[A-HJ-NP-Z2-9]{4}-[A-HJ-NP-Z2-9]{4}$").matches(code))
        assertEquals("ABCD1234", PinCrypto.normalizeRecoveryCode(" abcd-1234 "))
    }

    @Test
    fun `recovery verification works with normalised input`() {
        val salt = PinCrypto.newSalt()
        val code = PinCrypto.newRecoveryCode()
        val hash = PinCrypto.hash(PinCrypto.normalizeRecoveryCode(code).toCharArray(), salt)
        assertTrue(PinCrypto.verify(PinCrypto.normalizeRecoveryCode(code.toLowerCase()).toCharArray(), salt, hash))
        assertFalse(PinCrypto.verify(PinCrypto.normalizeRecoveryCode("XXXX-YYYY").toCharArray(), salt, hash))
    }

    @Test
    fun `hex round trip`() {
        val bytes = PinCrypto.newSalt()
        assertEquals(bytes.toList(), PinCrypto.fromHex(PinCrypto.toHex(bytes)).toList())
    }

    @Test
    fun `empty inputs never verify`() {
        assertFalse(PinCrypto.verify("1234".toCharArray(), ByteArray(0), PinCrypto.hash("1234".toCharArray(), PinCrypto.newSalt())))
        assertFalse(PinCrypto.verify("1234".toCharArray(), PinCrypto.newSalt(), ByteArray(0)))
    }
}

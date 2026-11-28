package com.example

import com.example.security.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `hash produces unique salted PBKDF2 digests and verifies matching password`() {
        val hasher = PasswordHasher()
        val raw = "SecurePass#2026"

        val first = hasher.hash(raw.toCharArray())
        val second = hasher.hash(raw.toCharArray())

        assertNotEquals(first.saltHex, second.saltHex)
        assertNotEquals(first.hashHex, second.hashHex)
        assertFalse(first.hashHex.contains(raw))

        assertTrue(hasher.verify(raw.toCharArray(), first.saltHex, first.hashHex))
        assertFalse(hasher.verify("WrongPass#2026".toCharArray(), first.saltHex, first.hashHex))
    }
}

package com.example

import com.example.domain.validation.AuthValidator
import com.example.domain.validation.PasswordStrength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun `full name validation rejects blank and short values`() {
        assertFalse(AuthValidator.validateFullName("").isValid)
        assertFalse(AuthValidator.validateFullName("A").isValid)
        assertTrue(AuthValidator.validateFullName("Abdi Hassan").isValid)
        assertTrue(AuthValidator.validateFullName("Maryam O'Connor-Ali").isValid)
    }

    @Test
    fun `email validation rejects malformed emails and normalizes case`() {
        assertFalse(AuthValidator.validateEmail("").isValid)
        assertFalse(AuthValidator.validateEmail("invalid-email").isValid)
        assertFalse(AuthValidator.validateEmail("user@domain").isValid)
        assertTrue(AuthValidator.validateEmail("User.Name@mrcabaas.org").isValid)
        assertEquals("user.name@mrcabaas.org", AuthValidator.normalizeEmail("  User.Name@mrcabaas.org "))
    }

    @Test
    fun `password validation enforces complexity and computes strength`() {
        val weak = AuthValidator.validatePassword("abc")
        assertFalse(weak.isValid)
        assertEquals(PasswordStrength.WEAK, weak.strength)

        val missingSymbol = AuthValidator.validatePassword("Mrcabaas2026")
        assertFalse(missingSymbol.isValid)
        assertFalse(missingSymbol.hasSpecialChar)
        assertEquals(PasswordStrength.STRONG, missingSymbol.strength)

        val fortress = AuthValidator.validatePassword("Mrcabaas@2026")
        assertTrue(fortress.isValid)
        assertEquals(PasswordStrength.FORTRESS, fortress.strength)
    }

    @Test
    fun `confirm password matches only exact value`() {
        assertFalse(AuthValidator.validateConfirmPassword("Mrcabaas@2026", "Mrcabaas@2025").isValid)
        assertTrue(AuthValidator.validateConfirmPassword("Mrcabaas@2026", "Mrcabaas@2026").isValid)
    }
}

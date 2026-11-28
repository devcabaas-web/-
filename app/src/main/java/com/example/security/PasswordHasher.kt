package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedCredential(
    val hashHex: String,
    val saltHex: String,
    val algorithm: String = PasswordHasher.ALGORITHM,
    val iterations: Int = PasswordHasher.ITERATIONS
)

class PasswordHasher {
    private val secureRandom = SecureRandom()

    fun hash(password: CharArray): HashedCredential {
        val salt = ByteArray(SALT_BYTES).apply { secureRandom.nextBytes(this) }
        val derived = deriveKey(password, salt)
        return try {
            HashedCredential(
                hashHex = derived.toHexString(),
                saltHex = salt.toHexString()
            )
        } finally {
            password.fill('\u0000')
            derived.fill(0)
        }
    }

    fun verify(password: CharArray, saltHex: String, expectedHashHex: String): Boolean {
        val salt = saltHex.hexToByteArrayOrNull() ?: return false
        val expectedHash = expectedHashHex.hexToByteArrayOrNull() ?: return false
        val derived = deriveKey(password, salt)
        return try {
            MessageDigest.isEqual(derived, expectedHash)
        } finally {
            password.fill('\u0000')
            derived.fill(0)
        }
    }

    private fun deriveKey(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return try {
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHexString(): String =
        joinToString(separator = "") { byte -> "%02x".format(byte) }

    private fun String.hexToByteArrayOrNull(): ByteArray? {
        if (length % 2 != 0 || isEmpty()) return null
        return try {
            ByteArray(length / 2) { index ->
                substring(index * 2, index * 2 + 2).toInt(16).toByte()
            }
        } catch (_: NumberFormatException) {
            null
        }
    }

    companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val ITERATIONS = 120_000
        const val KEY_LENGTH_BITS = 256
        const val SALT_BYTES = 16
    }
}

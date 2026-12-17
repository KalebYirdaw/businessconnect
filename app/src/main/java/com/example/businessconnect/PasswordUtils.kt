package com.example.businessconnect

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Salted password hashing (PBKDF2). Old accounts that still have a plain-text
 * password stored are accepted once and upgraded to a hash on their next sign in.
 */
object PasswordUtils {

    private const val PREFIX = "pbkdf2"
    private const val ITERATIONS = 10000
    private const val KEY_BITS = 256

    private fun derive(secret: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(secret.toCharArray(), salt, iterations, KEY_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
    }

    fun hash(secret: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val key = derive(secret, salt, ITERATIONS)
        return listOf(
            PREFIX,
            ITERATIONS.toString(),
            Base64.encodeToString(salt, Base64.NO_WRAP),
            Base64.encodeToString(key, Base64.NO_WRAP)
        ).joinToString(":")
    }

    fun isLegacy(stored: String): Boolean = !stored.startsWith("$PREFIX:")

    fun verify(secret: String, stored: String): Boolean {
        if (isLegacy(stored)) return stored == secret

        val parts = stored.split(":")
        if (parts.size != 4) return false

        return try {
            val iterations = parts[1].toInt()
            val salt = Base64.decode(parts[2], Base64.NO_WRAP)
            val expected = Base64.decode(parts[3], Base64.NO_WRAP)
            MessageDigest.isEqual(expected, derive(secret, salt, iterations))
        } catch (e: Exception) {
            false
        }
    }

    /** Recovery answers are compared ignoring case and surrounding spaces. */
    fun normalizeAnswer(answer: String): String = answer.trim().lowercase()
}

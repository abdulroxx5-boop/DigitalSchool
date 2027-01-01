package com.digitalschool.app.util

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PIN and recovery-code cryptography. Modern reviewed approach: PBKDF2-HmacSHA256 with a
 * random per-secret salt and constant-time comparison. No plaintext PIN or recovery code is
 * ever stored or logged — only salted hashes.
 */
object PinCrypto {
    const val ITERATIONS = 210_000
    const val KEY_LENGTH_BITS = 256
    const val SALT_BYTES = 16
    const val ALGORITHM = "PBKDF2WithHmacSHA256"

    // Unambiguous alphabet: no I, L, O, 0, 1 — a parent transcribing by hand cannot confuse glyphs.
    private const val RECOVERY_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    fun newSalt(): ByteArray = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }

    fun hash(secret: CharArray, salt: ByteArray, iterations: Int = ITERATIONS): ByteArray {
        val spec = PBEKeySpec(secret, salt, iterations, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        val result = try {
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
        return result
    }

    fun verify(secret: CharArray, salt: ByteArray, expectedHash: ByteArray, iterations: Int = ITERATIONS): Boolean {
        if (salt.isEmpty() || expectedHash.isEmpty()) return false
        val actual = hash(secret, salt, iterations)
        return MessageDigest.isEqual(actual, expectedHash)
    }

    /** 8 characters formatted as XXXX-XXXX, generated from a secure random source. */
    fun newRecoveryCode(): String {
        val rnd = SecureRandom()
        val chars = CharArray(8) { RECOVERY_ALPHABET[rnd.nextInt(RECOVERY_ALPHABET.length)] }
        return "${chars.take(4).joinToString("")}-${chars.drop(4).joinToString("")}"
    }

    /** Normalises typed recovery input: trims, uppercases, removes separators. */
    fun normalizeRecoveryCode(input: String): String =
        input.trim().uppercase().replace(" ", "").replace("-", "")

    fun toHex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

    fun fromHex(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "Bad hex length" }
        return ByteArray(hex.length / 2) { i ->
            ((Character.digit(hex[i * 2], 16) shl 4) + Character.digit(hex[i * 2 + 1], 16)).toByte()
        }
    }
}

/**
 * Attempt lockout policy. After MAX_ATTEMPTS consecutive failures the gate locks for a fixed
 * window; lockout state is persisted so restarting the app does not bypass it.
 */
object LockoutPolicy {
    const val MAX_ATTEMPTS = 5
    const val LOCKOUT_MILLIS = 60_000L

    const val RESULT_RESET = 0L

    /** New failed-attempt count. A failure right after an expired lockout starts a fresh count. */
    fun onFail(failedAttempts: Int, wasLocked: Boolean): Int = if (wasLocked) 1 else failedAttempts + 1

    fun lockoutUntilMillis(newFailedAttempts: Int, nowMillis: Long): Long =
        if (newFailedAttempts >= MAX_ATTEMPTS) nowMillis + LOCKOUT_MILLIS else 0L

    fun onSuccess(): Int = 0

    fun secondsRemaining(lockoutUntilMillis: Long, nowMillis: Long): Int {
        val remaining = lockoutUntilMillis - nowMillis
        return if (remaining <= 0) 0 else ((remaining + 999) / 1000).toInt()
    }

    fun isLocked(lockoutUntilMillis: Long, nowMillis: Long): Boolean = lockoutUntilMillis > nowMillis
}

package com.digitalschool.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.digitalschool.app.util.LockoutPolicy
import com.digitalschool.app.util.PinCrypto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.parentSecurityDataStore by preferencesDataStore(name = "parent_security")

/**
 * Persisted parent PIN state: salted hashes only, persisted lockout so an app restart cannot
 * bypass it, and a one-time recovery code that can remove the PIN when forgotten.
 */
class ParentSecurityStore(
    private val context: Context,
    // Injectable clock so lockout expiry is testable without real-time waits; production uses wall time.
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
) {

    data class PinSnapshot(
        val hasPin: Boolean,
        val failedAttempts: Int,
        val lockoutUntilMillis: Long,
    )

    sealed interface UnlockResult {
        data object Success : UnlockResult
        data class Wrong(val attemptsLeft: Int) : UnlockResult
        data class Locked(val secondsLeft: Int) : UnlockResult
        data object InvalidRecovery : UnlockResult
    }

    private object Keys {
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_ITERS = intPreferencesKey("pin_iterations")
        val RECOVERY_SALT = stringPreferencesKey("recovery_salt")
        val RECOVERY_HASH = stringPreferencesKey("recovery_hash")
        val RECOVERY_ITERS = intPreferencesKey("recovery_iterations")
        val FAILED_ATTEMPTS = intPreferencesKey("failed_attempts")
        val LOCKOUT_UNTIL = longPreferencesKey("lockout_until")
    }

    val snapshot: Flow<PinSnapshot> = context.parentSecurityDataStore.data.map { prefs ->
        PinSnapshot(
            hasPin = prefs[Keys.PIN_HASH] != null,
            failedAttempts = prefs[Keys.FAILED_ATTEMPTS] ?: 0,
            lockoutUntilMillis = prefs[Keys.LOCKOUT_UNTIL] ?: 0L,
        )
    }

    suspend fun currentSnapshot(): PinSnapshot = snapshot.first()

    /** Sets a new PIN, returns the recovery code exactly once (plaintext only in this return value). */
    suspend fun setupPin(pin: String): String {
        require(pin.length in 4..6 && pin.all { it.isDigit() }) { "PIN must be 4-6 digits" }
        val pinSalt = PinCrypto.newSalt()
        val pinHash = PinCrypto.hash(pin.toCharArray(), pinSalt)
        val recoveryCode = PinCrypto.newRecoveryCode()
        val recoverySalt = PinCrypto.newSalt()
        val recoveryHash = PinCrypto.hash(
            PinCrypto.normalizeRecoveryCode(recoveryCode).toCharArray(),
            recoverySalt,
        )
        context.parentSecurityDataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = PinCrypto.toHex(pinSalt)
            prefs[Keys.PIN_HASH] = PinCrypto.toHex(pinHash)
            prefs[Keys.PIN_ITERS] = PinCrypto.ITERATIONS
            prefs[Keys.RECOVERY_SALT] = PinCrypto.toHex(recoverySalt)
            prefs[Keys.RECOVERY_HASH] = PinCrypto.toHex(recoveryHash)
            prefs[Keys.RECOVERY_ITERS] = PinCrypto.ITERATIONS
            prefs[Keys.FAILED_ATTEMPTS] = 0
            prefs[Keys.LOCKOUT_UNTIL] = 0L
        }
        return recoveryCode
    }

    suspend fun unlock(pin: String): UnlockResult {
        val snap = currentSnapshot()
        val now = nowMillis()
        val locked = LockoutPolicy.isLocked(snap.lockoutUntilMillis, now)
        if (locked) {
            return UnlockResult.Locked(LockoutPolicy.secondsRemaining(snap.lockoutUntilMillis, now))
        }
        val prefs = context.parentSecurityDataStore.data.first()
        val saltHex = prefs[Keys.PIN_SALT]
        val hashHex = prefs[Keys.PIN_HASH]
        val iterations = prefs[Keys.PIN_ITERS] ?: PinCrypto.ITERATIONS
        if (saltHex == null || hashHex == null) return UnlockResult.Success // no PIN set yet

        val ok = PinCrypto.verify(pin.toCharArray(), PinCrypto.fromHex(saltHex), PinCrypto.fromHex(hashHex), iterations)
        if (ok) {
            context.parentSecurityDataStore.edit { p ->
                p[Keys.FAILED_ATTEMPTS] = LockoutPolicy.onSuccess()
                p[Keys.LOCKOUT_UNTIL] = 0L
            }
            return UnlockResult.Success
        }
        // A lockout that has expired (we returned early above while still locked) restarts the
        // count: the first failure after expiry counts as attempt 1, not as a continuation.
        val wasLocked = snap.lockoutUntilMillis > 0L
        val newAttempts = LockoutPolicy.onFail(snap.failedAttempts, wasLocked = wasLocked)
        val lockUntil = LockoutPolicy.lockoutUntilMillis(newAttempts, now)
        context.parentSecurityDataStore.edit { p ->
            p[Keys.FAILED_ATTEMPTS] = newAttempts
            p[Keys.LOCKOUT_UNTIL] = lockUntil
        }
        return if (lockUntil > 0L) {
            UnlockResult.Locked(LockoutPolicy.secondsRemaining(lockUntil, now))
        } else {
            UnlockResult.Wrong(attemptsLeft = LockoutPolicy.MAX_ATTEMPTS - newAttempts)
        }
    }

    /** Recovery code unlocks by removing the PIN entirely; the parent then sets a fresh one. */
    suspend fun unlockWithRecoveryCode(input: String): UnlockResult {
        val prefs = context.parentSecurityDataStore.data.first()
        val saltHex = prefs[Keys.RECOVERY_SALT]
        val hashHex = prefs[Keys.RECOVERY_HASH]
        val iterations = prefs[Keys.RECOVERY_ITERS] ?: PinCrypto.ITERATIONS
        if (saltHex == null || hashHex == null) return UnlockResult.InvalidRecovery
        val normalized = PinCrypto.normalizeRecoveryCode(input)
        val ok = PinCrypto.verify(normalized.toCharArray(), PinCrypto.fromHex(saltHex), PinCrypto.fromHex(hashHex), iterations)
        if (!ok) return UnlockResult.InvalidRecovery
        context.parentSecurityDataStore.edit { p ->
            p.remove(Keys.PIN_SALT)
            p.remove(Keys.PIN_HASH)
            p.remove(Keys.PIN_ITERS)
            p[Keys.FAILED_ATTEMPTS] = 0
            p[Keys.LOCKOUT_UNTIL] = 0L
        }
        return UnlockResult.Success
    }
}

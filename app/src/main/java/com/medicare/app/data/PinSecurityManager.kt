package com.medicare.app.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PinSetupOutcome(
    val success: Boolean,
    val recoveryCode: String = ""
)

/**
 * Stores ONLY salted PBKDF2-HMAC-SHA256 hashes for the device-local Management PIN,
 * Security Recovery Answer, and offline Recovery Code. Never stores plaintext credentials.
 */
class PinSecurityManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val secureRandom = SecureRandom()

    fun hasPinConfigured(): Boolean {
        val hash = prefs.getString(KEY_PIN_HASH, null)
        val salt = prefs.getString(KEY_PIN_SALT, null)
        return !hash.isNullOrBlank() && !salt.isNullOrBlank()
    }

    fun getSecurityQuestionIndex(): Int =
        prefs.getInt(KEY_SECURITY_QUESTION_INDEX, 0).coerceIn(0, 2)

    fun setupPin(
        pin: String,
        securityQuestionIndex: Int,
        securityAnswer: String
    ): PinSetupOutcome {
        val trimmedPin = pin.trim()
        val trimmedAnswer = normalizeSecret(securityAnswer)
        if (trimmedPin.length < 4 || trimmedAnswer.length < 2) {
            return PinSetupOutcome(success = false)
        }

        val pinSalt = generateSalt()
        val pinHash = hashSecret(trimmedPin, pinSalt)

        val ansSalt = generateSalt()
        val ansHash = hashSecret(trimmedAnswer, ansSalt)

        val recoveryCode = generateRecoveryCode()
        val recSalt = generateSalt()
        val recHash = hashSecret(normalizeSecret(recoveryCode), recSalt)

        prefs.edit()
            .putString(KEY_PIN_SALT, Base64.encodeToString(pinSalt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(pinHash, Base64.NO_WRAP))
            .putInt(KEY_SECURITY_QUESTION_INDEX, securityQuestionIndex.coerceIn(0, 2))
            .putString(KEY_ANSWER_SALT, Base64.encodeToString(ansSalt, Base64.NO_WRAP))
            .putString(KEY_ANSWER_HASH, Base64.encodeToString(ansHash, Base64.NO_WRAP))
            .putString(KEY_RECOVERY_SALT, Base64.encodeToString(recSalt, Base64.NO_WRAP))
            .putString(KEY_RECOVERY_HASH, Base64.encodeToString(recHash, Base64.NO_WRAP))
            .commit()

        return PinSetupOutcome(success = true, recoveryCode = recoveryCode)
    }

    fun verifyPin(candidatePin: String): Boolean {
        val pin = candidatePin.trim()
        if (pin.length < 4) return false
        val saltB64 = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val hashB64 = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expected = Base64.decode(hashB64, Base64.NO_WRAP)
        val actual = hashSecret(pin, salt)
        return MessageDigest.isEqual(expected, actual)
    }

    fun changePin(currentPin: String, newPin: String): Boolean {
        if (!verifyPin(currentPin)) return false
        val cleanNew = newPin.trim()
        if (cleanNew.length < 4) return false
        val newSalt = generateSalt()
        val newHash = hashSecret(cleanNew, newSalt)
        prefs.edit()
            .putString(KEY_PIN_SALT, Base64.encodeToString(newSalt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(newHash, Base64.NO_WRAP))
            .commit()
        return true
    }

    fun resetPinWithSecurityAnswer(
        answer: String,
        newPin: String
    ): Boolean {
        val cleanNew = newPin.trim()
        if (cleanNew.length < 4) return false
        val saltB64 = prefs.getString(KEY_ANSWER_SALT, null) ?: return false
        val hashB64 = prefs.getString(KEY_ANSWER_HASH, null) ?: return false
        val normalized = normalizeSecret(answer)
        if (normalized.isBlank()) return false

        val expected = Base64.decode(hashB64, Base64.NO_WRAP)
        val actual = hashSecret(normalized, Base64.decode(saltB64, Base64.NO_WRAP))
        if (!MessageDigest.isEqual(expected, actual)) return false

        val newSalt = generateSalt()
        val newHash = hashSecret(cleanNew, newSalt)
        prefs.edit()
            .putString(KEY_PIN_SALT, Base64.encodeToString(newSalt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(newHash, Base64.NO_WRAP))
            .commit()
        return true
    }

    fun resetPinWithRecoveryCode(
        recoveryCode: String,
        newPin: String
    ): Boolean {
        val cleanNew = newPin.trim()
        if (cleanNew.length < 4) return false
        val saltB64 = prefs.getString(KEY_RECOVERY_SALT, null) ?: return false
        val hashB64 = prefs.getString(KEY_RECOVERY_HASH, null) ?: return false
        val normalized = normalizeSecret(recoveryCode)
        if (normalized.isBlank()) return false

        val expected = Base64.decode(hashB64, Base64.NO_WRAP)
        val actual = hashSecret(normalized, Base64.decode(saltB64, Base64.NO_WRAP))
        if (!MessageDigest.isEqual(expected, actual)) return false

        val newSalt = generateSalt()
        val newHash = hashSecret(cleanNew, newSalt)
        prefs.edit()
            .putString(KEY_PIN_SALT, Base64.encodeToString(newSalt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(newHash, Base64.NO_WRAP))
            .commit()
        return true
    }

    fun generateNewRecoveryCodeWithPin(currentPin: String): String? {
        if (!verifyPin(currentPin)) return null
        val newCode = generateRecoveryCode()
        val recSalt = generateSalt()
        val recHash = hashSecret(normalizeSecret(newCode), recSalt)
        prefs.edit()
            .putString(KEY_RECOVERY_SALT, Base64.encodeToString(recSalt, Base64.NO_WRAP))
            .putString(KEY_RECOVERY_HASH, Base64.encodeToString(recHash, Base64.NO_WRAP))
            .commit()
        return newCode
    }

    private fun generateSalt(): ByteArray {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes
    }

    private fun generateRecoveryCode(): String {
        val chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        val sb = StringBuilder(9)
        for (i in 0 until 8) {
            if (i == 4) sb.append('-')
            sb.append(chars[secureRandom.nextInt(chars.length)])
        }
        return sb.toString()
    }

    private fun normalizeSecret(value: String): String =
        value.trim().uppercase().replace("-", "").replace(" ", "")

    private fun hashSecret(secret: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(secret.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    companion object {
        private const val PREFS_NAME = "medimitra_pin_security"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_SECURITY_QUESTION_INDEX = "security_q_index"
        private const val KEY_ANSWER_SALT = "ans_salt"
        private const val KEY_ANSWER_HASH = "ans_hash"
        private const val KEY_RECOVERY_SALT = "recovery_salt"
        private const val KEY_RECOVERY_HASH = "recovery_hash"
        private const val PBKDF2_ITERATIONS = 100_000
        private const val HASH_BITS = 256
    }
}

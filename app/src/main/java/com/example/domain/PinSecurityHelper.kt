package com.example.domain

import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

object PinSecurityHelper {

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        val normalized = PersianUtils.toLatinDigits(pin).trim()
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBase64.toByteArray(Charsets.UTF_8))
        val hashBytes = digest.digest(normalized.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hashBytes, Base64.NO_WRAP)
    }

    fun verifyPin(candidatePin: String, saltBase64: String, expectedHash: String): Boolean {
        if (saltBase64.isEmpty() || expectedHash.isEmpty()) return false
        val candidateHash = hashPin(candidatePin, saltBase64)
        return MessageDigest.isEqual(
            candidateHash.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}

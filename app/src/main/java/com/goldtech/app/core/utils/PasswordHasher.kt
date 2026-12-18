package com.goldtech.app.core.utils

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object PasswordHasher {
    private val random = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hash(password: String, salt: String): String {
        var digest = MessageDigest.getInstance("SHA-256").digest((salt + ":" + password).toByteArray(Charsets.UTF_8))
        repeat(9_000) {
            digest = MessageDigest.getInstance("SHA-256").digest(digest + salt.toByteArray(Charsets.UTF_8))
        }
        return Base64.getEncoder().encodeToString(digest)
    }

    fun verify(password: String, salt: String, expectedHash: String): Boolean {
        val actual = hash(password, salt)
        return MessageDigest.isEqual(actual.toByteArray(), expectedHash.toByteArray())
    }
}

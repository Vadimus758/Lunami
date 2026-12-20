package com.vadimus.lunami

import java.security.MessageDigest
import kotlin.random.Random

object RecoveryKey {
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generateKey(): String {
        val chars = CharArray(12) { ALPHABET[Random.nextInt(ALPHABET.length)] }
        return "${String(chars, 0, 4)}-${String(chars, 4, 4)}-${String(chars, 8, 4)}"
    }

    fun normalize(key: String): String {
        return key.uppercase().filter { it in ALPHABET }
    }

    fun hashKey(key: String): String {
        val normalized = normalize(key)
        return MessageDigest.getInstance("SHA-256")
            .digest(normalized.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}
package com.example.ika_biskuat.network

import java.security.MessageDigest

object SecurityHelper {
    fun hashSha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
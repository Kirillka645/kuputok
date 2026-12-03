package com.kuputok.utils

import java.security.MessageDigest

object Sha256 {
    fun hash(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(value: String, hash: String): Boolean =
        hash.isNotBlank() && hash(value).equals(hash, ignoreCase = true)
}
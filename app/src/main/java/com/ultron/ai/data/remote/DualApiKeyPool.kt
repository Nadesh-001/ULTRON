package com.ultron.ai.data.remote

import java.util.concurrent.atomic.AtomicInteger

/**
 * Dual primary API key pool for Groq.
 * When both Primary Key 1 and Primary Key 2 are configured, requests are
 * distributed across both keys simultaneously (round-robin) to double effective
 * throughput and rate-limit headroom, with instant failover support.
 */
object DualApiKeyPool {

    const val PREF_API_KEY_1 = "groq_api_key"
    const val PREF_API_KEY_2 = "groq_api_key_2"

    @Volatile
    private var key1: String = ""

    @Volatile
    private var key2: String = ""

    private val counter = AtomicInteger(0)

    fun updateKeys(primary1: String, primary2: String) {
        key1 = primary1.trim()
        key2 = primary2.trim()
    }

    fun isDualActive(): Boolean = key1.isNotBlank() && key2.isNotBlank()

    /**
     * Resolves the active API key for the next request.
     * Alternates between Primary Key 1 and Primary Key 2 when both are configured.
     */
    fun resolveKey(fallbackKey: String): String {
        val k1 = key1.ifBlank { fallbackKey.trim() }
        val k2 = key2
        if (k1.isNotBlank() && k2.isNotBlank()) {
            val idx = counter.getAndIncrement() and 1
            return if (idx == 0) k1 else k2
        }
        return k1.ifBlank { k2 }
    }

    /** Returns the alternate primary key if [failedKey] hit a rate limit or error. */
    fun alternateKey(failedKey: String): String? {
        val trimmed = failedKey.trim()
        return when {
            key1.isNotBlank() && key2.isNotBlank() -> if (trimmed == key1) key2 else key1
            else -> null
        }
    }
}

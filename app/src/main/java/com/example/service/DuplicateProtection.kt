package com.example.service

import java.util.concurrent.ConcurrentHashMap

object DuplicateProtection {

    // Store recent fingerprint -> timestamp mapping
    private val recentFingerprints = ConcurrentHashMap<String, Long>()
    private const val PROTECTION_WINDOW_MS = 120_000L // 2 minutes window

    fun isDuplicate(
        packageName: String,
        amount: Double,
        notificationKey: String?,
        rawText: String
    ): Boolean {
        val now = System.currentTimeMillis()
        cleanOldFingerprints(now)

        val normalizedText = rawText.lowercase().replace(Regex("[^a-z0-9]"), "")
        val fingerprint1 = "${packageName}_${amount}_${notificationKey ?: ""}"
        val fingerprint2 = "${packageName}_${amount}_${normalizedText.take(50)}"

        if (recentFingerprints.containsKey(fingerprint1) || recentFingerprints.containsKey(fingerprint2)) {
            return true
        }

        recentFingerprints[fingerprint1] = now
        recentFingerprints[fingerprint2] = now
        return false
    }

    private fun cleanOldFingerprints(currentTime: Long) {
        val iterator = recentFingerprints.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (currentTime - entry.value > PROTECTION_WINDOW_MS) {
                iterator.remove()
            }
        }
    }

    fun clear() {
        recentFingerprints.clear()
    }
}

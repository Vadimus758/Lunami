package com.vadimus.lunami

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import kotlin.random.Random

class DeviceAuth(private val context: Context) {
    private val prefs = context.getSharedPreferences("lunami_prefs", Context.MODE_PRIVATE)

    fun getStoredId(): String? {
        val names = listOf("lunami_prefs", "device_auth", "app_prefs", "Lunami")
        val keys = listOf("hardware_id", "device_id", "my_id", "stored_id", "hw_id")
        for (name in names) {
            val p = context.getSharedPreferences(name, Context.MODE_PRIVATE)
            for (key in keys) {
                val v = p.getString(key, null)
                if (!v.isNullOrBlank()) return v
            }
        }
        return prefs.getString("hardware_id", null)
    }

    fun saveId(id: String) {
        prefs.edit().putString("hardware_id", id).apply()
    }

    @SuppressLint("HardwareIds")
    fun generateHardwareId(): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"
        val raw = "$androidId-lunami-v1"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(28)
    }

    fun generatePrettyId(): String {
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        return "$part1-$part2"
    }
}
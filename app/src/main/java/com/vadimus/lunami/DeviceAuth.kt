package com.vadimus.lunami

import android.content.Context
import android.media.MediaDrm
import android.os.Build
import android.provider.Settings
import android.util.Log
import java.security.MessageDigest
import java.util.UUID
import kotlin.random.Random

class DeviceAuth(private val context: Context) {

    private val prefs = context.getSharedPreferences("lunveil_prefs", Context.MODE_PRIVATE)

    private val drmUuids = listOf(
        UUID.fromString("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed"), // Widevine
        UUID.fromString("9a04f079-9840-4286-ab92-e65be0885f95"), // PlayReady
        UUID.fromString("e2719d58-a985-b3c9-781a-b030af78d30e")  // ClearKey
    )

    fun getHardwareId(): String {
        val saved = prefs.getString("my_hardware_id", null)
        if (saved != null) {
            Log.d("LunveilID", "Using saved ID: $saved")
            return saved
        }

        // Пытаемся получить стабильный ID из MediaDrm
        for (uuid in drmUuids) {
            try {
                val mediaDrm = MediaDrm(uuid)
                val deviceUniqueIdArray = mediaDrm.getPropertyByteArray(MediaDrm.PROPERTY_DEVICE_UNIQUE_ID)
                mediaDrm.close()
                if (deviceUniqueIdArray != null && deviceUniqueIdArray.isNotEmpty()) {
                    val hash = sha256Hex(deviceUniqueIdArray).substring(0, 16)
                    prefs.edit().putString("my_hardware_id", hash).apply()
                    Log.d("LunveilID", "MediaDrm($uuid) ID: $hash")
                    return hash
                }
            } catch (e: Exception) {
                Log.w("LunveilID", "MediaDrm($uuid) failed: ${e.message}")
            }
        }

        // Запасной вариант: ANDROID_ID + характеристики сборки
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: UUID.randomUUID().toString()
        val buildInfo = "${Build.BOARD}|${Build.BRAND}|${Build.DEVICE}|${Build.HARDWARE}|${Build.MANUFACTURER}|${Build.MODEL}|${Build.PRODUCT}"
        val raw = "$androidId|$buildInfo"
        val hash = sha256Hex(raw.toByteArray()).substring(0, 16)
        prefs.edit().putString("my_hardware_id", hash).apply()
        Log.d("LunveilID", "Fallback ID: $hash")
        return hash
    }

    private fun sha256Hex(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
            .uppercase()
    }

    fun generatePrettyId(): String {
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        return "$part1-$part2"
    }
}
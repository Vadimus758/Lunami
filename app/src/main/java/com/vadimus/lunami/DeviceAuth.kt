package com.vadimus.lunami

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import kotlin.random.Random

class DeviceAuth(private val context: Context) {
    
    // Секретный ID для привязки к железу (никому не показываем)
    fun getHardwareId(): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(androidId.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .uppercase()
        return hash.substring(0, 16) // 16 символов
    }

    // Красивый ID для отображения (например, 1234-5678)
    fun generatePrettyId(): String {
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        return "$part1-$part2"
    }
}
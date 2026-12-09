package com.vadimus.lunami

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.util.UUID
import kotlin.random.Random

class DeviceAuth(private val context: Context) {
    
    // Сохраняем ID в локальную память приложения
    private val prefs = context.getSharedPreferences("lunveil_prefs", Context.MODE_PRIVATE)

    fun getHardwareId(): String {
        // Проверяем, есть ли уже сохраненный ID
        val savedId = prefs.getString("my_hardware_id", null)
        if (savedId != null) return savedId

        // Если нет, генерируем новый на основе ANDROID_ID
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: UUID.randomUUID().toString() // Запасной вариант, если ANDROID_ID пустой

        val hash = MessageDigest.getInstance("SHA-256")
            .digest(androidId.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .uppercase()
            .substring(0, 16)

        // Сохраняем в память, чтобы при перезапуске ID не менялся
        prefs.edit().putString("my_hardware_id", hash).apply()
        
        return hash
    }

    // Генерация красивого ID для отображения
    fun generatePrettyId(): String {
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        return "$part1-$part2"
    }
}
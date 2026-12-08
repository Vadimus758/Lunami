package com.vadimus.lunami

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest

class DeviceAuth(private val context: Context) {
    // Получаем уникальный ANDROID_ID и делаем из него красивый короткий хеш (ID пользователя)
    fun getUserId(): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )
        
        // Создаем короткий ID из 8 символов (например: 7E3A-9820)
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(androidId.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .uppercase()
            .take(8)
            
        return "${hash.substring(0, 4)}-${hash.substring(4, 8)}"
    }
}
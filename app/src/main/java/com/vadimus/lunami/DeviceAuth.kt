package com.vadimus.lunami

import android.content.Context
import android.media.MediaDrm
import com.google.firebase.auth.FirebaseAuth
import java.security.MessageDigest
import java.util.UUID
import kotlin.random.Random

class DeviceAuth(private val context: Context) {

    private val prefs = context.getSharedPreferences("lunveil_prefs", Context.MODE_PRIVATE)

    // Асинхронно гарантируем, что пользователь вошёл в Firebase (или уже был)
    fun ensureAuth(onReady: () -> Unit) {
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            onReady()
        } else {
            auth.signInAnonymously()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) onReady()
                    // если ошибка сети/сервера — колбэк не вызовем, но и UI не повиснем
                }
        }
    }

    fun getHardwareId(): String {
        val savedId = prefs.getString("my_hardware_id", null)
        if (savedId != null) return savedId

        return try {
            val widevineUuid = UUID.fromString("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")
            val mediaDrm = MediaDrm(widevineUuid)
            val deviceUniqueIdArray = mediaDrm.getPropertyByteArray(MediaDrm.PROPERTY_DEVICE_UNIQUE_ID)
            mediaDrm.close()

            val hash = MessageDigest.getInstance("SHA-256")
                .digest(deviceUniqueIdArray)
                .joinToString("") { "%02x".format(it) }
                .uppercase()
                .substring(0, 16)

            prefs.edit().putString("my_hardware_id", hash).apply()
            hash
        } catch (e: Exception) {
            val androidId = android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ANDROID_ID
            ) ?: UUID.randomUUID().toString()

            val hash = MessageDigest.getInstance("SHA-256")
                .digest(androidId.toByteArray())
                .joinToString("") { "%02x".format(it) }
                .uppercase()
                .substring(0, 16)

            prefs.edit().putString("my_hardware_id", hash).apply()
            hash
        }
    }

    fun generatePrettyId(): String {
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        return "$part1-$part2"
    }
}
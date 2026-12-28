package com.vadimus.lunami

import android.content.Context

object SettingsPrefs {
    private const val PREFS = "lunami_settings_prefs"
    private const val KEY_PAUSED_AT = "paused_at_ms"

    fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getBool(context: Context, key: String, def: Boolean): Boolean =
        prefs(context).getBoolean(key, def)

    fun setBool(context: Context, key: String, value: Boolean) {
        prefs(context).edit().putBoolean(key, value).apply()
    }

    fun getString(context: Context, key: String, def: String): String =
        prefs(context).getString(key, def) ?: def

    fun setString(context: Context, key: String, value: String) {
        prefs(context).edit().putString(key, value).apply()
    }

    fun getLong(context: Context, key: String, def: Long): Long =
        prefs(context).getLong(key, def)

    fun setLong(context: Context, key: String, value: Long) {
        prefs(context).edit().putLong(key, value).apply()
    }

    fun isPinEnabled(context: Context) = getBool(context, "pin_enabled", false)
    fun setPinEnabled(context: Context, v: Boolean) = setBool(context, "pin_enabled", v)
    fun getPinCode(context: Context) = getString(context, "pin_code", "")
    fun setPinCode(context: Context, code: String) = setString(context, "pin_code", code)

    fun isBiometricEnabled(context: Context) = getBool(context, "biometric_enabled", false)
    fun setBiometricEnabled(context: Context, v: Boolean) = setBool(context, "biometric_enabled", v)

    fun getAutoLockMinutes(context: Context) = getString(context, "auto_lock_minutes", "1")
    fun setAutoLockMinutes(context: Context, v: String) = setString(context, "auto_lock_minutes", v)

    fun hideNotificationContent(context: Context) = getBool(context, "hide_notif_content", false)
    fun readReceipts(context: Context) = getBool(context, "read_receipts", true)
    fun typingIndicator(context: Context) = getBool(context, "typing_indicator", true)
    fun disappearingDefaultSeconds(context: Context) = getString(context, "disappearing_seconds", "0")
    fun preventGallerySave(context: Context) = getBool(context, "prevent_gallery_save", false)
    fun autoPlayGif(context: Context) = getBool(context, "autoplay_gif", true)
    fun swipeToReply(context: Context) = getBool(context, "swipe_reply", true)
    fun forwardIncludeMedia(context: Context) = getBool(context, "forward_include_media", true)
    fun highContrast(context: Context) = getBool(context, "high_contrast", false)
    fun fontScale(context: Context) = getString(context, "font_scale", "100")

    fun getBlockedUsers(context: Context): Set<String> =
        prefs(context).getStringSet("blocked_users", emptySet()) ?: emptySet()

    fun blockUser(context: Context, id: String) {
        val set = getBlockedUsers(context).toMutableSet()
        set.add(id)
        prefs(context).edit().putStringSet("blocked_users", set).apply()
    }

    fun unblockUser(context: Context, id: String) {
        val set = getBlockedUsers(context).toMutableSet()
        set.remove(id)
        prefs(context).edit().putStringSet("blocked_users", set).apply()
    }

    fun getPinnedChats(context: Context): Set<String> =
        prefs(context).getStringSet("pinned_chats", emptySet()) ?: emptySet()

    fun togglePinnedChat(context: Context, chatId: String) {
        val set = getPinnedChats(context).toMutableSet()
        if (!set.add(chatId)) set.remove(chatId)
        prefs(context).edit().putStringSet("pinned_chats", set).apply()
    }

    fun getArchivedChats(context: Context): Set<String> =
        prefs(context).getStringSet("archived_chats", emptySet()) ?: emptySet()

    fun toggleArchivedChat(context: Context, chatId: String) {
        val set = getArchivedChats(context).toMutableSet()
        if (!set.add(chatId)) set.remove(chatId)
        prefs(context).edit().putStringSet("archived_chats", set).apply()
    }

    fun getFavorites(context: Context, chatId: String): Set<String> =
        prefs(context).getStringSet("fav_$chatId", emptySet()) ?: emptySet()

    fun toggleFavorite(context: Context, chatId: String, msgId: String) {
        val set = getFavorites(context, chatId).toMutableSet()
        if (!set.add(msgId)) set.remove(msgId)
        prefs(context).edit().putStringSet("fav_$chatId", set).apply()
    }

    fun isLockEnabled(context: Context): Boolean {
        val pinOk = isPinEnabled(context) && getPinCode(context).length >= 4
        val bioOk = isBiometricEnabled(context)
        return pinOk || bioOk
    }

    fun markBackgroundNow(context: Context) {
        setLong(context, KEY_PAUSED_AT, System.currentTimeMillis())
    }

    fun markUnlocked(context: Context) {
        setLong(context, KEY_PAUSED_AT, 0L)
    }

    fun isLockRequiredOnResume(context: Context): Boolean {
        if (!isLockEnabled(context)) return false
        val paused = getLong(context, KEY_PAUSED_AT, 0L)
        if (paused == 0L) return true
        val minutes = getAutoLockMinutes(context).toIntOrNull() ?: 1
        return System.currentTimeMillis() - paused >= minutes * 60_000L
    }

    fun markLockedNow(context: Context) {
        setString(context, "locked_at_ms", System.currentTimeMillis().toString())
    }

    fun isLockRequiredNow(context: Context): Boolean {
        if (!isLockEnabled(context)) return false
        val minutes = getAutoLockMinutes(context).toIntOrNull() ?: 1
        val lockedAt = getString(context, "locked_at_ms", "0").toLongOrNull() ?: 0L
        if (lockedAt == 0L) return true
        return System.currentTimeMillis() - lockedAt >= minutes * 60_000L
    }
}
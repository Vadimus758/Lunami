package com.vadimus.lunami

import android.content.Context

object SettingsPrefs {
    private const val PREFS = "lunami_settings_prefs"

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

    // Блокировка
    fun isLockEnabled(context: Context): Boolean = getBool(context, "lock_enabled", false)
    fun setLockEnabled(context: Context, v: Boolean) = setBool(context, "lock_enabled", v)

    fun getLockMethod(context: Context): String = getString(context, "lock_method", "pin")
    fun setLockMethod(context: Context, v: String) = setString(context, "lock_method", v)

    fun getPinCode(context: Context): String = getString(context, "pin_code", "")
    fun setPinCode(context: Context, code: String) = setString(context, "pin_code", code)

    fun isLocked(context: Context): Boolean = getBool(context, "is_locked", false)
    fun setLocked(context: Context, v: Boolean) = setBool(context, "is_locked", v)

    fun isLockConfigured(context: Context): Boolean {
        if (!isLockEnabled(context)) return false
        return when (getLockMethod(context)) {
            "pin" -> getPinCode(context).length >= 4
            "biometric" -> true
            else -> false
        }
    }

    fun isPinEnabled(context: Context) = isLockEnabled(context) && getLockMethod(context) == "pin"
    fun setPinEnabled(context: Context, v: Boolean) {
        if (v) {
            setLockEnabled(context, true)
            setLockMethod(context, "pin")
        } else if (getLockMethod(context) == "pin") {
            setLockEnabled(context, false)
        }
    }

    fun isBiometricEnabled(context: Context) = isLockEnabled(context) && getLockMethod(context) == "biometric"
    fun setBiometricEnabled(context: Context, v: Boolean) {
        if (v) {
            setLockEnabled(context, true)
            setLockMethod(context, "biometric")
        } else if (getLockMethod(context) == "biometric") {
            setLockEnabled(context, false)
        }
    }

    fun getAutoLockMinutes(context: Context) = getString(context, "auto_lock_minutes", "1")
    fun setAutoLockMinutes(context: Context, v: String) = setString(context, "auto_lock_minutes", v)

    fun isLockRequiredOnResume(context: Context): Boolean =
        isLockEnabled(context) && isLocked(context)

    fun isLockRequiredNow(context: Context): Boolean =
        isLockEnabled(context) && isLocked(context)

    fun markBackgroundNow(context: Context) {
        if (isLockEnabled(context)) setLocked(context, true)
    }

    fun markUnlocked(context: Context) {
        setLocked(context, false)
    }

    fun markLockedNow(context: Context) {
        if (isLockEnabled(context)) setLocked(context, true)
    }

    // Уведомления и приватность
    fun hideNotificationContent(context: Context) = getBool(context, "hide_notif_content", false)
    fun readReceipts(context: Context) = getBool(context, "read_receipts", true)
    fun typingIndicator(context: Context) = getBool(context, "typing_indicator", true)
    fun disappearingDefaultSeconds(context: Context) = getString(context, "disappearing_seconds", "0")
    fun preventGallerySave(context: Context) = getBool(context, "prevent_gallery_save", false)
    fun preventScreenshots(context: Context) = getBool(context, "prevent_screenshots", false)
    fun setPreventScreenshots(context: Context, v: Boolean) = setBool(context, "prevent_screenshots", v)
    fun autoPlayGif(context: Context) = getBool(context, "autoplay_gif", true)
    fun swipeToReply(context: Context) = getBool(context, "swipe_reply", true)
    fun forwardIncludeMedia(context: Context) = getBool(context, "forward_include_media", true)
    fun highContrast(context: Context) = getBool(context, "high_contrast", false)
    fun fontScale(context: Context) = getString(context, "font_scale", "100")

    // Отображение чатов
    fun getChatDisplayMode(context: Context) = getString(context, "chat_display_mode", "standard")
    fun setChatDisplayMode(context: Context, v: String) = setString(context, "chat_display_mode", v)

    // Синхронизация образа
    fun getDefaultChatTheme(context: Context) = getString(context, "default_chat_theme", "")
    fun setDefaultChatTheme(context: Context, v: String) = setString(context, "default_chat_theme", v)

    // Заблокированные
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

    // Закреплённые и архивные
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

    // Избранное
    fun getFavorites(context: Context, chatId: String): Set<String> =
        prefs(context).getStringSet("fav_$chatId", emptySet()) ?: emptySet()

    fun toggleFavorite(context: Context, chatId: String, msgId: String) {
        val set = getFavorites(context, chatId).toMutableSet()
        if (!set.add(msgId)) set.remove(msgId)
        prefs(context).edit().putStringSet("fav_$chatId", set).apply()
    }

    // Лунный сейф
    fun getVaultChats(context: Context): Set<String> =
        prefs(context).getStringSet("vault_chats", emptySet()) ?: emptySet()

    fun toggleVaultChat(context: Context, chatId: String) {
        val set = getVaultChats(context).toMutableSet()
        if (!set.add(chatId)) set.remove(chatId)
        prefs(context).edit().putStringSet("vault_chats", set).apply()
    }

    fun getVaultPin(context: Context) = getString(context, "vault_pin", "")
    fun setVaultPin(context: Context, pin: String) = setString(context, "vault_pin", pin)
}
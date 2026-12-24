package com.vadimus.lunami

import android.content.Context
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val UI_PREFS = "lunami_ui_prefs"
private const val KEY_SHOW_STATUS = "show_status"
private const val KEY_HIDE_LAST_SEEN = "hide_last_seen"
private const val KEY_SOUND = "sound_enabled"
private const val KEY_VIBRATION = "vibration_enabled"
private const val KEY_QUIET_HOURS = "quiet_hours"
private const val KEY_AUTO_DELETE_DAYS = "auto_delete_days"

private fun genPublicId(): String {
    val part1 = (1000..9999).random()
    val part2 = (1000..9999).random()
    return "$part1-$part2"
}

private fun clearStoredDeviceId(context: Context) {
    val names = listOf("lunami_prefs", "device_auth", "app_prefs", "Lunami")
    val keys = listOf("hardware_id", "device_id", "my_id", "stored_id", "hw_id")
    for (name in names) {
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for (key in keys) editor.remove(key)
        editor.apply()
    }
}

@Composable
fun AdvancedSettingsScreen(
    myHardwareId: String,
    myPublicId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()
    val uiPrefs = remember { context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE) }

    var currentPublicId by remember(myPublicId) { mutableStateOf(myPublicId) }
    var isInvisible by remember { mutableStateOf(false) }
    var showStatus by remember { mutableStateOf(uiPrefs.getBoolean(KEY_SHOW_STATUS, true)) }
    var hideLastSeen by remember { mutableStateOf(uiPrefs.getBoolean(KEY_HIDE_LAST_SEEN, false)) }
    var soundEnabled by remember { mutableStateOf(uiPrefs.getBoolean(KEY_SOUND, true)) }
    var vibrationEnabled by remember { mutableStateOf(uiPrefs.getBoolean(KEY_VIBRATION, true)) }
    var quietHours by remember { mutableStateOf(uiPrefs.getBoolean(KEY_QUIET_HOURS, false)) }
    var autoDeleteDays by remember { mutableStateOf(uiPrefs.getInt(KEY_AUTO_DELETE_DAYS, 0)) }
    var biometricEnabled by remember { mutableStateOf(BiometricPrefs.isEnabled(context)) }
    var biometricTimeout by remember { mutableStateOf(BiometricPrefs.getTimeoutSeconds(context)) }
    var flagSecure by remember { mutableStateOf(BiometricPrefs.isFlagSecure(context)) }

    var showThemeSelection by remember { mutableStateOf(false) }
    var showDesignPreview by remember { mutableStateOf(false) }
    var showRegenKeyDialog by remember { mutableStateOf(false) }
    var newKeyToShow by remember { mutableStateOf<String?>(null) }
    var showChangeIdDialog by remember { mutableStateOf(false) }
    var showResetDeviceDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    BackHandler {
        onBack()
    }

    LaunchedEffect(myHardwareId) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { doc -> isInvisible = doc.getBoolean("isInvisible") ?: false }
    }

    if (newKeyToShow != null) {
        RecoveryKeyDisplayScreen(key = newKeyToShow!!, onDone = { newKeyToShow = null })
        return
    }
    if (showThemeSelection) {
        ThemeSelectionScreen(onBack = { showThemeSelection = false })
        return
    }
    if (showDesignPreview) {
        DesignPreviewScreen(onBack = { showDesignPreview = false })
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Настройки",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        SettingsAppearanceSection(
            onThemeClick = { showThemeSelection = true },
            onDesignPreviewClick = { showDesignPreview = true }
        )

        SettingsSecuritySection(
            context = context,
            biometricEnabled = biometricEnabled,
            onBiometricChange = { checked ->
                if (checked && !BiometricAuthHelper.isAnyAuthAvailable(context)) {
                    Toast.makeText(context, "Сначала настройте отпечаток или экран блокировки в телефоне", Toast.LENGTH_LONG).show()
                } else {
                    biometricEnabled = checked
                    BiometricPrefs.setEnabled(context, checked)
                }
            },
            biometricTimeout = biometricTimeout,
            onTimeoutChange = { newTimeout ->
                biometricTimeout = newTimeout
                BiometricPrefs.setTimeoutSeconds(context, newTimeout)
            },
            flagSecure = flagSecure,
            onFlagSecureChange = { checked ->
                flagSecure = checked
                BiometricPrefs.setFlagSecure(context, checked)
                val activity = context.findActivity()
                if (checked) activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                else activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            },
            onRegenKeyClick = { showRegenKeyDialog = true }
        )

        SettingsPrivacySection(
            isInvisible = isInvisible,
            onInvisibleChange = { checked ->
                isInvisible = checked
                db.collection("users").document(myHardwareId).set(mapOf("isInvisible" to checked), SetOptions.merge())
            },
            showStatus = showStatus,
            onShowStatusChange = { checked ->
                showStatus = checked
                uiPrefs.edit().putBoolean(KEY_SHOW_STATUS, checked).apply()
            },
            hideLastSeen = hideLastSeen,
            onHideLastSeenChange = { checked ->
                hideLastSeen = checked
                uiPrefs.edit().putBoolean(KEY_HIDE_LAST_SEEN, checked).apply()
            },
            currentPublicId = currentPublicId,
            onChangeIdClick = { showChangeIdDialog = true }
        )

        SettingsSoundSection(
            soundEnabled = soundEnabled,
            onSoundChange = { checked ->
                soundEnabled = checked
                uiPrefs.edit().putBoolean(KEY_SOUND, checked).apply()
            },
            vibrationEnabled = vibrationEnabled,
            onVibrationChange = { checked ->
                vibrationEnabled = checked
                uiPrefs.edit().putBoolean(KEY_VIBRATION, checked).apply()
            },
            quietHours = quietHours,
            onQuietHoursChange = { checked ->
                quietHours = checked
                uiPrefs.edit().putBoolean(KEY_QUIET_HOURS, checked).apply()
            }
        )

        SettingsDataSection(
            context = context,
            autoDeleteDays = autoDeleteDays,
            onAutoDeleteChange = { newDays ->
                autoDeleteDays = newDays
                uiPrefs.edit().putInt(KEY_AUTO_DELETE_DAYS, newDays).apply()
            },
            onClearCache = {
                try {
                    context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                    Toast.makeText(context, "Кэш очищен", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Ошибка очистки: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )

        SettingsAccountSection(
            currentPublicId = currentPublicId,
            onResetDeviceClick = { showResetDeviceDialog = true },
            onDeleteAccountClick = { showDeleteAccountDialog = true }
        )

        SettingsSectionCard(title = "О приложении") {
            SettingRow(title = "Lunveil", subtitle = "Версия 1.0.0 · Анонимный мессенджер", trailing = {})
        }
        Spacer(Modifier.height(24.dp))
    }

    SettingsDialogs(
        showRegenKeyDialog = showRegenKeyDialog,
        onDismissRegenKey = { showRegenKeyDialog = false },
        onConfirmRegenKey = {
            showRegenKeyDialog = false
            val key = RecoveryKey.generateKey()
            val hash = RecoveryKey.hashKey(key)
            db.collection("users").document(myHardwareId).set(mapOf("recoveryHash" to hash), SetOptions.merge())
                .addOnSuccessListener { newKeyToShow = key }
        },
        showChangeIdDialog = showChangeIdDialog,
        onDismissChangeId = { showChangeIdDialog = false },
        onConfirmChangeId = {
            showChangeIdDialog = false
            val newId = genPublicId()
            db.collection("users").document(myHardwareId).set(mapOf("publicId" to newId), SetOptions.merge())
                .addOnSuccessListener {
                    currentPublicId = newId
                    Toast.makeText(context, "Новый ID: $newId", Toast.LENGTH_LONG).show()
                    val activity = context.findActivity()
                    scope.launch { delay(600L); activity?.recreate() }
                }
        },
        showResetDeviceDialog = showResetDeviceDialog,
        onDismissResetDevice = { showResetDeviceDialog = false },
        onConfirmResetDevice = {
            showResetDeviceDialog = false
            clearStoredDeviceId(context)
            AuthManager.signOut()
            context.findActivity()?.recreate()
        },
        showDeleteAccountDialog = showDeleteAccountDialog,
        onDismissDeleteAccount = { showDeleteAccountDialog = false },
        onConfirmDeleteAccount = {
            showDeleteAccountDialog = false
            db.collection("users").document(myHardwareId).delete().addOnCompleteListener {
                clearStoredDeviceId(context)
                AuthManager.signOut()
                context.findActivity()?.recreate()
            }
        }
    )
}
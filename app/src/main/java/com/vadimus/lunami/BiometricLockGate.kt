package com.vadimus.lunami

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun BiometricLockGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var locked by remember { mutableStateOf(SettingsPrefs.isLockRequiredOnResume(context)) }
    var wasLockedAtStop by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    wasLockedAtStop = locked
                    if (!locked && SettingsPrefs.isLockEnabled(context)) {
                        SettingsPrefs.markBackgroundNow(context)
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (wasLockedAtStop) {
                        locked = true
                        wasLockedAtStop = false
                    } else {
                        val need = SettingsPrefs.isLockRequiredOnResume(context)
                        locked = need
                        if (!need) SettingsPrefs.markUnlocked(context)
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (locked && SettingsPrefs.isLockEnabled(context)) {
        AppLockScreen(onUnlocked = {
            SettingsPrefs.markUnlocked(context)
            locked = false
        })
    } else {
        content()
    }
}
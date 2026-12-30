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
    var locked by remember {
        mutableStateOf(SettingsPrefs.isLockEnabled(context) && SettingsPrefs.isLocked(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (SettingsPrefs.isLockEnabled(context)) {
                        SettingsPrefs.setLocked(context, true)
                    }
                }
                Lifecycle.Event.ON_START -> {
                    locked = SettingsPrefs.isLockEnabled(context) && SettingsPrefs.isLocked(context)
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (locked && SettingsPrefs.isLockEnabled(context)) {
        AppLockScreen(onUnlocked = {
            SettingsPrefs.setLocked(context, false)
            locked = false
        })
    } else {
        content()
    }
}
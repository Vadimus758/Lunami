package com.vadimus.lunami

import android.app.Activity
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay

enum class CrescentFingerprintState {
    IDLE,
    SCANNING,
    SUCCESS,
    ERROR
}

@Composable
fun BiometricLockGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var enabled by remember { mutableStateOf(BiometricPrefs.isEnabled(context)) }
    var locked by remember { mutableStateOf(BiometricPrefs.isEnabled(context)) }
    var wentBackgroundAt by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        val activity = context.findActivity()
        if (BiometricPrefs.isFlagSecure(context)) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    wentBackgroundAt = System.currentTimeMillis()
                }
                Lifecycle.Event.ON_START -> {
                    enabled = BiometricPrefs.isEnabled(context)
                    if (enabled && !locked && wentBackgroundAt > 0L) {
                        val timeoutMs = BiometricPrefs.getTimeoutSeconds(context) * 1000L
                        if (System.currentTimeMillis() - wentBackgroundAt >= timeoutMs) {
                            locked = true
                        }
                        wentBackgroundAt = 0L
                    } else if (enabled && !locked) {
                        wentBackgroundAt = 0L
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (enabled && locked) {
        CrescentBiometricLockScreen(onUnlocked = { locked = false })
    } else {
        content()
    }
}

@Composable
fun CrescentBiometricLockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    var state by remember { mutableStateOf(CrescentFingerprintState.IDLE) }
    var message by remember { mutableStateOf("Нажмите на полумесяц, чтобы войти") }

    val canFingerprint = remember { BiometricAuthHelper.canUseFingerprint(context) }
    val canKeyguard = remember { BiometricAuthHelper.canUseKeyguard(context) }
    val anyAuth = canFingerprint || canKeyguard

    val keyguardLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            state = CrescentFingerprintState.SUCCESS
            message = "Готово"
        } else {
            state = CrescentFingerprintState.ERROR
            message = "Подтверждение отменено"
        }
    }

    LaunchedEffect(state) {
        if (state == CrescentFingerprintState.SUCCESS) {
            delay(450L)
            onUnlocked()
        }
    }

    fun startAuth() {
        if (state == CrescentFingerprintState.SUCCESS) return
        state = CrescentFingerprintState.SCANNING
        message = "Сканирование..."

        if (canFingerprint) {
            val activity = context.findActivity()
            if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                BiometricAuthHelper.authenticateWithBiometric(
                    activity = activity,
                    onSuccess = {
                        state = CrescentFingerprintState.SUCCESS
                        message = "Готово"
                    },
                    onFailed = {
                        state = CrescentFingerprintState.ERROR
                        message = "Отпечаток не распознан. Попробуйте ещё раз."
                    },
                    onError = { err ->
                        state = CrescentFingerprintState.IDLE
                        message = err
                    }
                )
            } else {
                state = CrescentFingerprintState.ERROR
                message = "Не удалось открыть сканер"
            }
        } else if (canKeyguard) {
            val intent = BiometricAuthHelper.createKeyguardIntent(context)
            if (intent != null) keyguardLauncher.launch(intent) else {
                state = CrescentFingerprintState.ERROR
                message = "Экран блокировки недоступен"
            }
        } else {
            state = CrescentFingerprintState.ERROR
            message = "На устройстве не настроен отпечаток или экран блокировки"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF070512), Color(0xFF120B2E), Color(0xFF1B103F))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("LUNVEIL", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp)
            Spacer(Modifier.height(10.dp))
            Text("Вход защищён", color = Color(0xFFB39DDB), fontSize = 14.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(42.dp))

            CrescentFingerprintMoon(
                state = state,
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .clickable(enabled = anyAuth && state != CrescentFingerprintState.SUCCESS) {
                        startAuth()
                    }
            )

            Spacer(Modifier.height(28.dp))
            Text(
                text = message,
                color = when (state) {
                    CrescentFingerprintState.ERROR -> Color(0xFFFF6B81)
                    CrescentFingerprintState.SUCCESS -> Color(0xFF9CFFB0)
                    else -> Color(0xFFB39DDB)
                },
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(24.dp))

            if (anyAuth && state != CrescentFingerprintState.SUCCESS) {
                Button(
                    onClick = { startAuth() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C4DFF)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text(
                        if (canFingerprint) "Приложить палец" else "Подтвердить по PIN",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (!anyAuth) {
                Text(
                    text = "Добавьте отпечаток или экран блокировки в настройках телефона",
                    color = Color(0xFFFFB74D),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(12.dp))

            if (state == CrescentFingerprintState.ERROR) {
                Button(
                    onClick = {
                        state = CrescentFingerprintState.IDLE
                        message = "Нажмите на полумесяц, чтобы войти"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A1E4D)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Сбросить", color = Color(0xFFB39DDB))
                }
            }
        }
    }
}
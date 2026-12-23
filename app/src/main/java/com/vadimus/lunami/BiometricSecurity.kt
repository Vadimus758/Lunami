package com.vadimus.lunami

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CrescentFingerprintState {
    IDLE,
    SCANNING,
    SUCCESS,
    ERROR
}

object BiometricPrefs {
    private const val PREFS_NAME = "lunami_security"
    private const val KEY_ENABLED = "biometric_enabled"
    private const val KEY_TIMEOUT = "biometric_timeout_sec"
    private const val KEY_FLAG_SECURE = "flag_secure_enabled"

    fun isEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, false)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    fun getTimeoutSeconds(context: Context): Int {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_TIMEOUT, 0)
    }

    fun setTimeoutSeconds(context: Context, seconds: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_TIMEOUT, seconds)
            .apply()
    }

    fun isFlagSecure(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_FLAG_SECURE, false)
    }

    fun setFlagSecure(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_FLAG_SECURE, enabled)
            .apply()
    }
}

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

object BiometricAuthHelper {
    private const val PERMISSION_USE_BIOMETRIC = "android.permission.USE_BIOMETRIC"

    fun hasBiometricPermission(context: Context): Boolean {
        return context.checkSelfPermission(PERMISSION_USE_BIOMETRIC) ==
                PackageManager.PERMISSION_GRANTED
    }

    fun hasBiometricHardware(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val pm = context.packageManager
        return pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT) ||
                pm.hasSystemFeature(PackageManager.FEATURE_FACE) ||
                pm.hasSystemFeature(PackageManager.FEATURE_IRIS)
    }

    fun canUseFingerprint(context: Context): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                hasBiometricPermission(context) &&
                hasBiometricHardware(context)
    }

    fun canUseKeyguard(context: Context): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return km?.isDeviceSecure == true
    }

    fun isAnyAuthAvailable(context: Context): Boolean {
        return canUseFingerprint(context) || canUseKeyguard(context)
    }

    fun createKeyguardIntent(context: Context): Intent? {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            ?: return null
        return km.createConfirmDeviceCredentialIntent(
            "Lunveil",
            "Подтвердите личность для входа"
        )
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun authenticateWithBiometric(
        activity: Activity,
        onSuccess: () -> Unit,
        onFailed: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val executor = ContextCompat.getMainExecutor(activity)
            val callback = object : android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: android.hardware.biometrics.BiometricPrompt.AuthenticationResult?
                ) {
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    onFailed()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errString.toString())
                }
            }
            val prompt = android.hardware.biometrics.BiometricPrompt.Builder(activity)
                .setTitle("Lunveil")
                .setSubtitle("Приложите палец к датчику")
                .setNegativeButtonText("Отмена")
                .build()
            prompt.authenticate(
                android.hardware.biometrics.BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Lunveil")
                    .setSubtitle("Приложите палец к датчику")
                    .setNegativeButtonText("Отмена")
                    .build()
            )
        } catch (e: Exception) {
            onError(e.message ?: "Ошибка биометрии")
        }
    }
}

@Composable
fun BiometricLockGate(
    content: @Composable () -> Unit
) {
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
        CrescentBiometricLockScreen(
            onUnlocked = { locked = false }
        )
    } else {
        content()
    }
}

@Composable
fun CrescentBiometricLockScreen(
    onUnlocked: () -> Unit
) {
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
            delay(450)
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
            if (intent != null) {
                keyguardLauncher.launch(intent)
            } else {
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
                    listOf(
                        Color(0xFF070512),
                        Color(0xFF120B2E),
                        Color(0xFF1B103F)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "LUNVEIL",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Вход защищён",
                color = Color(0xFFB39DDB),
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )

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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C4DFF)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2A1E4D)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Сбросить", color = Color(0xFFB39DDB))
                }
            }
        }
    }
}

@Composable
fun CrescentFingerprintMoon(
    state: CrescentFingerprintState,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "crescent_moon")

    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scanProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan"
    )

    val accentColor = when (state) {
        CrescentFingerprintState.IDLE -> Color(0xFFB388FF)
        CrescentFingerprintState.SCANNING -> Color(0xFF7C4DFF)
        CrescentFingerprintState.SUCCESS -> Color(0xFF69F0AE)
        CrescentFingerprintState.ERROR -> Color(0xFFFF5252)
    }

    val stars = remember {
        List(26) { index ->
            val angle = index * (2.0 * PI / 26.0)
            val radiusFactor = 0.62f + (index % 5) * 0.075f
            val sizeFactor = 1.2f + (index % 3) * 0.7f
            Triple(
                cos(angle).toFloat() * radiusFactor,
                sin(angle).toFloat() * radiusFactor,
                sizeFactor
            )
        }
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.27f * pulse

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = center,
                radius = size.minDimension * 0.5f
            ),
            radius = size.minDimension * 0.5f,
            center = center
        )

        stars.forEachIndexed { idx, (dx, dy, starSize) ->
            val twinkle = if ((idx + (rotation / 30f).toInt()) % 3 == 0) 0.9f else 0.35f
            val pos = Offset(
                center.x + dx * size.minDimension * 0.5f,
                center.y + dy * size.minDimension * 0.5f
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f * twinkle),
                radius = starSize.dp.toPx() * 0.45f,
                center = pos
            )
        }

        drawCircle(
            color = accentColor.copy(alpha = 0.25f),
            radius = baseRadius * 1.75f,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )

        val outerCircle = Path().apply {
            addOval(Rect(center = center, radius = baseRadius * 1.25f))
        }
        val innerCircle = Path().apply {
            addOval(
                Rect(
                    center = Offset(
                        center.x + baseRadius * 0.42f,
                        center.y - baseRadius * 0.18f
                    ),
                    radius = baseRadius * 1.08f
                )
            )
        }
        val crescentPath = Path.combine(
            PathOperation.Difference,
            outerCircle,
            innerCircle
        )

        drawPath(
            path = crescentPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.95f),
                    accentColor.copy(alpha = 0.35f)
                ),
                start = Offset(center.x - baseRadius, center.y + baseRadius),
                end = Offset(center.x + baseRadius, center.y - baseRadius)
            )
        )

        drawPath(
            path = crescentPath,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 1.6.dp.toPx())
        )

        clipPath(crescentPath) {
            val ridgeColor = when (state) {
                CrescentFingerprintState.IDLE -> Color.White.copy(alpha = 0.38f)
                CrescentFingerprintState.SCANNING -> Color.White.copy(alpha = 0.8f)
                CrescentFingerprintState.SUCCESS -> Color(0xFF0A2E1A).copy(alpha = 0.65f)
                CrescentFingerprintState.ERROR -> Color(0xFF4A0A0A).copy(alpha = 0.75f)
            }

            val ridgeCount = 7
            for (i in 0 until ridgeCount) {
                val r = baseRadius * (0.22f + i * 0.135f)
                drawArc(
                    color = ridgeColor,
                    startAngle = 105f,
                    sweepAngle = 165f,
                    useCenter = false,
                    topLeft = Offset(
      
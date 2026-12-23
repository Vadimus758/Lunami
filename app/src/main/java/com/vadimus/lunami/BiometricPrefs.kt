package com.vadimus.lunami

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.CancellationSignal
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat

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
                .setNegativeButton(
                    "Отмена",
                    executor,
                    DialogInterface.OnClickListener { _, _ -> onError("Отменено") }
                )
                .build()

            prompt.authenticate(CancellationSignal(), executor, callback)
        } catch (e: Exception) {
            onError(e.message ?: "Ошибка биометрии")
        }
    }
}
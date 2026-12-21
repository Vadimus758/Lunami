package com.vadimus.lunami

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false

        ThemeManager.init(this)

        // Запускаем анонимный вход Firebase Auth (если ещё не вошли)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                AuthManager.signInAnonymously()
            } catch (e: Exception) {
                // Если вход не удался — приложение всё равно откроется,
                // но при попытке работы с Firestore могут быть ошибки.
                // Можно показать Toast или лог.
                android.util.Log.e("LunamiAuth", "Auto sign-in failed", e)
            }
        }

        setContent {
            val theme = ThemeManager.currentTheme
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = theme.accent,
                    onPrimary = Color.White,
                    secondary = theme.accentLight,
                    background = theme.gradient.first(),
                    onBackground = Color.White,
                    surface = theme.panel,
                    onSurface = Color.White,
                    surfaceVariant = theme.raised,
                    onSurfaceVariant = Color.White
                )
            ) {
                val gradientBrush = Brush.verticalGradient(theme.gradient)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradientBrush)
                ) {
                    MainApp()
                }
            }
        }
    }
}
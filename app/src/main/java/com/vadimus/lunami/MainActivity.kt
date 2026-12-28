package com.vadimus.lunami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeManager.init(this)
        setContent {
            LunamiTheme {
                MainApp()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        AppIconManager.commitPendingIcon(this)
    }
}
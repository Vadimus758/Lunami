package com.vadimus.lunami

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity() {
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
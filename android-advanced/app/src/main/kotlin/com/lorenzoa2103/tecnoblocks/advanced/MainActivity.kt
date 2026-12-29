package com.lorenzoa2103.tecnoblocks.advanced

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lorenzoa2103.tecnoblocks.advanced.ui.screens.ArenaAppRoot
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.TecnoBlocksArenaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // Per edge-to-edge skill: let the Clash-style bottom bar run cleanly behind nav bar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            TecnoBlocksArenaTheme {
                ArenaAppRoot(
                    onExitApp = {
                        finishAndRemoveTask()
                    },
                )
            }
        }
    }
}

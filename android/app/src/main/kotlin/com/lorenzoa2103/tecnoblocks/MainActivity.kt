package com.lorenzoa2103.tecnoblocks

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lorenzoa2103.tecnoblocks.ui.GameScreen
import com.lorenzoa2103.tecnoblocks.ui.theme.TecnoBlocksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            TecnoBlocksTheme(darkTheme = true, dynamicColor = false) {
                GameScreen(
                    onExitApp = {
                        finishAndRemoveTask()
                    },
                )
            }
        }
    }
}

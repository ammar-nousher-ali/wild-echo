package com.origo.wildecho

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.origo.wildecho.ui.ThemeMode
import com.origo.wildecho.ui.WildEchoTheme
import com.origo.wildecho.ui.ZooApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { getSharedPreferences("zoosounds", Context.MODE_PRIVATE) }
            var themeMode by remember {
                mutableStateOf(ThemeMode.fromStored(prefs.getString("theme_mode", null)))
            }
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            WildEchoTheme(darkTheme = darkTheme) {
                ZooApp(
                    themeMode = themeMode,
                    onSelectThemeMode = { selected ->
                        themeMode = selected
                        prefs.edit().putString("theme_mode", selected.name).apply()
                    },
                )
            }
        }
    }
}

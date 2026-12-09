package com.noustudio.wildecho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary=Forest, onPrimary=Color.White, background=Cream, surface=Cream, onSurface=Ink, onBackground=Ink, secondary=Color(0xFFE87A4E), primaryContainer=Color(0xFFE0EBD9), surfaceVariant=Color(0xFFF0F0E6))) {
                ZooApp()
            }
        }
    }
}

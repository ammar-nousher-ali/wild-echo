package com.noustudio.wildecho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.noustudio.wildecho.ui.WildEchoTheme
import com.noustudio.wildecho.ui.ZooApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WildEchoTheme {
                ZooApp()
            }
        }
    }
}

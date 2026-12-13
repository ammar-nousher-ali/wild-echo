package com.noustudio.wildecho.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Forest = Color(0xFF2E6F40)
val Cream = Color(0xFFFFFDF7)
val Ink = Color(0xFF24382C)
val Muted = Color(0xFF69766A)

private val WildEchoLightColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    background = Cream,
    surface = Cream,
    onSurface = Ink,
    onBackground = Ink,
    secondary = Color(0xFFE87A4E),
    primaryContainer = Color(0xFFE0EBD9),
    surfaceVariant = Color(0xFFF0F0E6),
)

@Composable
fun WildEchoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WildEchoLightColors,
        content = content,
    )
}

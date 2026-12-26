package com.origo.wildecho.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

@Immutable
data class WildEchoColors(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val primarySoft: Color,
    val background: Color,
    val surfaceCard: Color,
    val surfaceSoft: Color,
    val surfaceTint: Color,
    val navRail: Color,
    val ink: Color,
    val muted: Color,
    val border: Color,
    val warmSurface: Color,
    val warmBorder: Color,
    val warmAccent: Color,
    val errorSurface: Color,
    val errorBorder: Color,
    val errorInk: Color,
    val chipBacking: Color,
    val brandTileBg: Color,
    val profileTileBg: Color,
    val progressTrack: Color,
)

private val LightWildEchoColors = WildEchoColors(
    isDark = false,
    primary = Color(0xFF2E6F40),
    onPrimary = Color.White,
    primarySoft = Color(0xFFE4EFDE),
    background = Color(0xFFFFFDF7),
    surfaceCard = Color.White,
    surfaceSoft = Color(0xFFF3F1E8),
    surfaceTint = Color(0xFFF0F2E7),
    navRail = Color(0xFFF6F4EC),
    ink = Color(0xFF24382C),
    muted = Color(0xFF69766A),
    border = Color(0xFFE1E3D8),
    warmSurface = Color(0xFFF8EACB),
    warmBorder = Color(0xFFE7DCB7),
    warmAccent = Color(0xFFA57B21),
    errorSurface = Color(0xFFFBE7DC),
    errorBorder = Color(0xFFE7B69F),
    errorInk = Color(0xFFA84625),
    chipBacking = Color.White.copy(alpha = 0.88f),
    brandTileBg = Color(0xFF2E6F40),
    profileTileBg = Color(0xFFF1ECDD),
    progressTrack = Color(0xFFE5E9DC),
)

private val DarkWildEchoColors = WildEchoColors(
    isDark = true,
    primary = Color(0xFF6EC081),
    onPrimary = Color(0xFF0E2414),
    primarySoft = Color(0xFF213928),
    background = Color(0xFF121A14),
    surfaceCard = Color(0xFF1A251D),
    surfaceSoft = Color(0xFF202E24),
    surfaceTint = Color(0xFF1D2A21),
    navRail = Color(0xFF162019),
    ink = Color(0xFFE8F2EA),
    muted = Color(0xFF9DB0A2),
    border = Color(0xFF2D3F32),
    warmSurface = Color(0xFF2A291D),
    warmBorder = Color(0xFF44412D),
    warmAccent = Color(0xFFE8C266),
    errorSurface = Color(0xFF3A211B),
    errorBorder = Color(0xFF723F32),
    errorInk = Color(0xFFF39C7E),
    chipBacking = Color(0xFF243429).copy(alpha = 0.92f),
    brandTileBg = Color(0xFF213E29),
    profileTileBg = Color(0xFF243328),
    progressTrack = Color(0xFF2B3D30),
)

val LocalWildEchoColors = staticCompositionLocalOf { LightWildEchoColors }

/** Dynamic semantic shortcuts that automatically adapt between Light and Dark Forest themes. */
val WildEchoPalette: WildEchoColors
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current

val Forest: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.primary

val OnForest: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.onPrimary

val ForestSoft: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.primarySoft

val Cream: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.background

val SurfaceCard: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.surfaceCard

val SoftSurface: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.surfaceSoft

val TintedSurface: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.surfaceTint

val Ink: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.ink

val Muted: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.muted

val Hairline: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalWildEchoColors.current.border

/** Converts a bright light-mode pastel card color into a calm, low-glare deep-forest tint in dark mode. */
@Composable
@ReadOnlyComposable
fun themedPastel(lightPastel: Color): Color =
    if (LocalWildEchoColors.current.isDark) {
        lerp(Color(0xFF1A261E), lightPastel, 0.24f)
    } else {
        lightPastel
    }

/** Brightens dark accent colors so text and icons keep crisp contrast on dark-tinted surfaces. */
@Composable
@ReadOnlyComposable
fun themedAccent(lightAccent: Color): Color =
    if (LocalWildEchoColors.current.isDark) {
        lerp(lightAccent, Color(0xFFE8F2EA), 0.54f)
    } else {
        lightAccent
    }

private val WildEchoLightMaterial = lightColorScheme(
    primary = LightWildEchoColors.primary,
    onPrimary = LightWildEchoColors.onPrimary,
    background = LightWildEchoColors.background,
    surface = LightWildEchoColors.background,
    onSurface = LightWildEchoColors.ink,
    onBackground = LightWildEchoColors.ink,
    secondary = Color(0xFFE87A4E),
    primaryContainer = Color(0xFFE0EBD9),
    onPrimaryContainer = LightWildEchoColors.ink,
    surfaceVariant = Color(0xFFF0F0E6),
    onSurfaceVariant = LightWildEchoColors.muted,
    outline = LightWildEchoColors.border,
)

private val WildEchoDarkMaterial = darkColorScheme(
    primary = DarkWildEchoColors.primary,
    onPrimary = DarkWildEchoColors.onPrimary,
    background = DarkWildEchoColors.background,
    surface = DarkWildEchoColors.surfaceCard,
    onSurface = DarkWildEchoColors.ink,
    onBackground = DarkWildEchoColors.ink,
    secondary = Color(0xFFF09B76),
    onSecondary = Color(0xFF2B1309),
    primaryContainer = DarkWildEchoColors.primarySoft,
    onPrimaryContainer = DarkWildEchoColors.ink,
    surfaceVariant = DarkWildEchoColors.surfaceSoft,
    onSurfaceVariant = DarkWildEchoColors.muted,
    outline = DarkWildEchoColors.border,
)

@Composable
fun WildEchoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkWildEchoColors else LightWildEchoColors
    val colorScheme = if (darkTheme) WildEchoDarkMaterial else WildEchoLightMaterial

    CompositionLocalProvider(LocalWildEchoColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}

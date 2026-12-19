package com.origo.wildecho.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Material 3 width breakpoints for responsive phone, foldable, and tablet layouts.
 */
enum class WindowWidthSize {
    COMPACT,  // < 600.dp (phones)
    MEDIUM,   // 600.dp .. 839.dp (7" tablets, portrait tablets, unfolded foldables)
    EXPANDED, // >= 840.dp (10"+ landscape tablets)
}

@Composable
fun rememberWindowWidthSize(): WindowWidthSize {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp >= 840 -> WindowWidthSize.EXPANDED
        widthDp >= 600 -> WindowWidthSize.MEDIUM
        else -> WindowWidthSize.COMPACT
    }
}

@Composable
fun isTabletLayout(): Boolean = rememberWindowWidthSize() != WindowWidthSize.COMPACT

@Composable
fun isExpandedLayout(): Boolean = rememberWindowWidthSize() == WindowWidthSize.EXPANDED

/**
 * Centers content horizontally on tablets and constrains its maximum width so single-column
 * screens (mini-games, quizzes, settings) stay comfortable and never stretch awkwardly edge-to-edge.
 */
@Composable
fun AdaptiveCenteredContainer(
    maxWidth: Dp = 720.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth),
            content = content,
        )
    }
}

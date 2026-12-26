package com.origo.wildecho.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.data.Animal
import kotlinx.coroutines.launch

/**
 * Formats an animal's sound label into a playful floating voice pop (e.g., "Squawk" -> "SQUAWK!",
 * "Imagined growl" -> "GROWL!", "Wing flutter" -> "FLUTTER!").
 */
internal fun formatVoicePopLabel(rawSound: String): String {
    val cleaned = rawSound
        .replace("Imagined ", "", ignoreCase = true)
        .replace("Water ", "", ignoreCase = true)
        .replace("Wing ", "", ignoreCase = true)
        .trim()
        .ifBlank { "Hello" }
    return "${cleaned.uppercase()}!"
}

/**
 * Interactive "Tap-to-React" circular animal stage for Sound Explorer.
 * Tapping the animal triggers a gentle bounce/wiggle, expanding sound-wave rings,
 * a floating onomatopoeia speech bubble, and cycles through the animal's alternate voices.
 */
@Composable
fun LivingAnimalStage(
    animal: Animal,
    active: Boolean,
    tapCount: Int,
    clipCount: Int,
    currentClipIndex: Int,
    saved: Boolean,
    isExpanded: Boolean,
    canPlay: Boolean,
    onTapAnimal: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val stageHeight = if (isExpanded) 288.dp else 264.dp
    val circleSize = if (isExpanded) 244.dp else 218.dp
    val artSize = if (isExpanded) 258.dp else 232.dp

    // Tap-triggered spring bounce, wiggle, sound-wave ripple, and floating voice pop
    val bounceScale = remember(animal.name) { Animatable(1f) }
    val wiggleAngle = remember(animal.name) { Animatable(0f) }
    val rippleProgress = remember(animal.name) { Animatable(1f) }
    val popProgress = remember(animal.name) { Animatable(1f) }

    LaunchedEffect(tapCount) {
        if (tapCount == 0) return@LaunchedEffect

        // Alternate wiggle direction on every tap so rapid toddler taps feel lively
        val dir = if (tapCount % 2 == 1) -1f else 1f

        launch {
            bounceScale.snapTo(0.92f)
            bounceScale.animateTo(
                targetValue = 1.11f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
            )
            bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        launch {
            wiggleAngle.snapTo(0f)
            wiggleAngle.animateTo(dir * 7f, tween(90))
            wiggleAngle.animateTo(-dir * 4.5f, tween(110))
            wiggleAngle.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
        launch {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, tween(durationMillis = 820, easing = FastOutSlowInEasing))
        }
        launch {
            popProgress.snapTo(0f)
            popProgress.animateTo(1f, tween(durationMillis = 1050, easing = FastOutSlowInEasing))
        }
    }

    // Gentle living breathing pulse while audio is actively playing
    val infiniteTransition = rememberInfiniteTransition(label = "Living animal breathing")
    val idleBreath by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.032f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "Breath scale",
    )
    val playingWave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "Playing sound ring",
    )

    val combinedScale = bounceScale.value * (if (active) idleBreath else 1f)
    val voicePopLabel = remember(animal.sound) { formatVoicePopLabel(animal.sound) }
    val popHorizontalShift = if (tapCount % 2 == 1) (-42).dp else 42.dp
    val ringColor = Forest

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(stageHeight),
        contentAlignment = Alignment.Center,
    ) {
        // Concentric sound-wave rings expanding outward on tap and softly pulsing during playback
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseRadius = (circleSize.toPx() / 2f)
            val maxExpand = 58.dp.toPx()

            if (active) {
                val p1 = playingWave
                val p2 = (playingWave + 0.5f) % 1f
                listOf(p1, p2).forEach { p ->
                    drawCircle(
                        color = ringColor.copy(alpha = (1f - p) * 0.22f),
                        radius = baseRadius + maxExpand * p,
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }
            }

            if (rippleProgress.value < 1f) {
                val p = rippleProgress.value
                drawCircle(
                    color = ringColor.copy(alpha = (1f - p) * 0.42f),
                    radius = baseRadius + maxExpand * 1.15f * p,
                    style = Stroke(width = (5.dp.toPx() * (1f - p * 0.5f)).coerceAtLeast(1.5f)),
                )
                val delayedP = ((p - 0.16f) / 0.84f).coerceIn(0f, 1f)
                if (delayedP > 0f) {
                    drawCircle(
                        color = Color(0xFFE2AD39).copy(alpha = (1f - delayedP) * 0.45f),
                        radius = baseRadius + maxExpand * 0.9f * delayedP,
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }
            }
        }

        // Interactive circular animal stage
        Box(
            modifier = Modifier
                .size(artSize)
                .graphicsLayer {
                    scaleX = combinedScale
                    scaleY = combinedScale
                    rotationZ = wiggleAngle.value
                }
                .semantics {
                    contentDescription = "Tap ${animal.name} to hear its ${animal.sound}"
                }
                .clickable(
                    enabled = canPlay,
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTapAnimal()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(circleSize)
                    .background(themedPastel(animal.color), CircleShape),
            )
            AnimalArt(animal.name, Modifier.size(artSize))
        }

        // Floating onomatopoeia speech bubble ("ROAR!", "SQUAWK!", etc.)
        if (tapCount > 0 && popProgress.value < 1f) {
            val p = popProgress.value
            val popAlpha = when {
                p < 0.15f -> p / 0.15f
                p > 0.72f -> ((1f - p) / 0.28f).coerceIn(0f, 1f)
                else -> 1f
            }
            val popScale = 0.75f + 0.30f * (1f - (1f - p.coerceAtMost(0.35f) / 0.35f) * (1f - p.coerceAtMost(0.35f) / 0.35f))
            val yOffset = (-88f - p * 38f).dp

            Surface(
                color = Forest,
                contentColor = OnForest,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .offset(x = popHorizontalShift, y = yOffset)
                    .scale(popScale)
                    .alpha(popAlpha),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFF6D05A),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = voicePopLabel,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.8.sp,
                    )
                }
            }
        }

        // Subtle discoverability hint before first tap (or calm voice counter on multi-clip animals)
        AnimatedVisibility(
            visible = canPlay && (tapCount == 0 || (active && clipCount > 1)),
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(260)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 8.dp),
        ) {
            Surface(
                color = SurfaceCard.copy(alpha = 0.94f),
                shape = CircleShape,
                shadowElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = Forest,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (tapCount == 0) {
                            "Tap me!"
                        } else {
                            "Voice ${currentClipIndex + 1} of $clipCount"
                        },
                        color = Forest,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Favorite heart button
        Surface(
            color = SurfaceCard,
            shape = CircleShape,
            shadowElevation = 1.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 4.dp),
        ) {
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    if (saved) "Remove favorite" else "Save favorite",
                    tint = Forest,
                )
            }
        }
    }
}

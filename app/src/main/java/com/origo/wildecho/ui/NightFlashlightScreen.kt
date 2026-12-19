package com.origo.wildecho.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.data.Animal
import com.origo.wildecho.data.NightExpedition
import com.origo.wildecho.data.NightStageProp
import com.origo.wildecho.viewmodel.NightFlashlightUiState
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

private val NightForestBg = Color(0xFF121A14)
private val NightSurface = Color(0xFF1B271E)
private val NightText = Color(0xFFE9F2EA)
private val NightMuted = Color(0xFFA0B4A5)
private val WarmBeamGold = Color(0xFFF6D05A)

@Composable
fun NightFlashlightScreen(
    state: NightFlashlightUiState,
    isProUnlocked: Boolean,
    onSelectExpedition: (NightExpedition) -> Unit,
    onPlayClue: (Animal) -> Unit,
    onReplayClick: () -> Unit,
    onAnimalDiscovered: () -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onStopTimers: () -> Unit,
    onBack: () -> Unit,
) {
    val round = state.currentRound
    val expedition = state.expedition

    DisposableEffect(Unit) {
        onDispose { onStopTimers() }
    }

    // Plays the hidden animal's sound on round start, every 4.5s, and on Replay Sound.
    LaunchedEffect(state.clueTrigger, round?.roundNumber, expedition) {
        if (round != null && !state.isCompleted && !state.isFound) {
            onPlayClue(round.targetAnimal)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NightForestBg,
    ) {
        AdaptiveCenteredContainer(maxWidth = 760.dp) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
            ) {
            // Calm Low-Glare Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Play",
                        tint = NightText,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Night Safari Flashlight",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = NightText,
                    )
                    Text(
                        text = if (state.isCompleted) {
                            "Sweet dreams · 6 friends found"
                        } else {
                            "Night ${(round?.roundNumber ?: 1)} of ${state.totalRounds} · ${expedition.label}"
                        },
                        fontSize = 12.sp,
                        color = NightMuted,
                    )
                }
                if (!state.isCompleted) {
                    FilledTonalButton(
                        onClick = onReplayClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = NightSurface,
                            contentColor = WarmBeamGold,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Replay sound",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Replay", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    IconButton(onClick = onPlayAgain) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Play again", tint = WarmBeamGold)
                    }
                }
            }

            // Expedition Chips (Backyard Night Free; Deep Jungle & Midnight Ocean Pro)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 6.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NightExpedition.entries.forEach { option ->
                    val isSelected = option == expedition
                    val isLocked = option.isPro && !isProUnlocked
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectExpedition(option) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(option.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                if (isLocked) {
                                    Spacer(Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Pro locked",
                                        tint = if (isSelected) NightForestBg else WarmBeamGold,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        },
                        modifier = Modifier.heightIn(min = 44.dp),
                        shape = RoundedCornerShape(22.dp),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFF2D4032),
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarmBeamGold,
                            selectedLabelColor = NightForestBg,
                            containerColor = NightSurface,
                            labelColor = NightText,
                        ),
                    )
                }
            }

            // 6-Round Calm Discovery Dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (i in 0 until state.totalRounds) {
                    val found = state.foundAnimals.getOrNull(i)
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (found != null) 30.dp else 10.dp)
                            .clip(CircleShape)
                            .background(if (found != null) found.color else Color(0xFF2B3D30)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (found != null) {
                            AnimalArt(name = found.name, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            if (state.isCompleted) {
                NightSafariSummaryCard(
                    expedition = expedition,
                    foundAnimals = state.foundAnimals,
                    isProUnlocked = isProUnlocked,
                    onPlayAgain = onPlayAgain,
                    onSelectExpedition = onSelectExpedition,
                    modifier = Modifier.weight(1f),
                )
            } else if (round != null) {
                // Full-bleed Dark Night Flashlight Stage
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (expedition == NightExpedition.MIDNIGHT_OCEAN) {
                                Color(0xFF10222A)
                            } else {
                                Color(0xFF18261C)
                            },
                        ),
                ) {
                    val density = LocalDensity.current
                    val stageWidthPx = with(density) { maxWidth.toPx() }
                    val stageHeightPx = with(density) { maxHeight.toPx() }
                    val beamRadiusPx = with(density) { 110.dp.toPx() }
                    val discoveryThresholdPx = with(density) { 64.dp.toPx() }
                    val animalSizeDp = 112.dp
                    val animalSizePx = with(density) { animalSizeDp.toPx() }

                    val targetCenter = Offset(
                        x = stageWidthPx * round.targetXFraction,
                        y = stageHeightPx * round.targetYFraction,
                    )

                    // Flashlight center resets gently to the center-bottom at each new round.
                    var beamCenter by remember(round.roundNumber, expedition) {
                        mutableStateOf(Offset(stageWidthPx * 0.5f, stageHeightPx * 0.78f))
                    }

                    val distanceToTarget = hypot(
                        (beamCenter.x - targetCenter.x).toDouble(),
                        (beamCenter.y - targetCenter.y).toDouble(),
                    ).toFloat()
                    val isHoveringTarget = !state.isFound && distanceToTarget < discoveryThresholdPx

                    // Hold beam directly over hidden animal for 500ms to gently discover it.
                    LaunchedEffect(isHoveringTarget, round.roundNumber, state.isFound) {
                        if (isHoveringTarget && !state.isFound) {
                            delay(500L)
                            onAnimalDiscovered()
                        }
                    }

                    // Gentle wave/bounce animation once discovered.
                    val celebrateScale = remember(round.roundNumber) { Animatable(1f) }
                    val celebrateTilt = remember(round.roundNumber) { Animatable(0f) }
                    LaunchedEffect(state.isFound, round.roundNumber) {
                        if (state.isFound) {
                            celebrateScale.animateTo(1.16f, tween(260))
                            for (angle in listOf(-8f, 8f, -5f, 5f, 0f)) {
                                celebrateTilt.animateTo(angle, tween(140))
                            }
                            celebrateScale.animateTo(1.06f, tween(280))
                        }
                    }

                    // Smoothly illuminate the whole night stage once discovered.
                    val darknessAlpha by animateFloatAsState(
                        targetValue = if (state.isFound) 0f else 1f,
                        animationSpec = tween(durationMillis = 750),
                        label = "Night mask illumination",
                    )

                    val rippleTransition = rememberInfiniteTransition(label = "Directional ripple hint")
                    val rippleProgress by rippleTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Restart),
                        label = "Ripple progress",
                    )

                    // 1. Subtle Night Scenery (stars, moon, silhouettes, decoy bushes/rocks)
                    NightBackdropCanvas(
                        expedition = expedition,
                        decoys = round.decoys,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // 2. Hidden Target Animal placed at randomized safe coordinates
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (targetCenter.x - animalSizePx / 2f).roundToInt(),
                                    y = (targetCenter.y - animalSizePx / 2f).roundToInt(),
                                )
                            }
                            .size(animalSizeDp)
                            .scale(celebrateScale.value)
                            .rotate(celebrateTilt.value),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (state.isFound) {
                            Box(
                                modifier = Modifier
                                    .size(animalSizeDp)
                                    .background(WarmBeamGold.copy(alpha = 0.22f), CircleShape),
                            )
                        }
                        AnimalArt(
                            name = round.targetAnimal.name,
                            modifier = Modifier.size(animalSizeDp - 8.dp),
                        )
                    }

                    // 3. Radial Flashlight Spotlight Mask (drag or tap anywhere on stage)
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(round.roundNumber, state.isFound) {
                                detectDragGestures(
                                    onDragStart = { startOffset ->
                                        beamCenter = startOffset
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        beamCenter = Offset(
                                            x = (beamCenter.x + dragAmount.x).coerceIn(0f, stageWidthPx),
                                            y = (beamCenter.y + dragAmount.y).coerceIn(0f, stageHeightPx),
                                        )
                                    },
                                )
                            }
                            .pointerInput(round.roundNumber, state.isFound) {
                                detectTapGestures { tapOffset ->
                                    beamCenter = tapOffset
                                    if (!state.isFound) {
                                        val tapDist = hypot(
                                            (tapOffset.x - targetCenter.x).toDouble(),
                                            (tapOffset.y - targetCenter.y).toDouble(),
                                        )
                                        if (tapDist < discoveryThresholdPx) {
                                            onAnimalDiscovered()
                                        }
                                    }
                                }
                            },
                    ) {
                        if (darknessAlpha > 0.01f) {
                            val spotlightBrush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0x18F6D05A).copy(alpha = 0.14f * darknessAlpha),
                                    0.58f to Color(0x38121A14).copy(alpha = 0.24f * darknessAlpha),
                                    0.86f to NightForestBg.copy(alpha = 0.90f * darknessAlpha),
                                    1.0f to NightForestBg.copy(alpha = 0.96f * darknessAlpha),
                                ),
                                center = beamCenter,
                                radius = beamRadiusPx,
                            )
                            drawRect(brush = spotlightBrush)

                            // Soft warm golden beam rim so the flashlight feels tactile.
                            drawCircle(
                                color = WarmBeamGold.copy(
                                    alpha = (if (isHoveringTarget) 0.55f else 0.22f) * darknessAlpha,
                                ),
                                radius = beamRadiusPx * 0.72f,
                                center = beamCenter,
                                style = Stroke(width = if (isHoveringTarget) 5f else 2.5f),
                            )
                        }

                        // Subtle directional ripple hint after 10 seconds without finding the animal.
                        if (state.showRippleHint && !state.isFound) {
                            val r = 24f + rippleProgress * 96f
                            drawCircle(
                                color = WarmBeamGold.copy(alpha = (1f - rippleProgress) * 0.45f),
                                radius = r,
                                center = targetCenter,
                                style = Stroke(width = 3.5f),
                            )
                        }
                    }

                    // Bottom Overlay Caption inside the Night Stage
                    Surface(
                        color = NightForestBg.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(14.dp),
                    ) {
                        Text(
                            text = if (state.isFound) {
                                "You found the ${round.targetAnimal.name} in ${expedition.scenePhrase}!"
                            } else if (isHoveringTarget) {
                                "Hold steady… someone is right there!"
                            } else {
                                "Slide your flashlight slowly across the dark to find who you hear."
                            },
                            color = if (state.isFound) WarmBeamGold else NightText,
                            fontSize = 13.sp,
                            fontWeight = if (state.isFound) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }

                // Calm Bottom Action Row
                Spacer(Modifier.height(14.dp))
                if (state.isFound) {
                    Button(
                        onClick = onNextRound,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmBeamGold,
                            contentColor = NightForestBg,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp)
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(
                            text = if (round.roundNumber >= state.totalRounds) "Goodnight Summary" else "Next Night Friend",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                } else {
                    Text(
                        text = if (state.showRippleHint) {
                            "Follow the soft golden glow…"
                        } else {
                            "Tip: Hold the light on the animal or tap it once you spot it."
                        },
                        color = NightMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun NightBackdropCanvas(
    expedition: NightExpedition,
    decoys: List<NightStageProp>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle calm night stars / ocean bioluminescent sparkles
        val starPositions = listOf(
            0.12f to 0.10f, 0.28f to 0.08f, 0.46f to 0.14f,
            0.68f to 0.09f, 0.84f to 0.15f, 0.22f to 0.24f,
            0.78f to 0.28f, 0.56f to 0.06f,
        )
        starPositions.forEachIndexed { idx, (sx, sy) ->
            drawCircle(
                color = WarmBeamGold.copy(alpha = if (idx % 2 == 0) 0.35f else 0.20f),
                radius = if (idx % 2 == 0) 3.5f else 2.2f,
                center = Offset(w * sx, h * sy),
            )
        }

        // Soft glowing moon in upper corner
        drawCircle(
            color = WarmBeamGold.copy(alpha = 0.22f),
            radius = 24f,
            center = Offset(w * 0.85f, h * 0.11f),
        )

        // Subtle tree or kelp silhouettes along the horizon
        val silhouetteColor = if (expedition == NightExpedition.MIDNIGHT_OCEAN) {
            Color(0xFF1A3540)
        } else {
            Color(0xFF203325)
        }
        val hills = Path().apply {
            moveTo(0f, h * 0.80f)
            quadraticTo(w * 0.28f, h * 0.70f, w * 0.54f, h * 0.78f)
            quadraticTo(w * 0.78f, h * 0.85f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hills, silhouetteColor)

        // 2 Decoy environmental bushes / smooth rocks hidden in the night scene
        decoys.forEach { prop ->
            val cx = w * prop.xFraction
            val cy = h * prop.yFraction
            if (prop.isRock) {
                // Smooth rounded night boulder
                drawOval(
                    color = Color(0xFF3A4942),
                    topLeft = Offset(cx - 46f, cy - 28f),
                    size = Size(92f, 56f),
                )
                drawOval(
                    color = Color(0xFF4C5E56),
                    topLeft = Offset(cx - 34f, cy - 22f),
                    size = Size(54f, 26f),
                )
            } else {
                // Soft layered night bush / coral cluster
                val bushColor = if (expedition == NightExpedition.MIDNIGHT_OCEAN) {
                    Color(0xFF2D5D6B)
                } else {
                    Color(0xFF2B4D33)
                }
                val bushLight = if (expedition == NightExpedition.MIDNIGHT_OCEAN) {
                    Color(0xFF3E7A8A)
                } else {
                    Color(0xFF3B6644)
                }
                drawCircle(bushColor, radius = 34f, center = Offset(cx - 24f, cy + 6f))
                drawCircle(bushColor, radius = 34f, center = Offset(cx + 24f, cy + 6f))
                drawCircle(bushLight, radius = 38f, center = Offset(cx, cy - 8f))
            }
        }
    }
}

@Composable
private fun NightSafariSummaryCard(
    expedition: NightExpedition,
    foundAnimals: List<Animal>,
    isProUnlocked: Boolean,
    onPlayAgain: () -> Unit,
    onSelectExpedition: (NightExpedition) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = NightSurface),
        border = BorderStroke(1.dp, Color(0xFF2E4334)),
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Bedtime,
                contentDescription = null,
                tint = WarmBeamGold,
                modifier = Modifier.size(64.dp),
            )
            Text(
                text = "Sweet Night Discoveries",
                fontSize = 25.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = NightText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = "You spotted all ${foundAnimals.size} sleepy friends in ${expedition.scenePhrase}.",
                fontSize = 14.sp,
                color = NightMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
            )

            foundAnimals.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { animal ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(animal.color),
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimalArt(name = animal.name, modifier = Modifier.size(46.dp))
                            }
                            Text(
                                text = animal.name,
                                fontSize = 11.sp,
                                color = NightText,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmBeamGold,
                    contentColor = NightForestBg,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(17.dp),
            ) {
                Text("Explore Again", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            val others = NightExpedition.entries.filter { it != expedition }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                others.forEach { next ->
                    val locked = next.isPro && !isProUnlocked
                    OutlinedButton(
                        onClick = { onSelectExpedition(next) },
                        border = BorderStroke(1.dp, Color(0xFF3D5645)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NightText),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        if (locked) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = WarmBeamGold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(next.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

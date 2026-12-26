package com.origo.wildecho.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.Animal
import com.origo.wildecho.data.HideAndSeekScene
import com.origo.wildecho.viewmodel.HideAndSeekUiState
import kotlin.math.roundToInt

@Composable
fun HideAndSeekScreen(
    state: HideAndSeekUiState,
    audio: SoundEngine,
    isProUnlocked: Boolean,
    onSelectScene: (HideAndSeekScene) -> Unit,
    onPlayClue: (Animal) -> Unit,
    onReplayClueClick: () -> Unit,
    onSpotTapped: (Int) -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit,
) {
    val round = state.currentRound
    val scene = state.scene

    // Play the hidden target animal's clue automatically on round start or Replay Clue tap.
    LaunchedEffect(state.clueTrigger, round?.roundNumber, scene) {
        if (round != null && !state.isCompleted && !state.isRevealed) {
            onPlayClue(round.targetAnimal)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Play")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Who's Hiding?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Ink,
                )
                Text(
                    text = if (state.isCompleted) {
                        "All ${state.totalRounds} animals discovered!"
                    } else {
                        "Round ${(round?.roundNumber ?: 1)} of ${state.totalRounds} · ${scene.label}"
                    },
                    fontSize = 12.sp,
                    color = Muted,
                )
            }
            IconButton(onClick = onPlayAgain) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Restart session", tint = Forest)
            }
        }

        // Scene Filter Chips (Sunny Meadow Free; Night Jungle & Ocean Reef Pro)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HideAndSeekScene.entries.forEach { option ->
                val isSelected = option == scene
                val isLocked = option.isPro && !isProUnlocked
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectScene(option) },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(option.label, fontWeight = FontWeight.SemiBold)
                            if (isLocked) {
                                Spacer(Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Pro locked",
                                    tint = if (isSelected) OnForest else WildEchoPalette.warmAccent,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Hairline,
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Forest,
                        selectedLabelColor = OnForest,
                        containerColor = Cream,
                    ),
                )
            }
        }

        // Mini Discovery Badge Strip (10 slots at the top)
        DiscoveryBadgeStrip(
            foundAnimals = state.foundAnimals,
            totalSlots = state.totalRounds,
        )

        Spacer(Modifier.height(14.dp))

        if (state.isCompleted) {
            HideAndSeekSummaryCard(
                scene = scene,
                foundAnimals = state.foundAnimals,
                isProUnlocked = isProUnlocked,
                onPlayAgain = onPlayAgain,
                onTryScene = onSelectScene,
            )
        } else if (round != null) {
            val isCluePlaying = audio.current == round.targetAnimal.name && audio.playing
            val stageBg = if (scene.isDarkScene) scene.stageBackground else themedPastel(scene.stageBackground)
            val stageTextColor = if (scene.isDarkScene) Color(0xFFE9F2EA) else Ink
            val stageMutedColor = if (scene.isDarkScene) Color(0xFFA3B8A8) else Muted

            // Replay Clue Bar + Stage Card
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = stageBg),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (round.isSubtleHintRound) "EAR LISTENING ROUND" else "LISTEN & PEEK",
                                fontSize = 10.sp,
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (scene.isDarkScene) Color(0xFFF6D05A) else Forest,
                            )
                            Text(
                                text = if (state.isRevealed) {
                                    "You found the ${round.targetAnimal.name}!"
                                } else {
                                    "Who is hiding in the ${scene.label}?"
                                },
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = stageTextColor,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        FilledTonalButton(
                            onClick = onReplayClueClick,
                            shape = CircleShape,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Replay clue",
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Replay Clue", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Waveform(
                        playing = isCluePlaying,
                        color = if (scene.isDarkScene) Color(0xFFF6D05A) else Forest,
                        modifier = Modifier
                            .padding(top = 10.dp, bottom = 14.dp)
                            .width(120.dp)
                            .height(22.dp),
                    )

                    // 3 Layered Hiding Spots (2 on top row, 1 centered below for generous touch targets)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HidingSpotTile(
                            scene = scene,
                            animal = round.spots[0],
                            isTarget = round.targetIndex == 0,
                            isRevealed = state.isRevealed && round.targetIndex == 0,
                            isCheckedEmpty = 0 in state.checkedDecoyIndices,
                            subtleRustle = round.isSubtleHintRound,
                            clueTrigger = state.clueTrigger,
                            onClick = { onSpotTapped(0) },
                            modifier = Modifier.weight(1f),
                        )
                        HidingSpotTile(
                            scene = scene,
                            animal = round.spots[1],
                            isTarget = round.targetIndex == 1,
                            isRevealed = state.isRevealed && round.targetIndex == 1,
                            isCheckedEmpty = 1 in state.checkedDecoyIndices,
                            subtleRustle = round.isSubtleHintRound,
                            clueTrigger = state.clueTrigger,
                            onClick = { onSpotTapped(1) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        HidingSpotTile(
                            scene = scene,
                            animal = round.spots[2],
                            isTarget = round.targetIndex == 2,
                            isRevealed = state.isRevealed && round.targetIndex == 2,
                            isCheckedEmpty = 2 in state.checkedDecoyIndices,
                            subtleRustle = round.isSubtleHintRound,
                            clueTrigger = state.clueTrigger,
                            onClick = { onSpotTapped(2) },
                            modifier = Modifier.fillMaxWidth(0.54f),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = state.feedbackMessage
                            ?: if (round.isSubtleHintRound) {
                                "Listen extra closely—only a tiny rustle now!"
                            } else {
                                "Tap the hiding spot where you hear the animal."
                            },
                        color = if (state.feedbackMessage != null) {
                            if (scene.isDarkScene) Color(0xFFF6D05A) else Forest
                        } else {
                            stageMutedColor
                        },
                        fontWeight = if (state.feedbackMessage != null) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (state.isRevealed) {
                Button(
                    onClick = onNextRound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 24.dp)
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Text(
                        text = if (round.roundNumber >= state.totalRounds) "See Discoveries" else "Next Hiding Spot",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            } else {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DiscoveryBadgeStrip(
    foundAnimals: List<Animal>,
    totalSlots: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until totalSlots) {
            val found = foundAnimals.getOrNull(i)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (found != null) themedPastel(found.color) else SoftSurface),
                contentAlignment = Alignment.Center,
            ) {
                if (found != null) {
                    AnimalArt(name = found.name, modifier = Modifier.size(28.dp))
                } else {
                    Text(
                        text = "${i + 1}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun HidingSpotTile(
    scene: HideAndSeekScene,
    animal: Animal,
    isTarget: Boolean,
    isRevealed: Boolean,
    isCheckedEmpty: Boolean,
    subtleRustle: Boolean,
    clueTrigger: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wiggleRotation = remember { Animatable(0f) }
    val wiggleScale = remember { Animatable(1f) }

    // Visual rustle on the target hiding spot (softer in Rounds 6–10).
    LaunchedEffect(clueTrigger, isTarget, isRevealed) {
        if (isTarget && !isRevealed) {
            val maxAngle = if (subtleRustle) 2.2f else 7.0f
            val peakScale = if (subtleRustle) 1.02f else 1.07f
            wiggleScale.animateTo(peakScale, tween(110))
            for (angle in listOf(-maxAngle, maxAngle, -maxAngle * 0.6f, maxAngle * 0.6f, 0f)) {
                wiggleRotation.animateTo(angle, tween(80))
            }
            wiggleScale.animateTo(1f, tween(120))
        } else {
            wiggleRotation.snapTo(0f)
            wiggleScale.snapTo(1f)
        }
    }

    val revealProgress by animateFloatAsState(
        targetValue = if (isRevealed) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "Spot reveal",
    )

    val animalScale = 0.55f + 0.45f * revealProgress
    val coverAlpha = (1f - revealProgress).coerceIn(0f, 1f)
    val coverSlidePx = (revealProgress * 90f).roundToInt()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = when {
            isRevealed -> themedPastel(animal.color)
            scene.isDarkScene -> Color(0xFF1B271E)
            else -> WildEchoPalette.chipBacking.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            width = if (isRevealed) 2.dp else 1.dp,
            color = when {
                isRevealed -> Forest
                isCheckedEmpty -> WildEchoPalette.errorInk.copy(alpha = 0.55f)
                scene.isDarkScene -> Color(0xFF2D4132)
                else -> Hairline
            },
        ),
        modifier = modifier
            .height(152.dp)
            .clickable(enabled = !isRevealed, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Revealed Animal Illustration & Name
            if (revealProgress > 0.05f) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(animalScale)
                        .alpha(revealProgress),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    AnimalArt(
                        name = animal.name,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                    Text(
                        text = animal.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Stylized Hiding Spot Cover (slides apart & fades when revealed)
            if (coverAlpha > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (isCheckedEmpty) coverAlpha * 0.48f else coverAlpha)
                        .scale(wiggleScale.value)
                        .rotate(wiggleRotation.value),
                    contentAlignment = Alignment.Center,
                ) {
                    // Left & right halves separate smoothly during reveal.
                    HidingSpotArt(
                        scene = scene,
                        modifier = Modifier
                            .fillMaxSize()
                            .offset { IntOffset(-coverSlidePx / 2, 0) },
                    )
                    if (isCheckedEmpty) {
                        Surface(
                            color = WildEchoPalette.chipBacking,
                            shape = CircleShape,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        ) {
                            Text(
                                text = "Empty",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Muted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Flat vector hiding spots matching Wild Echo's eyeless Canvas aesthetic. */
@Composable
private fun HidingSpotArt(
    scene: HideAndSeekScene,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseColor = scene.spotPrimaryColor
        val lightColor = scene.spotHighlightColor

        // Soft ground shadow
        drawOval(
            color = Color(0x22000000),
            topLeft = Offset(w * 0.12f, h * 0.78f),
            size = Size(w * 0.76f, h * 0.13f),
        )

        when (scene) {
            HideAndSeekScene.SUNNY_MEADOW -> {
                // Layered rounded golden haystack
                val mound = Path().apply {
                    moveTo(w * 0.14f, h * 0.82f)
                    cubicTo(w * 0.14f, h * 0.28f, w * 0.32f, h * 0.18f, w * 0.50f, h * 0.18f)
                    cubicTo(w * 0.68f, h * 0.18f, w * 0.86f, h * 0.28f, w * 0.86f, h * 0.82f)
                    close()
                }
                drawPath(mound, baseColor)
                drawOval(lightColor, Offset(w * 0.24f, h * 0.26f), Size(w * 0.52f, h * 0.44f))
                // Gentle straw lines
                for (i in 0..3) {
                    val y = h * (0.42f + i * 0.10f)
                    drawLine(
                        color = Color(0xFFB58632),
                        start = Offset(w * (0.28f + (i % 2) * 0.08f), y),
                        end = Offset(w * (0.64f + (i % 2) * 0.06f), y - h * 0.03f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            HideAndSeekScene.NIGHT_JUNGLE -> {
                // Layered leafy forest bush
                drawCircle(baseColor, radius = w * 0.25f, center = Offset(w * 0.30f, h * 0.62f))
                drawCircle(baseColor, radius = w * 0.25f, center = Offset(w * 0.70f, h * 0.62f))
                drawCircle(lightColor, radius = w * 0.29f, center = Offset(w * 0.50f, h * 0.48f))
                drawOval(baseColor, Offset(w * 0.14f, h * 0.55f), Size(w * 0.72f, h * 0.30f))
                // Subtle firefly dots
                drawCircle(Color(0xFFF6D05A), radius = 4f, center = Offset(w * 0.34f, h * 0.42f))
                drawCircle(Color(0xFFF6D05A), radius = 3.5f, center = Offset(w * 0.66f, h * 0.36f))
            }

            HideAndSeekScene.OCEAN_REEF -> {
                // Layered ocean coral mound with soft bubbles
                drawOval(baseColor, Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.36f))
                drawOval(Color(0xFFE08C75), Offset(w * 0.24f, h * 0.28f), Size(w * 0.22f, h * 0.44f))
                drawOval(lightColor, Offset(w * 0.42f, h * 0.22f), Size(w * 0.24f, h * 0.52f))
                drawOval(Color(0xFFE8AB6A), Offset(w * 0.60f, h * 0.34f), Size(w * 0.20f, h * 0.40f))
                drawCircle(Color.White.copy(alpha = 0.75f), radius = 5f, center = Offset(w * 0.32f, h * 0.18f), style = Stroke(2.5f))
                drawCircle(Color.White.copy(alpha = 0.75f), radius = 3.5f, center = Offset(w * 0.68f, h * 0.20f), style = Stroke(2f))
            }
        }
    }
}

@Composable
private fun HideAndSeekSummaryCard(
    scene: HideAndSeekScene,
    foundAnimals: List<Animal>,
    isProUnlocked: Boolean,
    onPlayAgain: () -> Unit,
    onTryScene: (HideAndSeekScene) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = SoftSurface),
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFE2AD39),
                modifier = Modifier.size(72.dp),
            )
            Text(
                text = "10 Amazing Discoveries!",
                fontSize = 26.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = "You found every hidden voice in the ${scene.label}.",
                fontSize = 14.sp,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
            )

            // 2 rows of 5 discovered animals
            foundAnimals.chunked(5).forEach { row ->
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { animal ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(themedPastel(animal.color)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimalArt(name = animal.name, modifier = Modifier.size(40.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(17.dp),
            ) {
                Text("Play Again", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            val otherScenes = HideAndSeekScene.entries.filter { it != scene }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                otherScenes.forEach { nextScene ->
                    val locked = nextScene.isPro && !isProUnlocked
                    OutlinedButton(
                        onClick = { onTryScene(nextScene) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        if (locked) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(nextScene.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

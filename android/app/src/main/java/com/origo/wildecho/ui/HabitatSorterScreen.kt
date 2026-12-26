package com.origo.wildecho.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.origo.wildecho.R
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.Animal
import com.origo.wildecho.data.HabitatSorterMode
import com.origo.wildecho.data.SorterHabitat
import com.origo.wildecho.viewmodel.HabitatSorterUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitatSorterScreen(
    state: HabitatSorterUiState,
    audio: SoundEngine,
    isProUnlocked: Boolean,
    onSelectMode: (HabitatSorterMode) -> Unit,
    onReplaySound: (Animal) -> Unit,
    onSubmitHabitat: (SorterHabitat) -> Unit,
    onPlayAnotherRound: () -> Unit,
    onStartEndlessMode: () -> Unit,
    onBack: () -> Unit,
) {
    val activeAnimal = state.activeAnimal

    // Automatically play the animal's voice whenever a new animal enters the center stage.
    LaunchedEffect(state.autoPlayTrigger, activeAnimal?.name) {
        if (activeAnimal != null && !state.isCompleted) {
            onReplaySound(activeAnimal)
        }
    }

    // Gentle horizontal shake animation on wrong placement.
    val shakeOffsetX = remember { Animatable(0f) }
    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger > 0) {
            for (target in listOf(-22f, 22f, -14f, 14f, -6f, 0f)) {
                shakeOffsetX.animateTo(target, animationSpec = tween(durationMillis = 55))
            }
        }
    }

    // Drag-and-drop state for dragging the center card onto any habitat drop zone.
    val dropZoneBounds = remember { mutableStateMapOf<SorterHabitat, Rect>() }
    var cardHomeBounds by remember { mutableStateOf<Rect?>(null) }
    var isDragging by remember { mutableStateOf(false) }
    var rawDragOffset by remember { mutableStateOf(Offset.Zero) }
    var hoveredHabitat by remember { mutableStateOf<SorterHabitat?>(null) }

    // Reset drag offset whenever a new animal enters or matches.
    LaunchedEffect(state.autoPlayTrigger, state.isAnimatingCorrect) {
        isDragging = false
        rawDragOffset = Offset.Zero
        hoveredHabitat = null
    }

    // Target offset when shrinking smoothly into the matched habitat drop zone.
    val targetCorrectOffset = remember(state.isAnimatingCorrect, state.matchedHabitat, cardHomeBounds) {
        val matched = state.matchedHabitat
        val cardCenter = cardHomeBounds?.center
        val zoneCenter = matched?.let { dropZoneBounds[it]?.center }
        if (state.isAnimatingCorrect && cardCenter != null && zoneCenter != null) {
            zoneCenter - cardCenter
        } else {
            Offset.Zero
        }
    }

    val animatedOffset by animateOffsetAsState(
        targetValue = when {
            state.isAnimatingCorrect -> targetCorrectOffset
            isDragging -> rawDragOffset
            else -> Offset.Zero
        },
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            tween(durationMillis = if (state.isAnimatingCorrect) 480 else 280)
        },
        label = "Animal drag offset",
    )

    val cardScale by animateFloatAsState(
        targetValue = when {
            state.isAnimatingCorrect -> 0.28f
            isDragging -> 0.94f
            else -> 1f
        },
        animationSpec = tween(durationMillis = if (state.isAnimatingCorrect) 480 else 180),
        label = "Animal card scale",
    )

    val cardAlpha by animateFloatAsState(
        targetValue = if (state.isAnimatingCorrect) 0f else 1f,
        animationSpec = tween(durationMillis = 480),
        label = "Animal card alpha",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        // Top Header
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
                    text = "Habitat Sorter",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Ink,
                )
                Text(
                    text = if (state.mode == HabitatSorterMode.STANDARD) {
                        "Animal ${(state.currentIndex + 1).coerceAtMost(state.totalInRound)} of ${state.totalInRound}"
                    } else {
                        "Best streak: ${state.bestStreak}"
                    },
                    fontSize = 12.sp,
                    color = Muted,
                )
            }
            Surface(color = WildEchoPalette.warmSurface, shape = CircleShape) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (state.mode == HabitatSorterMode.STANDARD) {
                            Icons.Rounded.Star
                        } else {
                            Icons.Rounded.LocalFireDepartment
                        },
                        contentDescription = null,
                        tint = Color(0xFFD49617),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (state.mode == HabitatSorterMode.STANDARD) {
                            "${state.starsCollected}/${state.totalInRound}"
                        } else {
                            "${state.currentStreak}"
                        },
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }
            IconButton(onClick = onPlayAnotherRound) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Restart round", tint = Forest)
            }
        }

        // Mode Switcher Chips (Standard Free vs Endless Safari Pro)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HabitatSorterMode.entries.forEach { option ->
                val isSelected = state.mode == option
                val isLocked = option.isPro && !isProUnlocked
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectMode(option) },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(option.label, fontWeight = FontWeight.SemiBold)
                            if (isLocked) {
                                Spacer(Modifier.width(6.dp))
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

        if (state.mode == HabitatSorterMode.STANDARD && state.totalInRound > 0) {
            LinearProgressIndicator(
                progress = { state.starsCollected.toFloat() / state.totalInRound.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .height(5.dp)
                    .clip(CircleShape),
                trackColor = WildEchoPalette.progressTrack,
            )
        }

        // Prompt / Gentle Feedback Banner
        Text(
            text = state.feedbackMessage ?: "Drag the animal home, or tap a habitat below!",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp),
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            fontWeight = if (state.feedbackMessage != null) FontWeight.SemiBold else FontWeight.Normal,
            color = if (state.feedbackMessage != null) Forest else Muted,
        )

        // Center Stage Draggable Animal Card
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .zIndex(2f),
            contentAlignment = Alignment.Center,
        ) {
            if (activeAnimal != null) {
                val isPlayingActive = audio.current == activeAnimal.name && audio.playing

                ElevatedCard(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = themedPastel(activeAnimal.color)),
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = if (isDragging) 10.dp else 3.dp,
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .heightIn(min = 215.dp, max = 265.dp)
                        .onGloballyPositioned { coords ->
                            if (!isDragging && !state.isAnimatingCorrect) {
                                cardHomeBounds = coords.boundsInRoot()
                            }
                        }
                        .offset {
                            IntOffset(
                                x = (animatedOffset.x + shakeOffsetX.value).roundToInt(),
                                y = animatedOffset.y.roundToInt(),
                            )
                        }
                        .scale(cardScale)
                        .alpha(cardAlpha)
                        .pointerInput(activeAnimal.name, state.isAnimatingCorrect) {
                            if (state.isAnimatingCorrect) return@pointerInput
                            detectDragGestures(
                                onDragStart = {
                                    isDragging = true
                                    rawDragOffset = Offset.Zero
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    rawDragOffset += dragAmount
                                    val homeCenter = cardHomeBounds?.center
                                    if (homeCenter != null) {
                                        val pointerPos = homeCenter + rawDragOffset
                                        hoveredHabitat = dropZoneBounds.entries
                                            .firstOrNull { (_, rect) -> rect.contains(pointerPos) }
                                            ?.key
                                    }
                                },
                                onDragEnd = {
                                    val target = hoveredHabitat
                                    isDragging = false
                                    rawDragOffset = Offset.Zero
                                    hoveredHabitat = null
                                    if (target != null) {
                                        onSubmitHabitat(target)
                                    }
                                },
                                onDragCancel = {
                                    isDragging = false
                                    rawDragOffset = Offset.Zero
                                    hoveredHabitat = null
                                },
                            )
                        },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimalArt(
                                name = activeAnimal.name,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeAnimal.name,
                                    fontSize = 21.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink,
                                )
                                Text(
                                    text = activeAnimal.sound,
                                    fontSize = 12.sp,
                                    color = Ink.copy(alpha = 0.72f),
                                )
                            }
                            FilledIconButton(
                                onClick = { onReplaySound(activeAnimal) },
                                modifier = Modifier.size(48.dp),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = if (isPlayingActive) Forest else Color(0xFFF6D05A),
                                    contentColor = if (isPlayingActive) OnForest else Color(0xFF24382C),
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Replay ${activeAnimal.name} sound",
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Bottom 3 Illustrated Habitat Drop-Zone Cards (Drag Target + Tap-to-Send)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SorterHabitat.entries.forEach { habitat ->
                val isHovered = hoveredHabitat == habitat || state.matchedHabitat == habitat
                HabitatDropZoneCard(
                    habitat = habitat,
                    isHighlighted = isHovered,
                    onBoundsChanged = { rect -> dropZoneBounds[habitat] = rect },
                    onClick = { onSubmitHabitat(habitat) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    // Completion Summary Sheet (1–3 Earned Stars)
    if (state.isCompleted) {
        val endlessLocked = !isProUnlocked
        ModalBottomSheet(
            onDismissRequest = onPlayAnotherRound,
            containerColor = Cream,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (star in 1..3) {
                        val earned = star <= state.earnedRatingStars
                        Icon(
                            imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (earned) Color(0xFFE2AD39) else Hairline,
                            modifier = Modifier.size(if (star == 2) 56.dp else 44.dp),
                        )
                    }
                }
                Text(
                    text = "Every animal is home!",
                    fontSize = 27.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    modifier = Modifier.padding(top = 14.dp),
                )
                val starsLabel = pluralStringResource(
                    R.plurals.star_count,
                    state.earnedRatingStars,
                    state.earnedRatingStars,
                )
                val animalsLabel = pluralStringResource(
                    R.plurals.animal_count,
                    state.totalInRound,
                    state.totalInRound,
                )
                Text(
                    text = "You earned $starsLabel sorting all $animalsLabel into Farm, Jungle, and Ocean.",
                    fontSize = 14.sp,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 22.dp),
                )
                Button(
                    onClick = onPlayAnotherRound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Text("Play Another Round", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onStartEndlessMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Icon(
                        imageVector = if (endlessLocked) Icons.Rounded.Lock else Icons.Rounded.AllInclusive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (endlessLocked) "Unlock Endless Safari" else "Play Endless Safari",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun HabitatDropZoneCard(
    habitat: SorterHabitat,
    isHighlighted: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hoverScale by animateFloatAsState(
        targetValue = if (isHighlighted) 1.08f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "Drop zone scale",
    )

    val accentColor = themedAccent(habitat.accentColor)
    Card(
        onClick = onClick,
        modifier = modifier
            .height(132.dp)
            .scale(hoverScale)
            .onGloballyPositioned { coords -> onBoundsChanged(coords.boundsInRoot()) },
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isHighlighted) 2.5.dp else 1.dp,
            color = if (isHighlighted) accentColor else accentColor.copy(alpha = 0.28f),
        ),
        colors = CardDefaults.cardColors(containerColor = themedPastel(habitat.cardColor)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(WildEchoPalette.chipBacking, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AnimalArt(
                    name = habitat.mascotAnimal,
                    modifier = Modifier.size(46.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = habitatIcon(habitat),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = habitat.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Ink,
                )
            }
        }
    }
}

private fun habitatIcon(habitat: SorterHabitat): ImageVector = when (habitat) {
    SorterHabitat.FARM -> Icons.Rounded.Home
    SorterHabitat.JUNGLE -> Icons.Rounded.Forest
    SorterHabitat.OCEAN -> Icons.Rounded.Water
}

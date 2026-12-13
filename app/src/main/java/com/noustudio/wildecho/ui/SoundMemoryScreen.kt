package com.noustudio.wildecho.ui

import com.noustudio.wildecho.audio.SoundEngine
import com.noustudio.wildecho.data.MemoryCard
import com.noustudio.wildecho.data.MemoryCardKind
import com.noustudio.wildecho.data.MemoryDifficulty
import com.noustudio.wildecho.viewmodel.SoundMemoryUiState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundMemoryScreen(
    state: SoundMemoryUiState,
    audio: SoundEngine,
    isProUnlocked: Boolean,
    onSelectDifficulty: (MemoryDifficulty) -> Unit,
    onCardTapped: (String) -> Unit,
    onPlayAgain: () -> Unit,
    onNextLevel: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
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
                    text = "Sound Memory",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Ink,
                )
                Text(
                    text = "Level ${state.level} · Match each animal to its sound",
                    fontSize = 12.sp,
                    color = Muted,
                )
            }
            Surface(color = Color(0xFFE8EFD9), shape = CircleShape) {
                Text(
                    text = "Moves: ${state.moves}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    color = Forest,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
            IconButton(onClick = onPlayAgain) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Restart board", tint = Forest)
            }
        }

        // Difficulty Filter Chips (Easy Free, Explorer Pro-gated)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MemoryDifficulty.entries.forEach { option ->
                val isSelected = state.difficulty == option
                val isLocked = option.isPro && !isProUnlocked
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectDifficulty(option) },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${option.label} (${option.gridLabel})",
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (isLocked) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Pro locked",
                                    tint = if (isSelected) Color.White else Color(0xFFA57B21),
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
                        borderColor = Color(0xFFE1E3D8),
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Forest,
                        selectedLabelColor = Color.White,
                        containerColor = Cream,
                    ),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Tap a flipped speaker card to replay its voice.",
                fontSize = 12.sp,
                color = Muted,
            )
            Text(
                text = "${state.matchedPairs}/${state.totalPairs} matched",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Forest,
            )
        }

        // Card Grid (2 cols for Easy 3x2, 3 cols for Explorer 4x3)
        val rows = state.cards.chunked(state.difficulty.columns)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            rows.forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowCards.forEach { card ->
                        val isPlayingThisSound = card.kind == MemoryCardKind.SOUND &&
                            card.isFaceUp &&
                            audio.current == card.animal.name &&
                            audio.playing
                        MemoryFlipCard(
                            card = card,
                            isSoundPlaying = isPlayingThisSound,
                            compact = state.difficulty == MemoryDifficulty.EXPLORER,
                            onClick = { onCardTapped(card.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    if (state.isCompleted) {
        val nextIsLockedExplorer = state.difficulty == MemoryDifficulty.EASY && !isProUnlocked
        ModalBottomSheet(
            onDismissRequest = onPlayAgain,
            containerColor = Cream,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFE2AD39),
                    modifier = Modifier.size(72.dp),
                )
                Text(
                    text = "You matched them all!",
                    fontSize = 28.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Text(
                    text = "${state.difficulty.label} (${state.difficulty.gridLabel}) · Level ${state.level} completed in ${state.moves} moves.",
                    fontSize = 14.sp,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 22.dp),
                )
                Button(
                    onClick = onNextLevel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Text(
                        text = when {
                            nextIsLockedExplorer -> "Unlock Explorer (4 × 3)"
                            state.difficulty == MemoryDifficulty.EASY -> "Next Level · Explorer (4 × 3)"
                            else -> "Next Level"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (nextIsLockedExplorer) Icons.Rounded.Lock else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Text("Play Again", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MemoryFlipCard(
    card: MemoryCard,
    isSoundPlaying: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "Card flip",
    )
    val showingFront = rotation > 90f

    val pulseTransition = rememberInfiniteTransition(label = "Sound card pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSoundPlaying) 1.12f else 1.04f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "Pulse",
    )

    val containerColor = when {
        !showingFront -> Color(0xFF2E6F40)
        card.isMatched -> Color(0xFFE4EFDE)
        card.kind == MemoryCardKind.VISUAL -> card.animal.color
        else -> Color(0xFFF6F4EA)
    }
    val borderColor = when {
        !showingFront -> Color(0xFF245A32)
        card.isMatched -> Forest
        else -> Color(0xFFE1E3D8)
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(if (compact) 0.86f else 0.92f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (card.isMatched) 2.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        if (!showingFront) {
            // Card Back Face
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 46.dp else 56.dp)
                        .background(Color.White.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Flip memory card",
                        tint = Color(0xFFF6D05A),
                        modifier = Modifier.size(if (compact) 24.dp else 30.dp),
                    )
                }
            }
        } else {
            // Card Front Face (counter-rotated 180deg so art & text read left-to-right)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(if (compact) 8.dp else 12.dp),
            ) {
                if (card.isMatched) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Matched",
                        tint = Forest,
                        modifier = Modifier
                            .size(if (compact) 18.dp else 22.dp)
                            .align(Alignment.TopEnd),
                    )
                }

                if (card.kind == MemoryCardKind.VISUAL) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        AnimalArt(
                            name = card.animal.name,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                        )
                        Text(
                            text = card.animal.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 12.sp else 15.sp,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 46.dp else 58.dp)
                                .scale(if (card.isMatched) 1f else pulseScale)
                                .background(
                                    if (card.isMatched) Forest else Color(0xFFF6D05A),
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Replay animal sound",
                                tint = if (card.isMatched) Color.White else Ink,
                                modifier = Modifier.size(if (compact) 24.dp else 30.dp),
                            )
                        }
                        Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
                        Waveform(
                            playing = isSoundPlaying,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(if (compact) 16.dp else 20.dp),
                        )
                        Text(
                            text = if (card.isMatched) card.animal.sound else "Listen",
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.sp else 13.sp,
                            color = if (card.isMatched) Forest else Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

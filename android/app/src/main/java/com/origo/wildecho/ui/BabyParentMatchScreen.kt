package com.origo.wildecho.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.Animal
import com.origo.wildecho.data.AnimalFamilyPack
import com.origo.wildecho.data.AnimalFamilyPair
import com.origo.wildecho.viewmodel.BabyParentUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BabyParentMatchScreen(
    state: BabyParentUiState,
    audio: SoundEngine,
    isProUnlocked: Boolean,
    onSelectPack: (AnimalFamilyPack) -> Unit,
    onPlayParentSound: (Animal) -> Unit,
    onBabyChoiceTapped: (AnimalFamilyPair) -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit,
) {
    val round = state.currentRound

    // Automatically play the parent animal's call when a new round enters.
    LaunchedEffect(state.autoPlayTrigger, round?.roundNumber, state.pack) {
        if (round != null && !state.isCompleted && !state.isReunited) {
            onPlayParentSound(round.parent.animal)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
                    text = "Baby & Parent Match",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Ink,
                )
                Text(
                    text = "Round ${(round?.roundNumber ?: state.totalRounds)} of ${state.totalRounds} · Animal Families",
                    fontSize = 12.sp,
                    color = Muted,
                )
            }
            Surface(color = WildEchoPalette.errorSurface, shape = CircleShape) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = WildEchoPalette.errorInk,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${state.reunitedCount}/${state.totalRounds}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Ink,
                    )
                }
            }
            IconButton(onClick = onPlayAgain) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Restart session", tint = Forest)
            }
        }

        // Pack Filter Chips (Farm Families Free; Jungle, Ocean & Dino Pro)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimalFamilyPack.entries.forEach { option ->
                val isSelected = state.pack == option
                val isLocked = option.isPro && !isProUnlocked
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectPack(option) },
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

        if (state.totalRounds > 0) {
            LinearProgressIndicator(
                progress = { state.reunitedCount.toFloat() / state.totalRounds.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 14.dp)
                    .height(5.dp)
                    .clip(CircleShape),
                trackColor = WildEchoPalette.progressTrack,
            )
        }

        if (round != null) {
            val parent = round.parent
            val isParentPlaying = audio.current == parent.animal.name && audio.playing
            val parentSize by animateDpAsState(
                targetValue = if (state.isReunited) 136.dp else 164.dp,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "Parent art size",
            )

            // Top Stage: Parent Animal Card (reunites side-by-side with Baby when matched!)
            ElevatedCard(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (state.isReunited) ForestSoft else themedPastel(parent.animal.color),
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (state.isReunited) "FAMILY REUNITED" else "PARENT ANIMAL",
                            fontSize = 11.sp,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold,
                            color = Forest,
                        )
                        FilledIconButton(
                            onClick = { onPlayParentSound(parent.animal) },
                            modifier = Modifier.size(44.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (isParentPlaying) Forest else Color(0xFFF6D05A),
                                contentColor = if (isParentPlaying) OnForest else Color(0xFF24382C),
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Replay ${parent.animal.name} sound",
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Parent + Animated Sliding Baby Reunion Stage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(parentSize)
                                .background(WildEchoPalette.chipBacking.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimalArt(
                                name = parent.animal.name,
                                modifier = Modifier.size(parentSize - 14.dp),
                            )
                        }

                        AnimatedVisibility(
                            visible = state.isReunited,
                            enter = slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                            ) + fadeIn(tween(300)) + scaleIn(initialScale = 0.7f),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFD66A4A),
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp)
                                        .size(26.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .background(WildEchoPalette.chipBacking, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AnimalArt(
                                        name = parent.animal.name,
                                        modifier = Modifier.size(74.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = if (state.isReunited) {
                            "${parent.animal.name} & ${parent.babyName}"
                        } else {
                            parent.animal.name
                        },
                        fontSize = 26.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = state.feedbackMessage ?: "Help the ${parent.animal.name} find its baby!",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = if (state.feedbackMessage != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (state.isReunited) Forest else Ink.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "WHICH BABY BELONGS TO THE ${parent.animal.name.uppercase()}?",
                fontSize = 11.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Bold,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            )

            // Bottom 3 Softly Rounded Baby Animal Choice Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                round.choices.forEach { choice ->
                    val isMatchedChoice = state.isReunited && choice.animal.name == parent.animal.name
                    val isWrongChoice = !state.isReunited && state.lastWrongAnimalName == choice.animal.name
                    BabyChoiceCard(
                        pair = choice,
                        isMatched = isMatchedChoice,
                        isWrong = isWrongChoice,
                        bounceTrigger = if (isWrongChoice) state.bounceTrigger else 0,
                        enabled = !state.isReunited,
                        onClick = { onBabyChoiceTapped(choice) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (state.isReunited) {
                Button(
                    onClick = onNextRound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, bottom = 24.dp)
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Text(
                        text = if (round.roundNumber >= state.totalRounds) "See Family Summary" else "Next Family",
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

    // Completion Celebration Sheet
    if (state.isCompleted) {
        val nextPack = if (state.pack == AnimalFamilyPack.FARM_FAMILIES) {
            AnimalFamilyPack.WILD_FAMILIES
        } else {
            AnimalFamilyPack.FARM_FAMILIES
        }
        val nextLocked = nextPack.isPro && !isProUnlocked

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
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFD66A4A),
                    modifier = Modifier.size(68.dp),
                )
                Text(
                    text = "${state.totalRounds} Families Reunited!",
                    fontSize = 27.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Text(
                    text = "Every baby in ${state.pack.label} found its way back to its parent.",
                    fontSize = 14.sp,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 22.dp),
                )
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    Text("Play Again", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onSelectPack(nextPack) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(17.dp),
                ) {
                    if (nextLocked) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = if (nextLocked) "Unlock ${nextPack.label}" else "Play ${nextPack.label}",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun BabyChoiceCard(
    pair: AnimalFamilyPair,
    isMatched: Boolean,
    isWrong: Boolean,
    bounceTrigger: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bounceOffsetY = remember { Animatable(0f) }

    // Gentle supportive bounce when a child picks a different baby animal.
    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger > 0) {
            bounceOffsetY.animateTo(-14f, tween(90))
            bounceOffsetY.animateTo(4f, tween(90))
            bounceOffsetY.animateTo(0f, spring(dampingRatio = 0.5f))
        }
    }

    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(144.dp)
            .offset { IntOffset(0, bounceOffsetY.value.roundToInt()) },
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isMatched || isWrong) 2.dp else 1.dp,
            color = when {
                isMatched -> Forest
                isWrong -> WildEchoPalette.errorInk
                else -> Hairline
            },
        ),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isMatched -> ForestSoft
                isWrong -> WildEchoPalette.errorSurface
                else -> SoftSurface
            },
            disabledContainerColor = if (isMatched) ForestSoft else SoftSurface.copy(alpha = 0.65f),
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
        ) {
            if (isMatched) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Matched baby",
                    tint = Forest,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd),
                )
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(themedPastel(pair.animal.color), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    // Scaled-down flat vector illustration for the baby animal.
                    AnimalArt(
                        name = pair.animal.name,
                        modifier = Modifier.size(54.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = pair.babyName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

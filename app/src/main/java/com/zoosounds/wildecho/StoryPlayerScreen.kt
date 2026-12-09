package com.zoosounds.wildecho

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StoryPlayerScreen(
    state: StoryUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onRewindTenSeconds: () -> Unit,
    onSkipNext: () -> Unit,
    onTapAnimalCue: () -> Unit,
    onToggleAutoPlayCues: (Boolean) -> Unit,
    onSelectSleepTimer: (SleepTimerOption) -> Unit,
) {
    val story = state.activeStory ?: return
    val segment = state.currentSegment ?: return
    var showTimerDialog by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "Animal cue pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (state.waitingForAnimalTap || state.animalCuePlaying) 1.07f else 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "Pulse scale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to stories")
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "BEDTIME STORY",
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                )
                Text(
                    text = "Scene ${state.currentSegmentIndex + 1} of ${story.segments.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Forest,
                )
            }
            Surface(
                onClick = { showTimerDialog = true },
                color = if (state.sleepTimerOption != SleepTimerOption.OFF) Color(0xFFE4EFDE) else Color(0xFFF1ECDD),
                shape = CircleShape,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Sleep timer",
                        tint = Forest,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (state.sleepTimerRemainingSec > 0) {
                            formatCountdown(state.sleepTimerRemainingSec)
                        } else {
                            "Timer"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forest,
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (state.currentSegmentIndex + 1).toFloat() / story.segments.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 14.dp)
                .height(5.dp)
                .clip(CircleShape),
            trackColor = Color(0xFFE5E9DC),
        )

        Text(
            text = story.title,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 24.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = Ink,
        )

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (state.waitingForAnimalTap || state.animalCuePlaying) {
                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .scale(pulseScale)
                        .background(Forest.copy(alpha = 0.14f), CircleShape),
                )
            }
            Box(
                modifier = Modifier
                    .size(184.dp)
                    .background(story.cardColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AnimalArt(name = segment.animalId, modifier = Modifier.size(168.dp))
            }
        }

        Spacer(Modifier.height(14.dp))

        // Read-Along Subtitle Card
        ElevatedCard(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (state.storyCompleted) "SWEET DREAMS" else segment.animalId.uppercase(),
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = Forest,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (state.storyCompleted) {
                        "Goodnight, little explorer. All the animals are fast asleep."
                    } else {
                        segment.subtitleText
                    },
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = Ink,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Interactive Animal Action Button
        if (!state.storyCompleted) {
            Button(
                onClick = onTapAnimalCue,
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(if (state.waitingForAnimalTap) pulseScale else 1f)
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.waitingForAnimalTap || state.animalCuePlaying) {
                        Forest
                    } else {
                        Color(0xFFE4EFDE)
                    },
                    contentColor = if (state.waitingForAnimalTap || state.animalCuePlaying) {
                        Color.White
                    } else {
                        Forest
                    },
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (state.animalCuePlaying) {
                        "Listening to ${segment.animalId}…"
                    } else {
                        segment.promptText.ifBlank { "Tap to hear the ${segment.animalId}" }
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Playback Controls Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F3EC)),
            border = BorderStroke(1.dp, Color(0xFFE4E4D8)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    IconButton(onClick = onRewindTenSeconds) {
                        Icon(
                            imageVector = Icons.Rounded.Replay10,
                            contentDescription = "Rewind 10 seconds",
                            tint = Forest,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    FilledIconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.size(70.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Forest,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = when {
                                state.storyCompleted -> Icons.Rounded.Replay
                                state.isPlaying -> Icons.Rounded.Pause
                                else -> Icons.Rounded.PlayArrow
                            },
                            contentDescription = if (state.isPlaying) "Pause story" else "Play story",
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    IconButton(
                        onClick = onSkipNext,
                        enabled = !state.storyCompleted,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next scene",
                            tint = if (!state.storyCompleted) Forest else Muted,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Play Cues",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Ink,
                        )
                        Text(
                            text = "Hands-free mode for sleepy kids",
                            fontSize = 12.sp,
                            color = Muted,
                        )
                    }
                    Switch(
                        checked = state.autoPlayCues,
                        onCheckedChange = onToggleAutoPlayCues,
                        modifier = Modifier.semantics { contentDescription = "Auto-Play Cues" },
                    )
                }
            }
        }
    }

    if (showTimerDialog) {
        SleepTimerDialog(
            selected = state.sleepTimerOption,
            onSelect = {
                onSelectSleepTimer(it)
                showTimerDialog = false
            },
            onDismiss = { showTimerDialog = false },
        )
    }
}

@Composable
private fun SleepTimerDialog(
    selected: SleepTimerOption,
    onSelect: (SleepTimerOption) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        icon = { Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = Forest) },
        title = {
            Text(
                text = "Sleep Timer",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Volume will gently fade out over the final 10 seconds before pausing.",
                    color = Muted,
                    fontSize = 13.sp,
                )
                SleepTimerOption.entries.forEach { option ->
                    val isSelected = option == selected
                    Surface(
                        onClick = { onSelect(option) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) Color(0xFFE4EFDE) else Color(0xFFF6F4EA),
                        border = BorderStroke(1.dp, if (isSelected) Forest else Color(0xFFE1E3D8)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = option.label,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Forest else Ink,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

private fun formatCountdown(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

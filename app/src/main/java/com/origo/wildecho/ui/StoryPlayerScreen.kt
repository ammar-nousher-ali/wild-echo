package com.origo.wildecho.ui

import com.origo.wildecho.data.NarrationStyle
import com.origo.wildecho.data.SleepTimerOption
import com.origo.wildecho.viewmodel.StoryUiState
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
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryPlayerScreen(
    state: StoryUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onRewind: () -> Unit,
    onSkipNext: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onTapAnimalCue: () -> Unit,
    onToggleAutoPlayCues: (Boolean) -> Unit,
    onToggleAmbientBed: (Boolean) -> Unit,
    onSelectNarrationStyle: (NarrationStyle) -> Unit,
    onSelectSleepTimer: (SleepTimerOption) -> Unit,
) {
    val story = state.activeStory ?: return
    val segment = state.currentSegment ?: return
    val currentChapter = state.currentChapter
    var showTimerDialog by remember { mutableStateOf(false) }
    var showChapterSheet by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "Animal cue pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (state.waitingForAnimalTap || state.animalCuePlaying) 1.07f else 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "Pulse scale",
    )

    val isExpanded = isExpandedLayout()
    val maxContentWidth = if (isExpanded) 1040.dp else 680.dp

    val artworkAndCue: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isExpanded) 248.dp else 198.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (state.waitingForAnimalTap || state.animalCuePlaying) {
                    Box(
                        modifier = Modifier
                            .size(if (isExpanded) 236.dp else 192.dp)
                            .scale(pulseScale)
                            .background(Forest.copy(alpha = 0.14f), CircleShape),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(if (isExpanded) 216.dp else 174.dp)
                        .background(story.cardColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimalArt(name = segment.animalId, modifier = Modifier.size(if (isExpanded) 196.dp else 158.dp))
                }
            }

            if (isExpanded && !state.storyCompleted) {
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onTapAnimalCue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(if (state.waitingForAnimalTap) pulseScale else 1f)
                        .height(54.dp),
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
        }
    }

    val storyTextAndControls: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        color = Ink,
                    )
                }
            }

            if (!isExpanded && !state.storyCompleted) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onTapAnimalCue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(if (state.waitingForAnimalTap) pulseScale else 1f)
                        .height(54.dp),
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
                        IconButton(onClick = onRewind) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = if (story.isLongTale) "Rewind 15 seconds" else "Rewind 10 seconds",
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
                                text = if (story.isLongTale) "Hands-Free Sleep Mode" else "Auto-Play Cues",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Ink,
                            )
                            Text(
                                text = "Play animal sounds inline without pausing",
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

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = Color(0xFFE4E4D8),
                    )

                    Text(
                        text = "Storyteller voice pace",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Ink,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NarrationStyle.entries.forEach { style ->
                            val isSelected = state.narrationStyle == style
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectNarrationStyle(style) },
                                label = { Text(style.label, fontSize = 12.sp) },
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Forest,
                                    selectedLabelColor = Color.White,
                                    containerColor = Cream,
                                ),
                            )
                        }
                    }

                    if (story.isLongTale && !story.ambientSoundscape.isNullOrBlank()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = Color(0xFFE4E4D8),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = Forest,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = story.ambientSoundscape,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = Ink,
                                )
                                Text(
                                    text = "Soft background nature soundscape",
                                    fontSize = 12.sp,
                                    color = Muted,
                                )
                            }
                            Switch(
                                checked = state.ambientEnabled,
                                onCheckedChange = onToggleAmbientBed,
                                modifier = Modifier.semantics { contentDescription = "Ambient soundscape" },
                            )
                        }
                    }
                }
            }
        }
    }

    AdaptiveCenteredContainer(maxWidth = maxContentWidth) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isExpanded) 28.dp else 22.dp),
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
                    text = if (story.isLongTale) "LONG BEDTIME TALE" else "BEDTIME STORY",
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                )
                Text(
                    text = if (currentChapter != null) {
                        "Chapter ${currentChapter.chapterIndex + 1} of ${story.chapters.size}"
                    } else {
                        "Scene ${state.currentSegmentIndex + 1} of ${story.segments.size}"
                    },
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
                        text = when {
                            state.sleepTimerRemainingSec > 0 -> formatCountdown(state.sleepTimerRemainingSec)
                            state.sleepTimerOption == SleepTimerOption.END_OF_CHAPTER -> "Ch. End"
                            state.sleepTimerOption == SleepTimerOption.END_OF_STORY -> "End"
                            else -> "Timer"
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
            fontSize = 23.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = Ink,
        )

        if (story.isLongTale && currentChapter != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                IconButton(
                    onClick = onPreviousChapter,
                    enabled = currentChapter.chapterIndex > 0,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous chapter",
                        tint = if (currentChapter.chapterIndex > 0) Forest else Muted,
                    )
                }
                Surface(
                    onClick = { showChapterSheet = true },
                    color = Color(0xFFF1ECDD),
                    shape = CircleShape,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.List,
                            contentDescription = "Choose chapter",
                            tint = Forest,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = currentChapter.chapterTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Ink,
                        )
                    }
                }
                IconButton(
                    onClick = onNextChapter,
                    enabled = currentChapter.chapterIndex < story.chapters.lastIndex,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next chapter",
                        tint = if (currentChapter.chapterIndex < story.chapters.lastIndex) Forest else Muted,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(Modifier.weight(0.9f)) { artworkAndCue() }
                Box(Modifier.weight(1.1f)) { storyTextAndControls() }
            }
        } else {
            artworkAndCue()
            Spacer(Modifier.height(12.dp))
            storyTextAndControls()
        }
    }
    }

    if (showTimerDialog) {
        SleepTimerDialog(
            selected = state.sleepTimerOption,
            showEndOfChapter = story.chapters.isNotEmpty(),
            onSelect = {
                onSelectSleepTimer(it)
                showTimerDialog = false
            },
            onDismiss = { showTimerDialog = false },
        )
    }

    if (showChapterSheet && story.chapters.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showChapterSheet = false },
            containerColor = Cream,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Chapters",
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                )
                story.chapters.forEach { chapter ->
                    val isCurrent = chapter.chapterIndex == currentChapter?.chapterIndex
                    Surface(
                        onClick = {
                            onSelectChapter(chapter.chapterIndex)
                            showChapterSheet = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isCurrent) Color(0xFFE4EFDE) else Color(0xFFF6F4EA),
                        border = BorderStroke(1.dp, if (isCurrent) Forest else Color(0xFFE1E3D8)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.chapterTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isCurrent) Forest else Ink,
                                )
                                Text(
                                    text = "${chapter.segments.size} scenes",
                                    fontSize = 12.sp,
                                    color = Muted,
                                )
                            }
                            if (isCurrent) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Current chapter", tint = Forest)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SleepTimerDialog(
    selected: SleepTimerOption,
    showEndOfChapter: Boolean,
    onSelect: (SleepTimerOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val options = SleepTimerOption.entries.filter {
        showEndOfChapter || it != SleepTimerOption.END_OF_CHAPTER
    }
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
                    text = "Audio smoothly fades out over the final 15 seconds before pausing.",
                    color = Muted,
                    fontSize = 13.sp,
                )
                options.forEach { option ->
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

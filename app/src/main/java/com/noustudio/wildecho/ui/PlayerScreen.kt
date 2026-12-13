package com.noustudio.wildecho.ui

import com.noustudio.wildecho.audio.SoundEngine
import com.noustudio.wildecho.data.Animal
import com.noustudio.wildecho.data.clipsFor
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily

@Composable
fun PlayerScreen(
    animal: Animal,
    audio: SoundEngine,
    saved: Boolean,
    favorite: () -> Unit,
    back: () -> Unit
) {
    val context = LocalContext.current
    val clips = remember(animal.name) { clipsFor(animal) }
    var clipIndex by rememberSaveable(animal.name) { mutableIntStateOf(0) }
    val clip = clips.getOrNull(clipIndex)
    val isCurrentClip = audio.current == animal.name && audio.currentResource == clip?.resource
    val active = isCurrentClip && audio.playing
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = back) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }; Text(
            "SOUND EXPLORER",
            Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold,
            color = Muted
        ); IconButton(onClick = {
            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"; putExtra(
                Intent.EXTRA_TEXT,
                "Discover the ${animal.name}'s ${animal.sound.lowercase()} with ZooSounds! ${animal.fact}"
            )
            }, "Share animal"))
        }) { Icon(Icons.Rounded.Share, "Share animal fact") }
        }
        Box(Modifier
            .fillMaxWidth()
            .height(240.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(220.dp)
                    .background(animal.color, CircleShape)
            ); AnimalArt(animal.name, Modifier.size(235.dp)); Surface(
            color = Color.White,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            IconButton(onClick = favorite) {
                Icon(
                    if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    if (saved) "Remove favorite" else "Save favorite",
                    tint = Forest
                )
            }
        }
        }
        Text(
            animal.name,
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 14.dp),
            fontSize = 34.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold
        )
        Text(
            animal.subtitle,
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp, bottom = 22.dp),
            color = Muted,
            fontSize = 15.sp
        )
        Text(
            if (clip == null) "Sound not available yet" else "${clip.kind} · offline",
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 8.dp),
            color = Muted,
            fontSize = 11.sp
        )
        if (clips.size > 1) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                clips.forEachIndexed { index, option ->
                    FilterChip(
                        selected = clipIndex == index,
                        onClick = { audio.stop(); clipIndex = index },
                        label = { Text(option.title) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }
        ElevatedCard(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "THE ${(clip?.title ?: animal.sound).uppercase()}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        color = Muted
                    ); Text(
                    if (active) "Playing" else "Tap to listen",
                    color = Forest,
                    fontSize = 12.sp
                )
                }
                Waveform(active, Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(top = 18.dp))
                Slider(
                    value = if (isCurrentClip) audio.progress else 0f,
                    onValueChange = { audio.seek(it) },
                    enabled = isCurrentClip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Playback position" })
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (isCurrentClip) formatTime((audio.progress * audio.durationMs).toInt()) else "0:00",
                        fontSize = 11.sp,
                        color = Muted
                    ); Text(
                    if (isCurrentClip) formatTime(audio.durationMs) else if ((clip?.durationMs
                            ?: 0) > 0
                    ) formatTime(clip!!.durationMs) else "—", fontSize = 11.sp, color = Muted
                )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { audio.loop = !audio.loop }) {
                        Icon(
                            Icons.Rounded.Repeat,
                            "Toggle loop",
                            tint = if (audio.loop) Forest else Muted
                        )
                    }
                    FilledIconButton(
                        enabled = clip != null,
                        onClick = { audio.toggle(animal, clip) },
                        modifier = Modifier.size(76.dp)
                    ) {
                        Icon(
                            if (active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            if (active) "Pause sound" else "Play sound",
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    IconButton(enabled = clip != null, onClick = { audio.seek(0f) }) {
                        Icon(
                            Icons.Rounded.Replay,
                            "Restart sound",
                            tint = if (clip != null) Forest else Muted
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Loop sound",
                        Modifier.weight(1f),
                        fontSize = 14.sp
                    ); Switch(
                    checked = audio.loop,
                    onCheckedChange = { audio.loop = it },
                    modifier = Modifier.semantics { contentDescription = "Loop sound" })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Rounded.VolumeUp,
                        "Volume",
                        tint = Muted,
                        modifier = Modifier.size(20.dp)
                    ); Slider(
                    value = audio.volume,
                    onValueChange = { audio.volume = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                        .semantics { contentDescription = "Volume" })
                }
            }
        }
        Surface(
            color = Color(0xFFF5EBCB),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.padding(top = 20.dp, bottom = 26.dp)
        ) {
            Row(Modifier.padding(20.dp)) {
                Icon(
                    Icons.Rounded.Lightbulb,
                    null,
                    tint = Color(0xFFA57B21)
                ); Column(Modifier.padding(start = 14.dp)) {
                Text(
                    "Fun Fact",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ); Text(
                animal.fact,
                Modifier.padding(top = 6.dp),
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = Ink
            )
            }
            }
        }
    }
}

private fun formatTime(ms: Int): String = "%d:%02d".format(ms / 60000, (ms / 1000) % 60)

package com.origo.wildecho.ui

import com.origo.wildecho.data.BedtimeStory
import com.origo.wildecho.data.StoryBookmark
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class StoryFilter(val label: String) {
    ALL("All"),
    LITTLE("Little Tales"),
    LONG("Long Tales"),
}

@Composable
fun StoriesScreen(
    stories: List<BedtimeStory>,
    bookmarks: Map<String, StoryBookmark>,
    isProUnlocked: Boolean,
    onSelectStory: (BedtimeStory) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenDrawer: () -> Unit = {},
) {
    var filterName by rememberSaveable { mutableStateOf(StoryFilter.ALL.name) }
    val filter = StoryFilter.valueOf(filterName)

    val littleTales = stories.filter { !it.isLongTale }
    val longTales = stories.filter { it.isLongTale }
    val isTablet = isTabletLayout()
    val columns = if (isTablet) 2 else 1

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = if (isTablet) 28.dp else 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Menu, contentDescription = "Open settings menu", tint = Ink)
                    }
                    Spacer(Modifier.width(4.dp))
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = WildEchoPalette.brandTileBg,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = Color(0xFFF6D05A))
                        }
                    }
                    Text(
                        text = "Bedtime Stories",
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp,
                        color = Ink,
                    )
                    FilledTonalIconButton(
                        onClick = onOpenProfile,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = WildEchoPalette.profileTileBg),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Rounded.PersonOutline, contentDescription = "Open explorer profile", tint = Ink)
                    }
                }

                Heading(
                    title = "Sleepy little tales.",
                    subtitle = "Short interactive stories and 10–15 minute wind-down journeys.",
                )

                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StoryFilter.entries.forEach { option ->
                        val isSelected = filter == option
                        FilterChip(
                            selected = isSelected,
                            onClick = { filterName = option.name },
                            label = { Text(option.label, modifier = Modifier.padding(horizontal = 8.dp)) },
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
            }
        }

        if (filter == StoryFilter.ALL || filter == StoryFilter.LITTLE) {
            item {
                SectionHeader(
                    title = "Sleepy Little Tales",
                    detail = "${littleTales.size} stories · 4–5 min",
                )
            }
            items(littleTales.chunked(columns), key = { row -> row.joinToString("_") { it.id } }) { rowStories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rowStories.forEach { story ->
                        StoryCard(
                            story = story,
                            bookmark = bookmarks[story.id],
                            isLocked = story.isPro && !isProUnlocked,
                            onClick = { onSelectStory(story) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowStories.size < columns) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (filter == StoryFilter.ALL || filter == StoryFilter.LONG) {
            item {
                SectionHeader(
                    title = "Long Tales (10–15 Min)",
                    detail = "${longTales.size} chaptered journeys",
                    modifier = Modifier.padding(top = if (filter == StoryFilter.ALL) 8.dp else 0.dp),
                )
            }
            items(longTales.chunked(columns), key = { row -> row.joinToString("_") { it.id } }) { rowStories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rowStories.forEach { story ->
                        StoryCard(
                            story = story,
                            bookmark = bookmarks[story.id],
                            isLocked = story.isPro && !isProUnlocked,
                            onClick = { onSelectStory(story) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowStories.size < columns) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = detail,
            fontSize = 12.sp,
            color = Muted,
        )
    }
}

@Composable
private fun StoryCard(
    story: BedtimeStory,
    bookmark: StoryBookmark?,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = themedPastel(story.cardColor)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoPill(
                        icon = Icons.Rounded.Schedule,
                        text = "${story.durationMinutes} min",
                    )
                    if (story.chapters.isNotEmpty()) {
                        InfoPill(
                            icon = Icons.Rounded.AutoStories,
                            text = "${story.chapters.size} Chapters",
                        )
                    }
                }

                Surface(
                    color = if (isLocked) WildEchoPalette.warmSurface else ForestSoft,
                    shape = CircleShape,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = if (isLocked) WildEchoPalette.warmAccent else Forest,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isLocked) "Pro" else "Free",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocked) WildEchoPalette.warmAccent else Forest,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = story.title,
                fontSize = 22.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Text(
                text = story.subtitle,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Ink.copy(alpha = 0.75f),
                modifier = Modifier.padding(top = 4.dp),
            )

            if (!story.ambientSoundscape.isNullOrBlank()) {
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = null,
                        tint = Forest,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Ambient bed · ${story.ambientSoundscape}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Forest,
                    )
                }
            }

            if (bookmark != null && bookmark.isInProgress && !isLocked) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (story.chapters.isNotEmpty()) {
                            "Resume Ch. ${bookmark.lastChapterIndex + 1}"
                        } else {
                            "Resume story"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forest,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${(bookmark.progressFraction * 100).toInt()}%",
                        fontSize = 11.sp,
                        color = Muted,
                    )
                }
                LinearProgressIndicator(
                    progress = { bookmark.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp)
                        .height(5.dp)
                        .clip(CircleShape),
                    color = Forest,
                    trackColor = WildEchoPalette.chipBacking,
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    story.featuredAnimals.take(5).forEach { animalName ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(WildEchoPalette.chipBacking),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimalArt(name = animalName, modifier = Modifier.size(32.dp))
                        }
                    }
                }

                FilledIconButton(
                    onClick = onClick,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isLocked) WildEchoPalette.warmAccent else Forest,
                        contentColor = OnForest,
                    ),
                ) {
                    Icon(
                        imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                        contentDescription = if (isLocked) "Unlock ${story.title}" else "Play ${story.title}",
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Surface(
        color = WildEchoPalette.chipBacking,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Forest,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Forest,
            )
        }
    }
}

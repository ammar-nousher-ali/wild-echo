package com.origo.wildecho.ui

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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class MiniGameEntry(
    val badgeText: String,
    val title: String,
    val subtitle: String,
    val containerColor: Color,
    val icon: ImageVector,
    val previewAnimals: List<String>,
    val onClick: () -> Unit,
)

@Composable
fun PlayHubScreen(
    isProUnlocked: Boolean,
    onOpenSoundMemory: () -> Unit,
    onOpenHabitatSorter: () -> Unit,
    onOpenHideAndSeek: () -> Unit,
    onOpenBabyParentMatch: () -> Unit,
    onOpenNightFlashlight: () -> Unit,
    onOpenSoundQuiz: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenDrawer: () -> Unit = {},
) {
    val isTablet = isTabletLayout()
    val columns = if (isTablet) 2 else 1
    val games = listOf(
        MiniGameEntry(
            badgeText = if (isProUnlocked) "Easy & Explorer Modes" else "Free Easy · Pro Explorer",
            title = "Sound Memory Match",
            subtitle = "Flip picture and speaker cards to match each animal with its real voice.",
            containerColor = Color(0xFFDCEAD9),
            icon = Icons.Rounded.GridView,
            previewAnimals = listOf("Lion", "Elephant", "Owl"),
            onClick = onOpenSoundMemory,
        ),
        MiniGameEntry(
            badgeText = if (isProUnlocked) "8-Animal & Endless Modes" else "Free Round · Pro Endless",
            title = "Habitat Sorter",
            subtitle = "Drag or tap each animal home to the Farm, Jungle, or Ocean.",
            containerColor = Color(0xFFD7EBEF),
            icon = Icons.Rounded.Forest,
            previewAnimals = listOf("Cow", "Monkey", "Humpback Whale"),
            onClick = onOpenHabitatSorter,
        ),
        MiniGameEntry(
            badgeText = if (isProUnlocked) "3 Nature Scenes" else "2 Free Scenes · Pro Ocean Reef",
            title = "Who's Hiding?",
            subtitle = "Listen for a hidden voice, watch the gentle rustle, and peek behind 3 spots.",
            containerColor = Color(0xFFF4DFD2),
            icon = Icons.Rounded.Visibility,
            previewAnimals = listOf("Leopard", "Sheep", "Otter"),
            onClick = onOpenHideAndSeek,
        ),
        MiniGameEntry(
            badgeText = "Animal Families · Ages 2–5",
            title = "Baby & Parent Match",
            subtitle = "Help each parent animal find its baby—like Sheep & Lamb, Cow & Calf, and Lion & Cub.",
            containerColor = Color(0xFFE5E0EF),
            icon = Icons.Rounded.Favorite,
            previewAnimals = listOf("Sheep", "Cat", "Duck"),
            onClick = onOpenBabyParentMatch,
        ),
        MiniGameEntry(
            badgeText = "Bedtime Calm · Ages 2–5",
            title = "Night Safari Flashlight",
            subtitle = "Slide a soft golden flashlight across the dark forest to spot sleepy animals by sound.",
            containerColor = Color(0xFFE6EBC2),
            icon = Icons.Rounded.Bedtime,
            previewAnimals = listOf("Owl", "Wolf", "Humpback Whale"),
            onClick = onOpenNightFlashlight,
        ),
        MiniGameEntry(
            badgeText = "10 Questions · 2 Modes",
            title = "Sound Quiz",
            subtitle = "Guess the Animal or Find the Voice across Farm, Jungle, and Ocean habitats.",
            containerColor = Color(0xFFF9E7A9),
            icon = Icons.Rounded.Hearing,
            previewAnimals = listOf("Cow", "Monkey", "Dog"),
            onClick = onOpenSoundQuiz,
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isTablet) 28.dp else 22.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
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
                    Icon(Icons.Rounded.Extension, contentDescription = null, tint = Color(0xFFF6D05A))
                }
            }
            Text(
                text = "Play & Learn",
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
            title = "Sound mini-games.",
            subtitle = "Gentle listening games for curious little ears.",
        )

        Spacer(Modifier.height(22.dp))

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            games.chunked(columns).forEach { rowGames ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rowGames.forEach { game ->
                        MiniGameCard(
                            badgeText = game.badgeText,
                            title = game.title,
                            subtitle = game.subtitle,
                            containerColor = game.containerColor,
                            icon = game.icon,
                            previewAnimals = game.previewAnimals,
                            onClick = game.onClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowGames.size < columns) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MiniGameCard(
    badgeText: String,
    title: String,
    subtitle: String,
    containerColor: Color,
    icon: ImageVector,
    previewAnimals: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = themedPastel(containerColor)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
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
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forest,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = title,
                fontSize = 24.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Ink.copy(alpha = 0.78f),
                modifier = Modifier.padding(top = 6.dp),
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    previewAnimals.forEach { animalName ->
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(WildEchoPalette.chipBacking),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimalArt(name = animalName, modifier = Modifier.size(38.dp))
                        }
                    }
                }
                FilledIconButton(
                    onClick = onClick,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Forest,
                        contentColor = OnForest,
                    ),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Play $title")
                }
            }
        }
    }
}

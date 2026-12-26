package com.origo.wildecho.ui

import com.origo.wildecho.data.AuthUser
import com.origo.wildecho.data.BadgeStatus
import com.origo.wildecho.data.ExplorerProgress
import com.origo.wildecho.data.evaluateBadges
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun StickerBookDialog(
    progress: ExplorerProgress,
    favorites: Set<String>,
    currentUser: AuthUser? = null,
    onOpenAccount: () -> Unit = {},
    onViewFavorites: () -> Unit,
    onDismiss: () -> Unit,
) {
    val badges = evaluateBadges(progress, favorites)
    val unlockedCount = badges.count { it.unlocked }
    val columns = if (isTabletLayout()) 3 else 2

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = Cream,
            tonalElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SAFARI STICKER BOOK",
                            color = Forest,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                        )
                        Text(
                            text = "Your little safari",
                            fontSize = 26.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                        )
                        if (currentUser != null) {
                            Text(
                                text = "Signed in as ${currentUser.name}",
                                fontSize = 12.sp,
                                color = Muted,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close sticker book", tint = Ink)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatPill(
                        label = "Badges",
                        value = "$unlockedCount/${badges.size}",
                        modifier = Modifier.weight(1f),
                    )
                    StatPill(
                        label = "Heard",
                        value = "${progress.listenedAnimals.size}",
                        modifier = Modifier.weight(1f),
                    )
                    StatPill(
                        label = "Favorites",
                        value = "${favorites.size}",
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    badges.chunked(columns).forEach { rowBadges ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowBadges.forEach { status ->
                                StickerCard(
                                    status = status,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - rowBadges.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onOpenAccount) {
                        Text(
                            text = if (currentUser != null) "Account" else "Parent sign in",
                            color = Forest,
                        )
                    }
                    Row {
                        TextButton(onClick = onDismiss) {
                            Text("Close")
                        }
                        TextButton(onClick = onViewFavorites) {
                            Text("View favorites", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = Color(0xFFF0F2E7),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Forest,
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = Muted,
            )
        }
    }
}

@Composable
private fun StickerCard(
    status: BadgeStatus,
    modifier: Modifier = Modifier,
) {
    val badge = status.badge
    val containerColor = if (status.unlocked) badge.color else Color(0xFFF4F3EC)
    val borderColor = if (status.unlocked) Forest.copy(alpha = 0.45f) else Color(0xFFE4E4D8)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(if (status.unlocked) Color.White else Color(0xFFE7E6DD)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (status.unlocked) badge.icon else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (status.unlocked) Forest else Muted,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (status.unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Earned",
                        tint = Forest,
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.TopEnd),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = badge.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (status.unlocked) Ink else Muted,
                textAlign = TextAlign.Center,
            )
            Text(
                text = badge.description,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = if (status.unlocked) Ink.copy(alpha = 0.78f) else Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 3.dp),
            )

            Spacer(Modifier.height(8.dp))

            if (status.unlocked) {
                Text(
                    text = "Earned!",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Forest,
                )
            } else {
                LinearProgressIndicator(
                    progress = { status.clampedCurrent.toFloat() / status.target.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = Forest,
                    trackColor = Color(0xFFE1E2D7),
                )
                Text(
                    text = "${status.clampedCurrent} / ${status.target}",
                    fontSize = 10.sp,
                    color = Muted,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

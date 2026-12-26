package com.origo.wildecho.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import com.origo.wildecho.data.SpeciesInfo

/**
 * "Junior Field Guide" educational card strip for the Sound Explorer screen:
 * - Species Passport Pill Row (Animal Class, Region, Superpower) — Free
 * - Swipeable Fact Cards via HorizontalPager (#1–#3 Free, #4 gated behind wild_echo_pro)
 * - "Listen & Learn" Read-Aloud TTS button on every unlocked card
 */
@Composable
fun JuniorFieldGuideSection(
    animalName: String,
    speciesInfo: SpeciesInfo,
    isProUnlocked: Boolean,
    speakingCardIndex: Int?,
    onToggleReadAloud: (cardIndex: Int, text: String) -> Unit,
    onUnlockProFact: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val facts = speciesInfo.factCards
    val pagerState = rememberPagerState(pageCount = { facts.size })

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 22.dp, bottom = 28.dp),
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = Forest,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Junior Field Guide",
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Ink,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Swipe facts",
                fontSize = 11.sp,
                color = Muted,
            )
        }

        // Species Passport Pill Row (Class, Region, Superpower — always Free)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PassportPill(
                icon = Icons.Rounded.Category,
                label = speciesInfo.animalClass,
                containerColor = ForestSoft,
                accentColor = Forest,
            )
            PassportPill(
                icon = Icons.Rounded.Public,
                label = speciesInfo.region,
                containerColor = themedPastel(Color(0xFFD7EBEF)),
                accentColor = themedAccent(Color(0xFF2E6E82)),
            )
            PassportPill(
                icon = Icons.Rounded.AutoAwesome,
                label = speciesInfo.superpowerBadge,
                containerColor = WildEchoPalette.warmSurface,
                accentColor = WildEchoPalette.warmAccent,
            )
        }

        // Swipeable Fact Cards (Fact #1–#3 Free, Fact #4 Pro)
        if (facts.isNotEmpty()) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(end = 16.dp),
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val isProCard = page >= 3
                val isLocked = isProCard && !isProUnlocked
                val factText = facts[page]
                val isSpeaking = speakingCardIndex == page

                if (isLocked) {
                    LockedDeepDiveFactCard(
                        animalName = animalName,
                        factNumber = page + 1,
                        totalFacts = facts.size,
                        onUnlockClick = onUnlockProFact,
                    )
                } else {
                    SpeciesFactCard(
                        factNumber = page + 1,
                        totalFacts = facts.size,
                        isProCard = isProCard,
                        factText = factText,
                        isSpeaking = isSpeaking,
                        onToggleReadAloud = { onToggleReadAloud(page, factText) },
                    )
                }
            }

            // Page Indicator Dots
            if (facts.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(facts.size) { idx ->
                        val selected = pagerState.currentPage == idx
                        val lockedDot = idx >= 3 && !isProUnlocked
                        if (lockedDot) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Pro fact",
                                tint = if (selected) WildEchoPalette.warmAccent else WildEchoPalette.warmAccent.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (selected) 14.dp else 11.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(width = if (selected) 20.dp else 7.dp, height = 7.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Forest else Hairline),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PassportPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    accentColor: Color,
) {
    Surface(
        color = containerColor,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink,
            )
        }
    }
}

@Composable
private fun SpeciesFactCard(
    factNumber: Int,
    totalFacts: Int,
    isProCard: Boolean,
    factText: String,
    isSpeaking: Boolean,
    onToggleReadAloud: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = WildEchoPalette.warmSurface,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSpeaking) Forest else WildEchoPalette.warmBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 178.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isProCard) {
                        "DEEP-DIVE · FACT $factNumber OF $totalFacts"
                    } else {
                        "FIELD FACT $factNumber OF $totalFacts"
                    },
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isProCard) WildEchoPalette.warmAccent else Forest,
                )
                if (isProCard) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = WildEchoPalette.warmAccent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = factText,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = Ink,
            )

            Spacer(Modifier.height(14.dp))

            FilledTonalButton(
                onClick = onToggleReadAloud,
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isSpeaking) Forest else WildEchoPalette.chipBacking,
                    contentColor = if (isSpeaking) OnForest else Forest,
                ),
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isSpeaking) "Stop reading aloud" else "Listen and learn",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isSpeaking) "Stop Reading" else "Listen & Learn",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun LockedDeepDiveFactCard(
    animalName: String,
    factNumber: Int,
    totalFacts: Int,
    onUnlockClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SoftSurface),
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 178.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "PRO DEEP-DIVE · FACT $factNumber OF $totalFacts",
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                    color = WildEchoPalette.warmAccent,
                )
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked Pro fact",
                    tint = WildEchoPalette.warmAccent,
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Discover the secret deep-dive superpower fact about the $animalName with Wild Echo Pro.",
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = Muted,
            )

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onUnlockClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Forest,
                    contentColor = OnForest,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Unlock Fact #$factNumber", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

package com.origo.wildecho.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.BuildConfig
import com.origo.wildecho.R
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.animals
import com.origo.wildecho.data.clipsFor

@Composable
fun SettingsScreen(
    audio: SoundEngine,
    favorites: Int,
    isProUnlocked: Boolean = false,
    restoreStatusMessage: String? = null,
    onRestorePurchases: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {},
    debugSimulateFree: Boolean = false,
    onToggleDebugSimulateFree: (Boolean) -> Unit = {},
) {
    val playableAnimalCount = remember { animals.count { clipsFor(it).isNotEmpty() } }
    val discoverLabel = pluralStringResource(
        R.plurals.animal_discover_count,
        playableAnimalCount,
        playableAnimalCount,
    )
    val favoritesLabel = pluralStringResource(
        R.plurals.favorite_sound_count,
        favorites,
        favorites,
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Heading("Settings", "Make this safari your own.", Modifier.padding(top = 22.dp, bottom = 28.dp))

        Surface(color = Color(0xFFF0F2E7), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(22.dp)) {
                Text("Listening preferences", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Row(
                    Modifier.padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Loop sounds", fontWeight = FontWeight.SemiBold)
                        Text("Keep the animal calls going", fontSize = 12.sp, color = Muted)
                    }
                    Switch(
                        checked = audio.loop,
                        onCheckedChange = { audio.loop = it },
                        modifier = Modifier.semantics { contentDescription = "Loop sounds by default" },
                    )
                }
                Text(
                    text = "Volume · ${(audio.volume * 100).toInt()}%",
                    modifier = Modifier.padding(top = 18.dp),
                    fontWeight = FontWeight.SemiBold,
                )
                Slider(
                    value = audio.volume,
                    onValueChange = { audio.volume = it },
                    modifier = Modifier.semantics { contentDescription = "Default volume" },
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Surface(color = Color(0xFFF8EACB), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(22.dp)) {
                Text("Made for curious ears", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text(
                    text = "$discoverLabel\n$favoritesLabel\n10 questions in every quiz",
                    modifier = Modifier.padding(top = 12.dp),
                    color = Ink,
                    lineHeight = 26.sp,
                )
                Text(
                    text = "Original calm illustrations, offline animal sounds, bedtime stories, and mini-games built for little explorers. Prehistoric sounds are labeled fantasy effects.",
                    modifier = Modifier.padding(top = 16.dp),
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Surface(color = Color(0xFFF0F2E7), shape = RoundedCornerShape(24.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column {
                    Text("Parents & Privacy", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Ink)
                    Text(
                        text = if (isProUnlocked) {
                            "Wild Echo Pro is active. Grown-up check required below."
                        } else {
                            "Manage purchases and view our privacy policy with a grown-up check."
                        },
                        fontSize = 12.sp,
                        color = Muted,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Restore Purchases", fontWeight = FontWeight.SemiBold)
                }
                if (restoreStatusMessage != null) {
                    Text(
                        text = restoreStatusMessage,
                        fontSize = 12.sp,
                        color = Forest,
                        lineHeight = 18.sp,
                    )
                }
                OutlinedButton(
                    onClick = onOpenPrivacyPolicy,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Rounded.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Privacy Policy", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (BuildConfig.DEBUG) {
            Spacer(Modifier.height(20.dp))
            Surface(color = Color(0xFFEDEBE2), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(22.dp)) {
                    Text("Developer Testing (Debug only)", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Simulate Free User", fontWeight = FontWeight.SemiBold, color = Ink)
                            Text("Lock Pro content to test Parental Gate & RevenueCat Paywall", fontSize = 12.sp, color = Muted)
                        }
                        Switch(
                            checked = debugSimulateFree,
                            onCheckedChange = onToggleDebugSimulateFree,
                            modifier = Modifier.semantics { contentDescription = "Simulate Free User" },
                        )
                    }
                }
            }
        }

        Text(
            text = "Wild Echo ${BuildConfig.VERSION_NAME}\nA little closer to the wild.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            textAlign = TextAlign.Center,
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 21.sp,
        )
    }
}

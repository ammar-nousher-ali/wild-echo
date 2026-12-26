package com.origo.wildecho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.BuildConfig
import com.origo.wildecho.R
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.AuthUser
import com.origo.wildecho.data.animals
import com.origo.wildecho.data.clipsFor

@Composable
fun AppNavigationDrawerSheet(
    currentUser: AuthUser?,
    isSettingsSelected: Boolean,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = Cream,
        drawerContentColor = Ink,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(min = 280.dp, max = 320.dp),
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Drawer Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = WildEchoPalette.brandTileBg,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = Color(0xFFF6D05A),
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                ) {
                    Text(
                        text = "Wild Echo",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Ink,
                    )
                    Text(
                        text = currentUser?.name ?: "A little closer to the wild.",
                        fontSize = 12.sp,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close navigation drawer",
                        tint = Ink,
                    )
                }
            }

            HorizontalDivider(color = Hairline)

            Spacer(Modifier.height(14.dp))

            NavigationDrawerItem(
                label = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    )
                },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                    )
                },
                selected = isSettingsSelected,
                onClick = onOpenSettings,
                shape = RoundedCornerShape(16.dp),
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = ForestSoft,
                    selectedIconColor = Forest,
                    selectedTextColor = Forest,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = Ink,
                    unselectedTextColor = Ink,
                ),
                modifier = Modifier.padding(horizontal = 14.dp),
            )

            Spacer(Modifier.weight(1f))

            HorizontalDivider(color = Hairline)

            Text(
                text = "Wild Echo ${BuildConfig.VERSION_NAME}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                color = Muted,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
fun SettingsScreen(
    audio: SoundEngine,
    favorites: Int,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSelectThemeMode: (ThemeMode) -> Unit = {},
    currentUser: AuthUser? = null,
    isAuthBusy: Boolean = false,
    onOpenSignIn: () -> Unit = {},
    onOpenSignUp: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {},
    onBack: () -> Unit = {},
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

    AdaptiveCenteredContainer(maxWidth = 680.dp) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Text(
                    text = "SETTINGS",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                )
                Spacer(Modifier.size(48.dp))
            }

            Heading("Settings", "Make this safari your own.", Modifier.padding(top = 12.dp, bottom = 26.dp))

            Surface(color = ForestSoft, shape = RoundedCornerShape(24.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("Parent Account", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Ink)
                    if (currentUser != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Forest),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = currentUser.name.firstOrNull()?.uppercase() ?: "W",
                                    color = OnForest,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Ink,
                                )
                                Text(
                                    text = currentUser.email,
                                    fontSize = 13.sp,
                                    color = Muted,
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            enabled = !isAuthBusy,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isAuthBusy) "Signing out…" else "Sign Out", fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Text(
                            text = "Sign in or create a grown-up account for Wild Echo. Core animal sounds and starter stories always work offline.",
                            fontSize = 13.sp,
                            color = Ink.copy(alpha = 0.78f),
                            lineHeight = 19.sp,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onOpenSignIn,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Forest,
                                    contentColor = OnForest,
                                ),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign In", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onOpenSignUp,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign Up", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Surface(color = TintedSurface, shape = RoundedCornerShape(24.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column {
                        Text("Appearance", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Ink)
                        Text(
                            text = "Switch between warm daylight and low-glare deep forest dark mode.",
                            fontSize = 12.sp,
                            color = Muted,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    Surface(
                        color = SoftSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                ThemeMode.SYSTEM to Icons.Rounded.BrightnessAuto,
                                ThemeMode.LIGHT to Icons.Rounded.LightMode,
                                ThemeMode.DARK to Icons.Rounded.DarkMode,
                            ).forEach { (mode, icon) ->
                                val selected = themeMode == mode
                                Surface(
                                    onClick = { onSelectThemeMode(mode) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) Forest else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp),
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) OnForest else Ink,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = mode.label,
                                            color = if (selected) OnForest else Ink,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Surface(color = TintedSurface, shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(22.dp)) {
                    Text("Listening preferences", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Ink)
                    Row(
                        Modifier.padding(top = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Loop sounds", fontWeight = FontWeight.SemiBold, color = Ink)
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
                        color = Ink,
                    )
                    Slider(
                        value = audio.volume,
                        onValueChange = { audio.volume = it },
                        modifier = Modifier.semantics { contentDescription = "Default volume" },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Surface(color = WildEchoPalette.warmSurface, shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(22.dp)) {
                    Text("Made for curious ears", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Ink)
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
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Safari Sticker Book", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Surface(color = TintedSurface, shape = RoundedCornerShape(24.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column {
                        Text("Parents & Privacy", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Ink)
                        Text(
                            text = "Wild Echo works offline with no ads. View our privacy policy with a grown-up check.",
                            fontSize = 12.sp,
                            color = Muted,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 4.dp),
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

            Text(
                text = "Wild Echo ${BuildConfig.VERSION_NAME}\nA little closer to the wild.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, bottom = 24.dp),
                textAlign = TextAlign.Center,
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 21.sp,
            )
        }
    }
}

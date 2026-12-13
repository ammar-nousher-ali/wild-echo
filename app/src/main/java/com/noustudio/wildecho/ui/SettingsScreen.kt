package com.noustudio.wildecho.ui

import com.noustudio.wildecho.BuildConfig
import com.noustudio.wildecho.audio.SoundEngine
import com.noustudio.wildecho.data.animals
import com.noustudio.wildecho.data.suppliedClips
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Composable
fun SettingsScreen(
    audio: SoundEngine,
    favorites: Int,
    debugSimulateFree: Boolean = false,
    onToggleDebugSimulateFree: (Boolean) -> Unit = {},
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Heading("Settings", "Make this safari your own.",Modifier.padding(top=22.dp,bottom=28.dp))
        Surface(color=Color(0xFFF0F2E7),shape=RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(22.dp)) {
                Text("Listening preferences",fontWeight=FontWeight.Bold,fontSize=19.sp)
                Row(Modifier.padding(top=16.dp),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Loop sounds",fontWeight=FontWeight.SemiBold); Text("Keep the animal calls going",fontSize=12.sp,color=Muted) }; Switch(audio.loop,{audio.loop=it},modifier=Modifier.semantics { contentDescription="Loop sounds by default" }) }
                Text("Volume · ${(audio.volume*100).toInt()}%",Modifier.padding(top=18.dp),fontWeight=FontWeight.SemiBold)
                Slider(audio.volume,{audio.volume=it},modifier=Modifier.semantics { contentDescription="Default volume" })
            }
        }
        Spacer(Modifier.height(20.dp))
        Surface(color=Color(0xFFF8EACB),shape=RoundedCornerShape(24.dp)) { Column(Modifier.padding(22.dp)) { Text("Made for curious ears",fontWeight=FontWeight.Bold,fontSize=19.sp); Text("${animals.size} animals to discover\n$favorites favorite sounds saved\n10 questions in every quiz",Modifier.padding(top=12.dp),color=Ink,lineHeight=26.sp); Text("Original eyeless illustrations. Supplied clips are used for ${suppliedClips.count { (_, clips) -> clips.any { it.kind == "Supplied audio" } }} animals; animals without clips show an unavailable state. Dinosaur clips are labeled fantasy effects. Alternate clips are available in the player. Everything plays offline.",Modifier.padding(top=16.dp),color=Muted,fontSize=13.sp,lineHeight=20.sp) } }
        if (BuildConfig.DEBUG) {
            Spacer(Modifier.height(20.dp))
            Surface(color = Color(0xFFEDEBE2), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(22.dp)) {
                    Text("Developer Testing (Debug only)", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Simulate Free User", fontWeight = FontWeight.SemiBold, color = Ink)
                            Text("Lock Pro stories to test Parental Gate & RevenueCat Paywall", fontSize = 12.sp, color = Muted)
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
        Text("ZooSounds 1.0\nA little closer to the wild.",Modifier.fillMaxWidth().padding(top=32.dp),textAlign=androidx.compose.ui.text.style.TextAlign.Center,color=Muted,fontSize=12.sp,lineHeight=21.sp)
    }
}

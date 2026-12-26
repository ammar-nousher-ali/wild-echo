package com.origo.wildecho.ui

import com.origo.wildecho.R
import com.origo.wildecho.audio.SoundEngine
import com.origo.wildecho.data.Animal
import com.origo.wildecho.data.animals
import com.origo.wildecho.data.clipsFor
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.pluralStringResource

@Composable
internal fun AnimalBrowser(
    onlyFavorites: Boolean,
    favorites: Set<String>,
    audio: SoundEngine,
    open: (Animal) -> Unit,
    favorite: (String) -> Unit,
    profile: () -> Unit,
    onToggleFavoritesFilter: ((Boolean) -> Unit)? = null,
    onOpenDrawer: () -> Unit = {},
) {
    var search by rememberSaveable { mutableStateOf("") }; var category by rememberSaveable { mutableStateOf("All") }
    val filtered = animals.filter {
        clipsFor(it).isNotEmpty() &&
            (!onlyFavorites || it.name in favorites) &&
            (category == "All" || it.category == category) &&
            (it.name.contains(search, true) || it.sound.contains(search, true))
    }
    val isTablet = isTabletLayout()
    val horizontalPadding = if (isTablet) 28.dp else 22.dp
    LazyVerticalGrid(columns=GridCells.Adaptive(minSize=168.dp),contentPadding=PaddingValues(start=horizontalPadding,end=horizontalPadding,bottom=24.dp),horizontalArrangement=Arrangement.spacedBy(14.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item(span={GridItemSpan(maxLineSpan)}) {
            Column {
                Row(Modifier.fillMaxWidth().padding(top=14.dp,bottom=22.dp),verticalAlignment=Alignment.CenterVertically) {
                    IconButton(onClick=onOpenDrawer,modifier=Modifier.size(48.dp)) { Icon(Icons.Rounded.Menu,"Open settings menu",tint=Ink) }
                    Spacer(Modifier.width(4.dp))
                    Surface(shape=RoundedCornerShape(13.dp),color=WildEchoPalette.brandTileBg,modifier=Modifier.size(40.dp)) { Box(contentAlignment=Alignment.Center) { Icon(Icons.Rounded.GraphicEq,null,tint=Color(0xFFF6D05A)) } }
                    Text("Wild Echo",Modifier.weight(1f).padding(start=10.dp),fontSize=24.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=(-1).sp)
                    FilledTonalIconButton(onClick=profile,colors=IconButtonDefaults.filledTonalIconButtonColors(containerColor=WildEchoPalette.profileTileBg),modifier=Modifier.size(48.dp)) { Icon(Icons.Rounded.PersonOutline,"Open explorer profile",tint=Ink) }
                }
                Heading(if(onlyFavorites) "Your wild favorites" else "A world of wild sounds.",if(onlyFavorites) "Keep your favorite calls close." else "Little sounds. Big discoveries.")
                Spacer(Modifier.height(22.dp))
                OutlinedTextField(value=search,onValueChange={search=it},modifier=Modifier.widthIn(max=560.dp).fillMaxWidth(),placeholder={Text("Search animals or sounds",fontSize=14.sp)},leadingIcon={Icon(Icons.Rounded.Search,null,tint=Muted)},trailingIcon={if(search.isNotEmpty()) IconButton(onClick={search=""}){Icon(Icons.Rounded.Close,"Clear search")}},singleLine=true,shape=RoundedCornerShape(18.dp),colors=OutlinedTextFieldDefaults.colors(unfocusedContainerColor=SoftSurface,focusedContainerColor=SoftSurface,unfocusedBorderColor=Color.Transparent,focusedBorderColor=Forest))
                Spacer(Modifier.height(26.dp))
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Text("Explore Sounds",fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f)); Text(pluralStringResource(R.plurals.animal_count, filtered.size, filtered.size),color=Muted,fontSize=12.sp) }
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(top=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    if (onToggleFavoritesFilter != null) {
                        FilterChip(
                            selected = onlyFavorites,
                            onClick = { onToggleFavoritesFilter(!onlyFavorites) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (onlyFavorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (favorites.isNotEmpty()) "Favorites (${favorites.size})" else "Favorites",
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(24.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = onlyFavorites,
                                borderColor = Hairline,
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Forest,
                                selectedLabelColor = OnForest,
                                selectedLeadingIconColor = OnForest,
                                containerColor = Cream,
                                iconColor = Forest,
                            ),
                        )
                    }
                    listOf("All","Farm","Jungle","Ocean","Birds","Pets","Grassland","Wetlands","Insects","Prehistoric").forEach { label -> FilterChip(selected=!onlyFavorites && category==label,onClick={ onToggleFavoritesFilter?.invoke(false); category=label },label={Text(label,modifier=Modifier.padding(horizontal=9.dp))},modifier=Modifier.heightIn(min=48.dp),shape=RoundedCornerShape(24.dp),border=FilterChipDefaults.filterChipBorder(enabled=true,selected=!onlyFavorites && category==label,borderColor=Hairline),colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Forest,selectedLabelColor=OnForest,containerColor=Cream)) }
                }
            }
        }
        if(filtered.isEmpty()) item(span={GridItemSpan(maxLineSpan)}) { Column(Modifier.fillMaxWidth().padding(vertical=40.dp),horizontalAlignment=Alignment.CenterHorizontally) { Icon(Icons.Rounded.FavoriteBorder,null,tint=Forest,modifier=Modifier.size(40.dp)); Text(if(onlyFavorites) "No favorites here yet" else "No animals found",Modifier.padding(top=16.dp),fontWeight=FontWeight.Bold); Text(if(onlyFavorites) "Tap a heart to save an animal." else "Try a different sound or category.",color=Muted) } }
        items(filtered,key={it.name}) { animal ->
            Card(onClick={open(animal)},shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=themedPastel(animal.color))) {
                Box(Modifier.fillMaxWidth().height(160.dp)) {
                    AnimalArt(animal.name,Modifier.fillMaxSize().padding(top=10.dp,start=12.dp,end=12.dp))
                    IconButton(onClick={favorite(animal.name)},modifier=Modifier.align(Alignment.TopEnd).size(48.dp)) { Icon(if(animal.name in favorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,if(animal.name in favorites) "Remove ${animal.name} from favorites" else "Favorite ${animal.name}",tint=Forest,modifier=Modifier.size(19.dp)) }
                    FilledIconButton(enabled=clipsFor(animal).isNotEmpty(),onClick={audio.toggle(animal)},modifier=Modifier.align(Alignment.BottomStart).padding(start=12.dp).size(48.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=WildEchoPalette.chipBacking,contentColor=Forest)) { Icon(if(audio.current==animal.name && audio.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,"${if(audio.current==animal.name && audio.playing) "Pause" else "Play"} ${animal.sound}") }
                }
                Text(animal.name,Modifier.fillMaxWidth().padding(start=14.dp,end=12.dp,top=10.dp).heightIn(min=48.dp),fontWeight=FontWeight.Bold,fontSize=17.sp,lineHeight=22.sp,color=Ink)
                Row(Modifier.fillMaxWidth().padding(start=14.dp,end=10.dp,bottom=12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(animal.sound,Modifier.weight(1f),color=Ink.copy(alpha=.74f),fontSize=12.sp)
                    FilledIconButton(enabled=clipsFor(animal).isNotEmpty(),onClick={audio.toggle(animal)},modifier=Modifier.size(48.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=Forest,contentColor=OnForest)) { Icon(if(audio.current==animal.name && audio.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,"Quick play ${animal.name}",modifier=Modifier.size(23.dp)) }
                }
            }
        }
        item(span={GridItemSpan(maxLineSpan)}) { Text("LISTEN  ·  LEARN  ·  LOVE THE WILD",Modifier.fillMaxWidth().padding(top=8.dp),textAlign=androidx.compose.ui.text.style.TextAlign.Center,fontSize=10.sp,letterSpacing=2.sp,color=Muted) }
    }
}

package com.zoosounds.wildecho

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily

@Composable
fun QuizScreen(audio:SoundEngine,close:()->Unit) {
    val options=listOf("Cow", "Lion", "Dog", "Monkey").map { name -> animals.first { it.name == name } }
    val sequence=listOf(1,2,0,3,2,1,3,0,1,2)
    var question by rememberSaveable { mutableIntStateOf(0) }; var score by rememberSaveable { mutableIntStateOf(0) }; var answer by rememberSaveable { mutableStateOf<String?>(null) }
    var finished by rememberSaveable { mutableStateOf(false) }
    val target=options[sequence[question]]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=22.dp)) {
        Row(Modifier.fillMaxWidth().padding(top=8.dp),verticalAlignment=Alignment.CenterVertically) { IconButton(onClick=close){Icon(Icons.AutoMirrored.Rounded.ArrowBack,"Leave quiz")}; Text("Quiz Mode",Modifier.weight(1f),fontWeight=FontWeight.Bold,fontSize=19.sp); Surface(color=Color(0xFFE8EFD9),shape=CircleShape) { Text("Score: $score/10",Modifier.padding(horizontal=12.dp,vertical=8.dp),color=Forest,fontWeight=FontWeight.Bold,fontSize=12.sp) }; IconButton(onClick=close){Icon(Icons.Rounded.Close,"Close quiz")} }
        if(finished) {
            Column(Modifier.fillMaxWidth().padding(vertical=60.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.EmojiEvents,null,tint=Color(0xFFE2AD39),modifier=Modifier.size(90.dp)); Text("Wildly well done!",fontSize=30.sp,fontFamily=FontFamily.Serif,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=20.dp)); Text("You matched $score of 10 animal sounds.",Modifier.padding(vertical=16.dp),color=Muted)
                Button(onClick={question=0;score=0;answer=null;finished=false},modifier=Modifier.fillMaxWidth().height(56.dp)) { Text("Play again") }; TextButton(onClick=close,modifier=Modifier.heightIn(min=48.dp)) { Text("Back to exploring") }
            }
        } else {
            LinearProgressIndicator(progress={question/10f},modifier=Modifier.fillMaxWidth().padding(top=15.dp).height(5.dp).clip(CircleShape),trackColor=Color(0xFFE5E9DC))
            Text("QUESTION ${question+1} OF 10",Modifier.align(Alignment.CenterHorizontally).padding(top=25.dp),color=Forest,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
            Text("Guess the Sound",Modifier.align(Alignment.CenterHorizontally).padding(top=9.dp),fontFamily=FontFamily.Serif,fontSize=30.sp,fontWeight=FontWeight.Bold)
            Text("Listen closely. Who do you hear?",Modifier.align(Alignment.CenterHorizontally).padding(top=8.dp),fontSize=14.sp,color=Muted)
            FilledIconButton(onClick={audio.toggle(target)},modifier=Modifier.align(Alignment.CenterHorizontally).padding(top=22.dp).size(86.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=Color(0xFFF6D05A),contentColor=Ink)) { Icon(if(audio.playing) Icons.Rounded.Pause else Icons.AutoMirrored.Rounded.VolumeUp,"Play mystery animal sound",modifier=Modifier.size(37.dp)) }
            Waveform(audio.playing,Modifier.align(Alignment.CenterHorizontally).padding(top=12.dp,bottom=18.dp).width(110.dp).height(25.dp))
            options.chunked(2).forEach { row -> Row(Modifier.fillMaxWidth().padding(bottom=12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) { row.forEach { animal ->
                val correct=answer!=null && animal.name==target.name; val wrong=answer==animal.name && !correct
                Card(onClick={if(answer==null) { answer=animal.name; if(animal.name==target.name) score++; audio.stop() }},modifier=Modifier.weight(1f).semantics { selected=answer==animal.name },shape=RoundedCornerShape(21.dp),border=BorderStroke(if(correct||wrong) 2.dp else 1.dp,if(correct) Forest else if(wrong) Color(0xFFC55E3B) else Color(0xFFE5E5D9)),colors=CardDefaults.cardColors(containerColor=if(correct) Color(0xFFE4EFDE) else if(wrong) Color(0xFFFBE7DC) else Color(0xFFF6F4EA))) {
                    Box(Modifier.fillMaxWidth()) { AnimalArt(animal.name,Modifier.fillMaxWidth().height(116.dp).padding(top=8.dp)); if(correct||wrong) Icon(if(correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,if(correct) "Correct answer" else "Incorrect answer",tint=if(correct) Forest else Color(0xFFC55E3B),modifier=Modifier.align(Alignment.TopEnd).padding(9.dp).size(22.dp)) }
                    Text(animal.name,Modifier.align(Alignment.CenterHorizontally).padding(bottom=14.dp),fontWeight=FontWeight.Bold,fontSize=16.sp)
                }
            } } }
            Text(if(answer==null) "Tap an animal to make your guess" else if(answer==target.name) "That's right! It's the ${target.name.lowercase()}." else "It's the ${target.name.lowercase()}! Listen for the ${target.sound.lowercase()}.",Modifier.fillMaxWidth().padding(vertical=6.dp).semantics { liveRegion=LiveRegionMode.Polite },textAlign=androidx.compose.ui.text.style.TextAlign.Center,color=if(answer==null) Muted else Forest,fontSize=13.sp)
            Button(onClick={audio.stop(); if(question==9) finished=true else { question++; answer=null }},enabled=answer!=null,modifier=Modifier.fillMaxWidth().padding(top=10.dp,bottom=22.dp).height(56.dp),shape=RoundedCornerShape(17.dp)) { Text(if(question==9) "See Results" else "Next Question",fontWeight=FontWeight.Bold,fontSize=16.sp); Spacer(Modifier.width(12.dp)); Icon(Icons.AutoMirrored.Rounded.ArrowForward,null,modifier=Modifier.size(20.dp)) }
        }
    }
}

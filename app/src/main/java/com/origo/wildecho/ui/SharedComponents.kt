package com.origo.wildecho.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import kotlin.math.sin

@Composable
fun Heading(title:String, subtitle:String, modifier:Modifier=Modifier) {
    Column(modifier) { Text(title,fontSize=30.sp,lineHeight=36.sp,fontFamily=FontFamily.Serif,fontWeight=FontWeight.Bold,letterSpacing=(-.6).sp); Spacer(Modifier.height(6.dp)); Text(subtitle,color=Muted,fontSize=14.sp) }
}

@Composable
fun Waveform(playing:Boolean,modifier:Modifier=Modifier,color:Color=Forest) {
    val transition=rememberInfiniteTransition(label="Sound waves")
    val phase by transition.animateFloat(0f,6.283f,infiniteRepeatable(tween(1100,easing=LinearEasing)),label="Wave phase")
    Canvas(modifier.semantics { contentDescription=if(playing) "Sound playing" else "Sound paused" }) {
        val count=35; val gap=size.width/count
        for(i in 0 until count) {
            val h=if(playing) (0.18f+0.78f*kotlin.math.abs(sin(i*.65f+phase)))*size.height else (0.15f+0.35f*kotlin.math.abs(sin(i*.72f)))*size.height
            drawLine(color.copy(alpha=if(i%3==0) .5f else 1f),Offset(gap*(i+.5f),(size.height-h)/2),Offset(gap*(i+.5f),(size.height+h)/2),gap*.42f,StrokeCap.Round)
        }
    }
}

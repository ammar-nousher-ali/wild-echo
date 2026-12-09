package com.zoosounds.wildecho

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

val Forest = Color(0xFF2E6F40)
val Cream = Color(0xFFFFFDF7)
val Ink = Color(0xFF24382C)
val Muted = Color(0xFF69766A)
data class Animal(val name: String, val sound: String, val category: String, val subtitle: String, val color: Color, val fact: String)
val animals = (listOf(
    Animal("Lion", "Roar", "Jungle", "Safari King", Color(0xFFF9E7A9), "Lions are the only cats that live in groups called ‘prides’."),
    Animal("Elephant", "Trumpet", "Jungle", "Gentle Giant", Color(0xFFDCEAD9), "Elephants use their trunks to breathe, smell, drink, and pick things up."),
    Animal("Cow", "Moo", "Farm", "Meadow Friend", Color(0xFFF4DFD2), "Cows have an excellent sense of smell and can recognize familiar friends."),
    Animal("Owl", "Hoot", "Birds", "Night Explorer", Color(0xFFE5E0EF), "Owls have specialized feathers that help them fly almost silently."),
    Animal("Tiger", "Growl", "Jungle", "Striped Wanderer", Color(0xFFF9D8AF), "Every tiger has a unique pattern of stripes, just like a fingerprint."),
    Animal("Monkey", "Chatter", "Jungle", "Treetop Acrobat", Color(0xFFE6EBC2), "Monkeys use sounds, facial expressions, and body movements to communicate.")
) + additionalAnimals).sortedBy { it.name }

/** Original geometric artwork. Deliberately contains no eyes or eye-like facial marks. */
@Composable
fun AnimalArt(name: String, modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = "$name illustration, eyeless geometric art" }) {
        val unit = minOf(size.width / 200f, size.height / 180f)
        withTransform({ translate((size.width - 200 * unit) / 2, (size.height - 180 * unit) / 2); scale(unit, unit, Offset.Zero) }) {
            fun oval(c: Color, x: Float, y: Float, w: Float, h: Float) = drawOval(c, Offset(x,y), Size(w,h))
            fun circle(c: Color, x: Float, y: Float, r: Float) = drawCircle(c,r,Offset(x,y))
            fun shape(c: Color, vararg points: Pair<Float,Float>) {
                drawPath(Path().apply { moveTo(points[0].first, points[0].second); points.drop(1).forEach { lineTo(it.first,it.second) }; close() },c)
            }
            val gold=Color(0xFFE8AB45); val brown=Color(0xFF905132); val dark=Color(0xFF65432E); val pale=Color(0xFFFFE7B4)
            oval(Color(0x14000000), 39f,158f,125f,12f)
            when(name) {
                "Lion" -> {
                    oval(gold,65f,104f,78f,57f)
                    drawPath(Path().apply { moveTo(139f,143f); cubicTo(183f,150f,179f,101f,165f,116f) },brown,style=Stroke(7f))
                    circle(brown,166f,112f,10f)
                    for(i in 0..11) { val a=i*Math.PI/6; circle(Color(0xFFB96935),100f+43*kotlin.math.cos(a).toFloat(),79f+43*kotlin.math.sin(a).toFloat(),23f) }
                    circle(gold,64f,43f,17f); circle(gold,136f,43f,17f)
                    oval(gold,58f,38f,84f,86f); oval(pale,73f,84f,54f,32f)
                    shape(dark,91f to 85f,109f to 85f,100f to 97f)
                    oval(gold,66f,137f,28f,26f); oval(gold,109f,137f,28f,26f)
                }
                "Elephant" -> {
                    val gray=Color(0xFF8EABA3); val light=Color(0xFFA8C0B7)
                    oval(gray,47f,81f,110f,77f); oval(gray,48f,126f,29f,38f); oval(gray,125f,126f,28f,38f)
                    oval(gray,23f,40f,65f,89f); oval(gray,112f,40f,65f,89f)
                    oval(light,34f,50f,45f,65f); oval(light,123f,50f,44f,65f)
                    oval(gray,64f,30f,74f,91f)
                    drawPath(Path().apply { moveTo(104f,89f); cubicTo(108f,127f,85f,165f,124f,148f) },gray,style=Stroke(23f,cap=androidx.compose.ui.graphics.StrokeCap.Round))
                }
                "Cow" -> {
                    val white=Color(0xFFFFFAEA)
                    shape(gold,65f to 45f,61f to 14f,81f to 40f); shape(gold,120f to 40f,139f to 14f,135f to 49f)
                    oval(brown,25f,44f,58f,27f); oval(brown,118f,44f,58f,27f)
                    oval(white,60f,39f,80f,107f); oval(dark,64f,40f,32f,39f)
                    oval(Color(0xFFE4A58B),57f,103f,87f,47f)
                    oval(white,69f,147f,22f,16f); oval(white,112f,147f,22f,16f)
                }
                "Owl" -> {
                    val plum=Color(0xFF8C739E)
                    shape(plum,51f to 68f,50f to 25f,87f to 49f); shape(plum,114f to 48f,150f to 25f,149f to 71f)
                    oval(plum,49f,43f,102f,117f)
                    oval(Color(0xFFB39AC0),70f,87f,60f,66f)
                    oval(Color(0xFF715C83),42f,80f,28f,67f); oval(Color(0xFF715C83),130f,80f,28f,67f)
                    shape(gold,91f to 78f,109f to 78f,100f to 94f)
                    for(y in listOf(109f,124f,139f)) for(x in listOf(87f,106f)) shape(pale,x to y,(x+7) to (y+5),(x+12) to y)
                    drawLine(gold,Offset(77f,160f),Offset(91f,160f),7f); drawLine(gold,Offset(110f,160f),Offset(124f,160f),7f)
                }
                "Tiger" -> {
                    val orange=Color(0xFFE9A04D)
                    oval(orange,61f,100f,80f,62f); circle(dark,64f,42f,20f); circle(dark,136f,42f,20f)
                    circle(orange,64f,43f,13f); circle(orange,136f,43f,13f); oval(orange,48f,34f,104f,100f)
                    shape(dark,88f to 35f,98f to 35f,96f to 64f); shape(dark,108f to 35f,119f to 39f,109f to 63f)
                    for(y in listOf(73f,91f)) { shape(dark,49f to y,76f to (y+9),51f to (y+12)); shape(dark,150f to y,124f to (y+9),149f to (y+12)) }
                    oval(pale,72f,96f,57f,29f); shape(dark,92f to 94f,108f to 94f,100f to 105f)
                    shape(dark,65f to 130f,89f to 136f,62f to 143f); shape(dark,140f to 130f,115f to 136f,142f to 143f)
                }
                "Monkey" -> {
                    drawPath(Path().apply { moveTo(134f,147f); cubicTo(195f,155f,179f,87f,161f,110f) },brown,style=Stroke(9f,cap=androidx.compose.ui.graphics.StrokeCap.Round))
                    oval(brown,64f,96f,76f,68f); oval(pale,81f,112f,40f,45f)
                    circle(brown,47f,69f,24f); circle(brown,153f,69f,24f); circle(pale,47f,69f,14f); circle(pale,153f,69f,14f)
                    oval(brown,52f,26f,96f,102f); oval(pale,66f,48f,68f,70f)
                    oval(brown,61f,145f,31f,18f); oval(brown,111f,145f,31f,18f)
                    drawPath(Path().apply { moveTo(87f,94f); quadraticTo(100f,105f,114f,94f) },brown,style=Stroke(3f))
                    shape(brown,91f to 30f,103f to 13f,109f to 35f)
                }
//                "Dolphin" -> {
//                    val blue=Color(0xFF6DADB7)
//                    drawPath(Path().apply { moveTo(30f,104f); cubicTo(72f,35f,131f,55f,156f,98f); lineTo(180f,106f); quadraticTo(160f,119f,133f,111f); quadraticTo(82f,143f,30f,104f); close() },blue)
//                    shape(blue,85f to 65f,108f to 30f,117f to 77f); shape(blue,100f to 108f,110f to 147f,132f to 110f)
//                    shape(blue,35f to 103f,12f to 77f,16f to 112f,8f to 136f,44f to 113f)
//                }
                else -> drawExtendedAnimal(name)
            }
        }
    }
}

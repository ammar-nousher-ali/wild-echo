package com.noustudio.wildecho.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** Species silhouettes and markings, intentionally without eyes. Coordinates use a 200 × 180 canvas. */
internal fun DrawScope.drawExtendedAnimal(name: String) {
    val tan=Color(0xFFD7A25B); val brown=Color(0xFF855336); val dark=Color(0xFF443D3C)
    val ivory=Color(0xFFF8EACB); val gray=Color(0xFF8F9F9A); val green=Color(0xFF729452)
    val coral=Color(0xFFD97A51); val gold=Color(0xFFE7B441); val blue=Color(0xFF659AA6)
    fun oval(c:Color,x:Float,y:Float,w:Float,h:Float)=drawOval(c,Offset(x,y),Size(w,h))
    fun dot(c:Color,x:Float,y:Float,r:Float)=drawCircle(c,r,Offset(x,y))
    fun poly(c:Color,vararg p:Pair<Number,Number>) { drawPath(Path().apply { moveTo(p[0].first.toFloat(),p[0].second.toFloat());p.drop(1).forEach { lineTo(it.first.toFloat(),it.second.toFloat()) };close() },c) }
    fun line(c:Color,x:Float,y:Float,xx:Float,yy:Float,w:Float=5f)=drawLine(c,Offset(x,y),Offset(xx,yy),w,StrokeCap.Round)
    fun curve(c:Color,w:Float,x:Float,y:Float,a:Float,b:Float,cc:Float,d:Float,e:Float,f:Float) { drawPath(Path().apply { moveTo(x,y);cubicTo(a,b,cc,d,e,f) },c,style=Stroke(w,cap=StrokeCap.Round)) }
    fun legs(c:Color,short:Boolean=false) { for(x in listOf(62f,80f,126f,145f)) { line(c,x,112f,x-4,if(short) 148f else 160f,10f); line(dark,x-8,if(short) 149f else 161f,x+1,if(short) 149f else 161f,6f) } }
    fun quadruped(c:Color, head:Color=c, short:Boolean=false) {
        legs(c,short); oval(c,49f,74f,111f,59f);oval(head,29f,51f,51f,61f);oval(head,20f,83f,39f,27f)
        poly(c,35 to 61,32 to 32,50 to 53);poly(c,58 to 56,70 to 35,73 to 70)
        curve(c,7f,153f,93f,172f,93f,169f,124f,179f,120f)
    }
    fun spots(c:Color) { for((x,y) in listOf(83f to 89f,107f to 99f,132f to 88f,143f to 111f,91f to 116f)) oval(c,x,y,10f,8f) }
    fun bird(c:Color,wing:Color,beak:Color=gold) {
        line(brown,88f,140f,84f,160f,5f);line(brown,116f,140f,113f,160f,5f)
        line(brown,75f,160f,91f,160f,4f);line(brown,104f,160f,122f,160f,4f)
        poly(c,125 to 105,180 to 103,151 to 132,114 to 129)
        oval(c,57f,68f,93f,77f);oval(c,50f,34f,51f,65f);poly(beak,54 to 57,30 to 65,57 to 73)
        oval(wing,81f,84f,62f,43f)
        for(i in 0..2) line(c,95f+i*12,97f,113f+i*9,119f,3f)
    }
    when(name) {
        "African Grey Parrot","Crow","Dove","Falcon","Robin","Chicken","Rooster","Turkey","Duck","Swan","Penguin" -> {
            when(name) {
                "Penguin" -> {
                    oval(dark,63f,28f,76f,129f);oval(ivory,77f,66f,49f,84f)
                    poly(dark,69 to 69,37 to 127,65 to 115);poly(dark,134 to 69,163 to 127,136 to 113)
                    poly(gold,73 to 48,47 to 58,75 to 64);oval(coral,65f,149f,31f,13f);oval(coral,110f,149f,31f,13f)
                }
                "Swan" -> {
                    oval(ivory,72f,91f,100f,53f);curve(ivory,21f,78f,112f,30f,87f,99f,40f,61f,34f)
                    oval(ivory,40f,28f,34f,29f);poly(coral,43 to 42,23 to 49,44 to 52)
                    oval(Color(0xFFE6D6AE),99f,99f,61f,32f);poly(ivory,155 to 104,182 to 89,169 to 126)
                    line(blue,38f,155f,169f,155f,3f)
                }
                "Duck" -> { bird(brown,tan);oval(green,50f,34f,51f,64f);poly(gold,53 to 57,25 to 63,53 to 74);line(ivory,59f,92f,90f,97f,5f);line(blue,95f,108f,129f,115f,10f) }
                "Turkey" -> {
                    for(i in 0..8) { val a=(i*18-75)*Math.PI/180;line(if(i%2==0) brown else tan,113f,112f,113f+65*kotlin.math.sin(a).toFloat(),110f-78*kotlin.math.cos(a).toFloat(),20f) }
                    bird(brown,Color(0xFF506B56));oval(coral,50f,34f,35f,64f);oval(coral,43f,63f,13f,32f)
                }
                "Rooster" -> {
                    for(i in 0..3) curve(if(i%2==0) green else dark,12f,131f,109f,174f,30f,183f,40f,174f-i*8,101f)
                    bird(tan,coral);for(x in listOf(57f,69f,81f)) dot(coral,x,34f,9f);oval(coral,48f,73f,14f,24f)
                }
                "Chicken" -> { bird(tan,brown);for(x in listOf(57f,69f,81f)) dot(coral,x,34f,8f);oval(coral,48f,74f,14f,19f) }
                "African Grey Parrot" -> { bird(gray,Color(0xFFB4C6CD),dark);poly(coral,140 to 114,180 to 127,150 to 134);curve(dark,9f,53f,58f,28f,54f,34f,81f,43f,79f) }
                "Crow" -> bird(Color(0xFF42435C),Color(0xFF66617C),dark)
                "Dove" -> bird(Color(0xFFD4CDB6),Color(0xFFB5B39E),brown)
                "Falcon" -> { bird(gray,brown,dark);oval(ivory,59f,86f,27f,46f);for(y in listOf(97f,109f,121f)) line(brown,66f,y,77f,y+3,3f) }
                else -> { bird(brown,gray);oval(coral,56f,75f,40f,56f) }
            }
        }
        "Bowhead Whale","Humpback Whale","Shark" -> {
            val c=if(name=="Shark") gray else blue
            oval(c,27f,66f,132f,67f);poly(c,144 to 95,184 to 64,173 to 100,185 to 133,145 to 112)
            oval(ivory,40f,104f,102f,24f);poly(c,86 to 113,115 to 159,125 to 114)
            if(name=="Shark") { poly(c,85 to 70,108 to 30,116 to 76);for(x in listOf(62f,70f,78f)) line(dark,x,90f,x-4,105f,2f) }
            else { for(i in 0..3) curve(c,2f,42f,109f,61f,121f,100f,124f,124f+i*4,110f+i*3);if(name=="Humpback Whale") poly(c,110 to 72,122 to 52,131 to 79) }
        }
        "Bee","Butterfly","Bat" -> {
            when(name) {
                "Bee" -> {
                    oval(Color(0xFFC8DFDA),61f,38f,50f,56f);oval(Color(0xFFDCE9E0),101f,37f,50f,56f)
                    oval(gold,49f,79f,113f,60f);for(x in listOf(87f,112f,137f)) line(dark,x,85f,x,132f,9f)
                    dot(gold,52f,99f,25f);for(x in listOf(78f,105f,134f)) line(dark,x,131f,x-6,155f,5f)
                    line(dark,42f,80f,31f,61f,4f);line(dark,58f,77f,62f,59f,4f)
                }
                "Butterfly" -> {
                    oval(gold,22f,31f,74f,87f);oval(gold,104f,31f,74f,87f);oval(coral,40f,99f,55f,53f);oval(coral,105f,99f,55f,53f)
                    for(x in listOf(56f,144f)) { oval(ivory,x-12,48f,24f,39f);dot(brown,x,116f,9f) }
                    line(dark,100f,64f,100f,135f,11f);line(dark,98f,64f,83f,47f,3f);line(dark,103f,64f,117f,47f,3f)
                }
                else -> {
                    poly(blue,94 to 79,22 to 34,9 to 103,37 to 94,57 to 128,81 to 114,100 to 141)
                    poly(blue,106 to 79,178 to 34,191 to 103,163 to 94,143 to 128,119 to 114,100 to 141)
                    for(x in listOf(25f,52f,78f,122f,148f,175f)) line(gray,100f,85f,x,if(x<40||x>160) 43f else 113f,2f)
                    oval(brown,85f,70f,31f,68f);poly(brown,85 to 81,86 to 49,99 to 72);poly(brown,102 to 73,114 to 49,115 to 84)
                }
            }
        }
        "Scorpion" -> {
            oval(tan,65f,92f,70f,38f)
            for(i in 0..3) { line(brown,78f+i*12,115f,59f+i*18,150f,5f) }
            curve(tan,15f,127f,102f,183f,78f,151f,20f,127f,40f);poly(brown,123 to 34,114 to 53,137 to 44)
            line(tan,72f,103f,45f,78f,8f);line(tan,73f,115f,40f,124f,8f)
            poly(brown,44 to 73,17 to 57,25 to 85,45 to 92,58 to 69);poly(brown,41 to 117,19 to 116,14 to 142,43 to 135,53 to 113)
        }
        "Alligator","Komodo Dragon","Lizard","Dinosaur","Frog","Rattlesnake" -> {
            when(name) {
                "Frog" -> {
                    oval(green,49f,70f,112f,70f);oval(Color(0xFF9BAE59),39f,69f,67f,48f)
                    oval(green,118f,109f,58f,28f);line(green,155f,131f,126f,157f,12f);line(green,70f,119f,43f,149f,10f)
                    for(x in listOf(32f,43f,54f)) line(green,43f,147f,x,158f,4f)
                }
                "Rattlesnake" -> {
                    oval(green,36f,120f,128f,35f);curve(green,22f,124f,132f,25f,119f,153f,58f,89f,56f)
                    oval(green,62f,42f,45f,25f);for(y in listOf(80f,100f,120f)) line(brown,98f,y,113f,y+9,8f)
                    curve(green,11f,142f,133f,176f,135f,163f,91f,170f,83f);for(y in listOf(76f,83f,90f)) dot(tan,170f,y,6f)
                    line(coral,63f,58f,47f,62f,2f)
                }
                "Dinosaur" -> {
                    oval(green,65f,65f,82f,72f);oval(green,53f,31f,65f,38f);line(green,88f,55f,98f,103f,26f)
                    poly(green,130 to 97,188 to 80,151 to 129,115 to 127);line(green,99f,121f,81f,155f,17f);line(green,129f,119f,141f,154f,17f)
                    line(green,77f,84f,45f,100f,8f);for(i in 0..4) poly(tan,(100+i*12) to (55+i*10),(112+i*12) to (50+i*9),(110+i*12) to (70+i*9))
                }
                else -> {
                    oval(green,55f,80f,101f,40f);oval(green,23f,77f,57f,31f)
                    curve(green,14f,142f,98f,190f,105f,172f,143f,138f,143f)
                    for(x in listOf(72f,131f)) {line(green,x,106f,x-15,136f,10f);line(green,x,86f,x+2,64f,8f)}
                    if(name=="Alligator") {oval(green,10f,86f,59f,18f);for(x in 65..145 step 16) poly(brown,x to 83,(x+6) to 71,(x+12) to 85)} else spots(tan)
                    if(name=="Komodo Dragon") line(coral,25f,96f,10f,110f,3f)
                }
            }
        }
        "Alpaca","Giraffe","Camel","Horse","Zebra","Antelope","Moose" -> {
            legs(if(name=="Zebra") ivory else tan);oval(if(name=="Zebra") ivory else tan,58f,83f,98f,43f)
            val c=if(name=="Zebra") ivory else tan
            val top=if(name=="Giraffe") 28f else if(name=="Alpaca") 40f else 56f
            line(c,70f,96f,58f,top+12,if(name=="Alpaca") 29f else 21f);oval(c,39f,top-9,46f,26f)
            poly(c,49 to top.toInt(),42 to (top-23).toInt(),58 to (top-9).toInt());poly(c,65 to top.toInt(),75 to (top-23).toInt(),77 to (top+1).toInt())
            curve(brown,5f,153f,99f,169f,107f,158f,131f,176f,134f)
            when(name) {
                "Giraffe" -> {spots(brown);for(y in listOf(46f,65f,84f)) oval(brown,53f,y,13f,9f);line(brown,59f,21f,56f,11f,4f);line(brown,73f,21f,75f,11f,4f)}
                "Camel" -> {oval(tan,88f,60f,41f,46f)}
                "Alpaca" -> {for(x in 64..144 step 16) dot(ivory,x.toFloat(),89f,14f);oval(ivory,52f,48f,19f,43f)}
                "Zebra" -> {for(x in 80..144 step 15) poly(dark,x to 85,(x+9) to 85,(x+2) to 124,(x-5) to 120);for(y in 64..89 step 10) line(dark,51f,y.toFloat(),70f,y+3f,5f)}
                "Horse" -> {line(brown,72f,55f,82f,89f,10f);curve(brown,12f,152f,98f,179f,106f,158f,130f,179f,138f)}
                "Antelope" -> {curve(brown,5f,53f,49f,32f,26f,46f,12f,53f,26f);curve(brown,5f,67f,49f,88f,26f,74f,12f,67f,26f)}
                "Moose" -> {for(side in listOf(-1,1)) {val x=62f+side*14;line(brown,x,49f,x+side*22,26f,8f);for(j in 0..2) line(brown,x+side*j*9,46f-j*8,x+side*j*10,19f-j*4,5f)}}
            }
        }
        "Cat","Dog","Wolf","Hyena","Leopard" -> {
            val c=when(name){"Wolf"->gray;"Dog"->brown;"Cat"->coral;else->tan}
            quadruped(c)
            if(name=="Dog") {oval(dark,58f,51f,21f,44f);oval(ivory,24f,88f,29f,19f)}
            if(name=="Wolf") {poly(ivory,36 to 91,55 to 104,71 to 83,67 to 117,36 to 109)}
            if(name=="Hyena"||name=="Leopard") spots(brown)
            if(name=="Leopard") curve(tan,7f,155f,95f,196f,60f,153f,47f,161f,65f)
            if(name=="Cat") {curve(coral,9f,154f,94f,190f,82f,183f,38f,166f,46f);for(x in 85..140 step 18) poly(brown,x to 77,(x+7) to 79,(x+2) to 101)}
        }
        "Buffalo","Yak","Sheep","Pig","Hippopotamus","Rhinoceros","Panda","Ape" -> {
            when(name) {
                "Ape" -> {
                    oval(dark,66f,53f,83f,88f);dot(dark,75f,48f,30f);oval(brown,55f,41f,37f,43f)
                    line(dark,74f,90f,42f,154f,21f);line(dark,132f,91f,158f,154f,21f);line(dark,98f,126f,82f,157f,18f);line(dark,129f,126f,123f,157f,18f)
                }
                "Panda" -> {quadruped(ivory,dark,true);oval(ivory,29f,53f,53f,54f);dot(dark,34f,53f,13f);dot(dark,76f,53f,13f);oval(dark,111f,84f,36f,48f);legs(dark,true)}
                "Hippopotamus" -> {quadruped(Color(0xFF9F839A),short=true);oval(Color(0xFFAE91A5),17f,75f,60f,40f);dot(Color(0xFF9F839A),41f,51f,10f);dot(Color(0xFF9F839A),67f,51f,10f)}
                "Rhinoceros" -> {quadruped(gray,short=true);poly(ivory,22 to 89,32 to 54,40 to 91);poly(ivory,40 to 86,49 to 67,54 to 92);line(dark,95f,79f,89f,125f,3f)}
                "Pig" -> {quadruped(Color(0xFFE6A38A),short=true);oval(Color(0xFFCB8377),16f,80f,36f,27f);curve(Color(0xFFE6A38A),5f,153f,93f,181f,70f,176f,118f,163f,103f)}
                "Sheep" -> {legs(brown,true);for(x in 64..144 step 20) for(y in listOf(83f,105f)) dot(ivory,x.toFloat(),y,23f);oval(brown,30f,63f,43f,52f);curve(tan,8f,36f,64f,9f,42f,12f,91f,36f,82f)}
                else -> {quadruped(brown,short=true);oval(dark,27f,48f,48f,71f);curve(ivory,7f,35f,63f,8f,60f,19f,29f,22f,33f);curve(ivory,7f,66f,63f,92f,60f,82f,29f,79f,33f);if(name=="Yak") for(x in 57..146 step 13) poly(brown,x to 113,(x+5) to 148,(x+14) to 113)}
            }
        }
        "Anteater","Ferret","Otter","Guinea Pig","Hedgehog","Rabbit","Raccoon","Rat" -> {
            val c=if(name=="Rat"||name=="Raccoon") gray else brown
            if(name=="Hedgehog") {
                for(i in 0..15) {val a=(i*12+180)*Math.PI/180;poly(brown,100 to 107,(100+70*kotlin.math.cos(a)).toInt() to (105+65*kotlin.math.sin(a)).toInt(),(100+60*kotlin.math.cos(a+.2)).toInt() to (105+55*kotlin.math.sin(a+.2)).toInt())}
                oval(tan,49f,80f,111f,65f);poly(tan,53 to 100,22 to 129,64 to 134);for(x in 70..142 step 18) line(ivory,x.toFloat(),86f,x+3f,98f,4f)
            } else {
                oval(c,57f,83f,103f,57f);oval(c,31f,74f,57f,52f)
                oval(c,60f,129f,26f,21f);oval(c,123f,127f,30f,24f)
                if(name=="Rabbit") {oval(coral,38f,22f,17f,65f);oval(coral,62f,19f,17f,69f);dot(ivory,159f,112f,15f)}
                else {dot(c,45f,76f,12f);dot(c,72f,76f,12f)}
                if(name=="Anteater") {poly(tan,46 to 94,11 to 125,67 to 118);poly(dark,78 to 83,99 to 88,70 to 138,62 to 132);oval(brown,137f,70f,42f,66f)}
                if(name=="Otter"||name=="Ferret") {curve(c,12f,149f,111f,195f,134f,160f,157f,115f,154f);oval(tan,37f,94f,45f,31f)}
                if(name=="Guinea Pig") {oval(ivory,69f,87f,39f,47f);oval(tan,119f,91f,30f,28f)}
                if(name=="Rat") {curve(coral,5f,154f,116f,205f,151f,97f,166f,85f,154f);dot(coral,48f,75f,7f)}
                if(name=="Raccoon") {curve(gray,19f,151f,112f,193f,137f,156f,155f,126f,149f);for(x in listOf(140f,155f,169f)) line(dark,x,140f,x-4,154f,8f)}
            }
        }
    }
}

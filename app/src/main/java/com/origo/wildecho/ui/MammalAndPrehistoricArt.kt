package com.origo.wildecho.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

/**
 * Naturalistic, strictly eyeless Canvas artwork for all remaining mammals and prehistoric species.
 * Invoked from ExtendedAnimalArt.drawExtendedAnimal(name).
 */
internal fun DrawScope.drawMammalOrPrehistoric(name: String) {
    when (name) {
        // Long-necked & Hoofed Grazers (7)
        "Alpaca", "Giraffe", "Camel", "Horse", "Zebra", "Antelope", "Moose" -> drawNaturalGrazer(name)

        // Carnivores & Pets (5)
        "Cat", "Dog", "Wolf", "Hyena", "Leopard" -> drawNaturalCarnivore(name)

        // Heavy Mammals (8)
        "Ape" -> drawApe()
        "Panda" -> drawPanda()
        "Hippopotamus" -> drawHippo()
        "Rhinoceros" -> drawRhino()
        "Pig" -> drawPig()
        "Sheep" -> drawSheep()
        "Buffalo" -> drawBovine(isYak = false)
        "Yak" -> drawBovine(isYak = true)

        // Small Mammals (8)
        "Hedgehog" -> drawHedgehog()
        "Anteater" -> drawAnteater()
        "Rabbit" -> drawRabbit()
        "Otter" -> drawMustelid(isOtter = true)
        "Ferret" -> drawMustelid(isOtter = false)
        "Guinea Pig" -> drawGuineaPig()
        "Raccoon" -> drawRaccoon()
        "Rat" -> drawRat()

        // Prehistoric & Extinct (9)
        "Pteranodon" -> drawPteranodon()
        "Mosasaurus" -> drawMosasaurus()
        "Plesiosaurus" -> drawPlesiosaurus()
        "Woolly Mammoth" -> drawWoollyMammoth()
        "Saber-Toothed Cat" -> drawSaberToothedCat()
        "Megalodon" -> drawMegalodon()
        "Dunkleosteus" -> drawDunkleosteus()
        "Trilobite" -> drawTrilobite()
        "Meganeura" -> drawMeganeura()
    }
}

// -----------------------------------------------------------------------------
// LONG-NECKED & HOOFED GRAZERS (7)
// -----------------------------------------------------------------------------

private fun DrawScope.drawNaturalGrazer(name: String) {
    val coat = when (name) {
        "Zebra" -> Color(0xFFF6F1E4)
        "Alpaca" -> Color(0xFFF3E6D0)
        "Horse" -> Color(0xFFB87446)
        "Moose" -> Color(0xFF7B563E)
        "Antelope" -> Color(0xFFD69F5C)
        "Camel" -> Color(0xFFDBAA68)
        else -> Color(0xFFE2AE58) // Giraffe
    }
    val dark = Color(0xFF3E332D)
    val brown = Color(0xFF7B4A2E)
    val hoof = if (name == "Camel") coat.darken(0.18f) else dark
    val isCamel = name == "Camel"

    // Depth-shaded far legs
    taperedLeg(78f, 112f, 75f, 136f, 74f, 159f, 14f, 9f, coat, footColor = hoof, isPaw = isCamel, isFarLeg = true)
    taperedLeg(136f, 112f, 141f, 136f, 140f, 159f, 15f, 9f, coat, footColor = hoof, isPaw = isCamel, isFarLeg = true)

    // Flowing tail
    when (name) {
        "Horse" -> {
            val lushTail = Path().apply {
                moveTo(150f, 96f)
                cubicTo(176f, 98f, 184f, 128f, 174f, 148f)
                cubicTo(164f, 142f, 162f, 124f, 148f, 112f)
                close()
            }
            shadedPath(lushTail, Color(0xFF4D3122), 96f, 148f)
        }
        "Alpaca" -> shadedOval(coat, 148f, 94f, 18f, 22f)
        else -> {
            drawPath(
                Path().apply { moveTo(152f, 98f); cubicTo(168f, 104f, 168f, 126f, 164f, 136f) },
                color = if (name == "Zebra") dark else coat.darken(0.22f),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round),
            )
            shadedOval(dark, 159f, 132f, 9f, 13f, outlineAlpha = 0f)
        }
    }

    // Camel dromedary hump behind torso
    if (name == "Camel") {
        val hump = Path().apply {
            moveTo(78f, 90f)
            cubicTo(86f, 54f, 126f, 54f, 136f, 92f)
            close()
        }
        shadedPath(hump, coat.lighten(0.05f), 54f, 92f)
    }

    // Sculpted anatomical torso
    val torso = Path().apply {
        moveTo(58f, 96f)
        cubicTo(62f, 76f, 142f, 76f, 156f, 96f)
        cubicTo(160f, 116f, 146f, 128f, 128f, 126f)
        lineTo(80f, 126f)
        cubicTo(62f, 126f, 54f, 114f, 58f, 96f)
        close()
    }
    shadedPath(torso, coat, 76f, 128f)

    // Near legs
    taperedLeg(66f, 112f, 63f, 136f, 62f, 160f, 15f, 9.5f, coat, footColor = hoof, isPaw = isCamel)
    taperedLeg(146f, 112f, 150f, 136f, 149f, 160f, 16f, 9.5f, coat, footColor = hoof, isPaw = isCamel)

    // Curved graceful neck (height tuned per species)
    val headY = when (name) {
        "Giraffe" -> 28f
        "Alpaca" -> 38f
        "Camel" -> 52f
        else -> 54f
    }
    val neckWidth = if (name == "Alpaca" || name == "Moose") 24f else 18f
    val neck = Path().apply {
        moveTo(58f, 102f)
        cubicTo(52f, (102f + headY) * 0.5f, 48f, headY + 18f, 50f, headY + 4f)
        lineTo(50f + neckWidth, headY + 8f)
        cubicTo(54f + neckWidth, (102f + headY) * 0.5f, 74f, 84f, 84f, 96f)
        close()
    }
    shadedPath(neck, coat, headY, 104f)

    // Species-specific coat patterns, manes, fleece, antlers, horns
    when (name) {
        "Giraffe" -> {
            // Polygonal chestnut patches on torso & neck
            for ((px, py, pw, ph) in listOf(
                listOf(78f, 90f, 14f, 12f), listOf(100f, 86f, 15f, 13f), listOf(124f, 89f, 14f, 12f),
                listOf(88f, 108f, 13f, 10f), listOf(112f, 106f, 14f, 11f), listOf(136f, 104f, 12f, 11f),
                listOf(53f, 48f, 11f, 9f), listOf(56f, 66f, 12f, 10f), listOf(60f, 82f, 11f, 9f),
            )) {
                shadedOval(brown, px, py, pw, ph, highlightBoost = 0.10f, shadowBoost = 0.20f, outlineAlpha = 0f)
            }
            // Iconic paired ossicones
            drawLine(brown, Offset(56f, headY - 4f), Offset(52f, headY - 17f), 3.6f, StrokeCap.Round)
            drawLine(brown, Offset(68f, headY - 4f), Offset(71f, headY - 17f), 3.6f, StrokeCap.Round)
            shadedCircle(dark, 52f, headY - 18f, 3.6f)
            shadedCircle(dark, 71f, headY - 18f, 3.6f)
        }
        "Alpaca" -> {
            // Layered fluffy fleece cloud tufts
            for (x in 64..148 step 16) {
                shadedCircle(coat.lighten(0.08f), x.toFloat(), 88f, 14f, outlineAlpha = 0.08f)
                shadedCircle(coat, (x + 6).toFloat(), 110f, 13f, outlineAlpha = 0.08f)
            }
            shadedOval(coat.lighten(0.10f), 48f, 44f, 24f, 48f, outlineAlpha = 0.08f)
        }
        "Zebra" -> {
            // Curved tapered charcoal stripes across torso, haunches & neck
            for (sx in 74..146 step 13) {
                val stripe = Path().apply {
                    moveTo(sx.toFloat(), 82f)
                    quadraticTo(sx + 5f, 104f, sx - 2f, 125f)
                    lineTo(sx - 8f, 124f)
                    quadraticTo(sx - 1f, 104f, sx - 6f, 82f)
                    close()
                }
                drawPath(stripe, dark)
            }
            for (sy in 62..88 step 9) {
                drawLine(dark, Offset(52f, sy.toFloat()), Offset(70f, sy + 4f), 4.5f, StrokeCap.Round)
            }
            // Upright bristled zebra mane
            drawPath(
                Path().apply { moveTo(66f, 52f); lineTo(76f, 84f) },
                color = dark,
                style = Stroke(width = 7f, cap = StrokeCap.Round),
            )
        }
        "Horse" -> {
            // Flowing chestnut mane along neck crest
            val mane = Path().apply {
                moveTo(64f, 48f)
                cubicTo(78f, 56f, 84f, 74f, 84f, 90f)
                cubicTo(74f, 84f, 68f, 68f, 60f, 56f)
                close()
            }
            shadedPath(mane, Color(0xFF4D3122), 48f, 90f)
        }
        "Antelope" -> {
            // Pale cream underbelly stripe
            shadedOval(Color(0xFFF6EAD4), 76f, 114f, 64f, 12f, outlineAlpha = 0f)
            // Sweeping ringed lyre horns
            val horn = Color(0xFF4F3E35)
            drawPath(Path().apply { moveTo(54f, 46f); cubicTo(36f, 24f, 46f, 10f, 56f, 22f) }, horn, style = Stroke(4.5f, cap = StrokeCap.Round))
            drawPath(Path().apply { moveTo(66f, 46f); cubicTo(84f, 24f, 74f, 10f, 64f, 22f) }, horn, style = Stroke(4.5f, cap = StrokeCap.Round))
        }
        "Moose" -> {
            // Iconic throat bell & broad palmate antlers
            shadedOval(coat.darken(0.18f), 56f, 78f, 10f, 16f)
            val antler = Color(0xFFD5B991)
            for (side in listOf(-1f, 1f)) {
                val base = 60f + side * 8f
                val palm = Path().apply {
                    moveTo(base, 46f)
                    cubicTo(base + side * 14f, 38f, base + side * 34f, 24f, base + side * 30f, 16f)
                    lineTo(base + side * 22f, 26f)
                    lineTo(base + side * 18f, 14f)
                    lineTo(base + side * 12f, 26f)
                    lineTo(base + side * 6f, 18f)
                    quadraticTo(base + side * 6f, 36f, base, 46f)
                    close()
                }
                shadedPath(palm, antler, 14f, 46f)
            }
        }
    }

    // Ears
    shadedPath(smoothPolygonPath(52f to (headY + 2f), 46f to (headY - 16f), 60f to (headY - 4f)), coat, headY - 16f, headY + 4f)
    shadedPath(smoothPolygonPath(64f to (headY + 2f), 74f to (headY - 16f), 74f to (headY + 4f)), coat.darken(0.08f), headY - 16f, headY + 4f)

    // Sculpted elongated grazer head & soft muzzle (strictly eyeless)
    val head = Path().apply {
        moveTo(28f, headY + 10f)
        cubicTo(30f, headY - 6f, 68f, headY - 10f, 76f, headY + 6f)
        cubicTo(78f, headY + 18f, 58f, headY + 24f, 36f, headY + 20f)
        cubicTo(28f, headY + 18f, 26f, headY + 14f, 28f, headY + 10f)
        close()
    }
    shadedPath(head, coat.lighten(0.04f), headY - 8f, headY + 24f)
    // Soft muzzle tip & nostril
    shadedOval(if (name == "Horse" || name == "Zebra") Color(0xFF4F423C) else coat.darken(0.14f), 26f, headY + 8f, 15f, 11f, outlineAlpha = 0f)
    drawCircle(dark.copy(alpha = 0.7f), 2.0f, Offset(32f, headY + 12f))
}

// -----------------------------------------------------------------------------
// CARNIVORES & PETS (5)
// -----------------------------------------------------------------------------

private fun DrawScope.drawNaturalCarnivore(name: String) {
    val coat = when (name) {
        "Cat" -> Color(0xFFDC8552)
        "Dog" -> Color(0xFFBA824D)
        "Wolf" -> Color(0xFF939FA0)
        "Hyena" -> Color(0xFFCFA56A)
        else -> Color(0xFFE2AE54) // Leopard
    }
    val cream = Color(0xFFF9EFE0)
    val dark = Color(0xFF42342C)

    // Depth-shaded far legs
    taperedLeg(74f, 114f, 70f, 136f, 68f, 157f, 16f, 11f, coat, isPaw = true, isFarLeg = true)
    taperedLeg(132f, 114f, 138f, 136f, 136f, 157f, 17f, 11f, coat, isPaw = true, isFarLeg = true)

    // Species-specific tail
    when (name) {
        "Cat" -> drawPath(
            Path().apply { moveTo(148f, 94f); cubicTo(186f, 86f, 184f, 40f, 164f, 46f) },
            color = coat,
            style = Stroke(width = 9f, cap = StrokeCap.Round),
        )
        "Leopard" -> drawPath(
            Path().apply { moveTo(148f, 96f); cubicTo(186f, 94f, 188f, 52f, 164f, 60f) },
            color = coat,
            style = Stroke(width = 8.5f, cap = StrokeCap.Round),
        )
        "Wolf", "Dog" -> {
            val bushy = Path().apply {
                moveTo(148f, 94f)
                cubicTo(176f, 88f, 188f, 118f, 168f, 134f)
                cubicTo(156f, 128f, 156f, 112f, 146f, 108f)
                close()
            }
            shadedPath(bushy, if (name == "Wolf") coat.darken(0.10f) else coat, 88f, 134f)
            if (name == "Wolf") shadedOval(cream, 162f, 120f, 12f, 12f, outlineAlpha = 0f)
        }
        "Hyena" -> {
            drawPath(
                Path().apply { moveTo(148f, 102f); quadraticTo(166f, 114f, 164f, 130f) },
                color = dark,
                style = Stroke(width = 7f, cap = StrokeCap.Round),
            )
        }
    }

    // Muscular quadruped torso (hyena has signature sloping back)
    val torso = Path().apply {
        moveTo(52f, 90f)
        if (name == "Hyena") {
            cubicTo(64f, 68f, 126f, 80f, 154f, 98f)
        } else {
            cubicTo(62f, 74f, 136f, 74f, 154f, 94f)
        }
        cubicTo(160f, 116f, 144f, 132f, 124f, 130f)
        lineTo(74f, 130f)
        cubicTo(54f, 130f, 46f, 110f, 52f, 90f)
        close()
    }
    shadedPath(torso, coat, 72f, 132f)
    if (name == "Wolf" || name == "Cat" || name == "Leopard") {
        shadedOval(cream.copy(alpha = 0.72f), 74f, 114f, 58f, 14f, outlineAlpha = 0f)
    }

    // Near legs
    taperedLeg(62f, 112f, 59f, 136f, 58f, 158f, 17f, 11.5f, coat, isPaw = true)
    taperedLeg(142f, 112f, 146f, 136f, 145f, 158f, 18f, 11.5f, coat, isPaw = true)

    // Coat markings
    when (name) {
        "Leopard" -> drawRosettes(
            listOf(78f to 92f, 98f to 88f, 118f to 94f, 136f to 90f, 88f to 109f, 110f to 112f, 132f to 110f),
            ringColor = dark,
            coreColor = Color(0xFFC28336),
        )
        "Hyena" -> {
            for ((sx, sy) in listOf(80f to 92f, 100f to 98f, 122f to 94f, 138f to 108f, 92f to 114f, 114f to 116f)) {
                shadedOval(Color(0xFF6B4E37), sx, sy, 9.5f, 7.5f, outlineAlpha = 0f)
            }
        }
        "Cat" -> {
            for (sx in listOf(84f, 102f, 120f, 136f)) {
                drawPath(smoothPolygonPath(sx to 80f, (sx + 8f) to 82f, (sx + 2f) to 102f), Color(0xFF9E512E))
            }
        }
    }

    // Ears
    if (name == "Dog") {
        // Soft floppy golden-retriever ears
        shadedOval(coat.darken(0.22f), 58f, 58f, 20f, 40f)
    } else if (name == "Leopard" || name == "Hyena") {
        shadedCircle(coat, 40f, 52f, 10f)
        shadedCircle(coat, 66f, 52f, 10f)
        shadedCircle(dark.lighten(0.18f), 40f, 53f, 5.5f, outlineAlpha = 0f)
        shadedCircle(dark.lighten(0.18f), 66f, 53f, 5.5f, outlineAlpha = 0f)
    } else {
        shadedPath(smoothPolygonPath(36f to 62f, 34f to 34f, 52f to 54f), coat, 34f, 62f)
        shadedPath(smoothPolygonPath(56f to 56f, 70f to 34f, 72f to 66f), coat, 34f, 66f)
        shadedPath(smoothPolygonPath(39f to 58f, 38f to 42f, 48f to 54f), Color(0xFFE0B4A4), 42f, 58f, outlineAlpha = 0f)
    }

    // Sculpted head & muzzle (strictly eyeless)
    shadedOval(coat.lighten(0.04f), 28f, 48f, 52f, 54f)
    if (name == "Wolf") {
        // Fluffy silver-cream cheek ruff
        shadedPath(smoothPolygonPath(34f to 84f, 56f to 106f, 76f to 86f, 68f to 114f, 38f to 108f), cream, 84f, 114f, outlineAlpha = 0f)
    }
    val muzzleColor = when (name) {
        "Hyena" -> dark
        "Dog", "Wolf", "Cat", "Leopard" -> cream
        else -> coat
    }
    shadedOval(muzzleColor, 18f, 80f, 36f, 25f, outlineAlpha = 0.08f)
    naturalNoseAndMouth(
        cx = 26f,
        cy = 88f,
        noseWidth = if (name == "Cat") 10f else 13f,
        noseHeight = 7.5f,
        noseColor = if (name == "Cat") Color(0xFFD67C74) else dark,
        showSmile = true,
    )
    if (name == "Cat" || name == "Leopard") {
        drawWhiskers(28f, 94f, spreadX = 10f, length = 16f, color = dark.copy(alpha = 0.45f))
    }
}

// -----------------------------------------------------------------------------
// HEAVY MAMMALS (8)
// -----------------------------------------------------------------------------

private fun DrawScope.drawApe() {
    val fur = Color(0xFF423937)
    val skin = Color(0xFF9C7258)

    // Back legs seated
    taperedLeg(94f, 120f, 86f, 140f, 80f, 158f, 22f, 15f, fur, isPaw = true, isFarLeg = true)
    taperedLeg(124f, 120f, 122f, 140f, 120f, 158f, 22f, 15f, fur, isPaw = true, isFarLeg = true)

    // Broad muscular chimpanzee torso
    shadedOval(fur, 62f, 56f, 88f, 84f, highlightBoost = 0.22f, shadowBoost = 0.25f)
    shadedOval(fur.lighten(0.10f), 84f, 82f, 44f, 44f, outlineAlpha = 0f)

    // Strong long arms planted on ground
    taperedLeg(74f, 84f, 56f, 120f, 46f, 156f, 24f, 16f, fur, isPaw = true)
    taperedLeg(134f, 86f, 148f, 120f, 154f, 156f, 24f, 16f, fur, isPaw = true)

    // Rounded ears & sculpted eyeless head
    shadedCircle(skin, 46f, 56f, 11f)
    shadedCircle(skin, 98f, 56f, 11f)
    shadedCircle(fur, 72f, 54f, 30f, highlightBoost = 0.24f)
    shadedOval(skin, 48f, 44f, 44f, 40f, highlightBoost = 0.16f, shadowBoost = 0.16f)
    // Subtle nostrils & warm expression
    drawCircle(fur, 2.3f, Offset(64f, 62f))
    drawCircle(fur, 2.3f, Offset(74f, 62f))
    drawPath(Path().apply { moveTo(58f, 74f); quadraticTo(70f, 81f, 82f, 74f) }, fur, style = Stroke(2.2f, cap = StrokeCap.Round))
}

private fun DrawScope.drawPanda() {
    val cream = Color(0xFFFFFAF0)
    val charcoal = Color(0xFF333134)

    // Far charcoal legs
    taperedLeg(74f, 114f, 72f, 134f, 70f, 156f, 20f, 14f, charcoal, isPaw = true, isFarLeg = true)
    taperedLeg(132f, 114f, 134f, 134f, 134f, 156f, 21f, 14f, charcoal, isPaw = true, isFarLeg = true)

    // Plump panda body with classic charcoal saddle band
    shadedOval(cream, 52f, 76f, 104f, 62f)
    shadedOval(charcoal, 60f, 76f, 36f, 60f, outlineAlpha = 0f)
    shadedCircle(cream, 156f, 102f, 9f) // cute short tail

    // Near charcoal legs
    taperedLeg(62f, 112f, 60f, 134f, 58f, 157f, 22f, 15f, charcoal, isPaw = true)
    taperedLeg(140f, 112f, 142f, 134f, 142f, 157f, 22f, 15f, charcoal, isPaw = true)

    // Round panda ears & smooth cream face (NO dark eye-patches so it stays unmistakably eyeless!)
    shadedCircle(charcoal, 36f, 50f, 14f)
    shadedCircle(charcoal, 76f, 50f, 14f)
    shadedOval(cream, 24f, 48f, 62f, 58f)
    naturalNoseAndMouth(44f, 84f, noseWidth = 14f, noseHeight = 9f, noseColor = charcoal, showSmile = true)
}

private fun DrawScope.drawHippo() {
    val plum = Color(0xFF93798F)
    val snout = Color(0xFFAA8FA3)
    val dark = Color(0xFF564254)

    // Far stout legs
    taperedLeg(76f, 118f, 75f, 138f, 74f, 157f, 22f, 18f, plum, isPaw = true, isFarLeg = true)
    taperedLeg(134f, 118f, 135f, 138f, 136f, 157f, 22f, 18f, plum, isPaw = true, isFarLeg = true)

    // Barrel hippo torso & tiny tail
    shadedOval(plum, 50f, 72f, 112f, 66f)
    drawPath(Path().apply { moveTo(158f, 96f); quadraticTo(170f, 104f, 168f, 116f) }, plum.darken(0.18f), style = Stroke(5f, cap = StrokeCap.Round))

    // Near sturdy legs
    taperedLeg(62f, 116f, 60f, 138f, 60f, 158f, 24f, 19f, plum, isPaw = true)
    taperedLeg(144f, 116f, 145f, 138f, 146f, 158f, 24f, 19f, plum, isPaw = true)

    // Tiny rounded ears, smooth eyeless brow, and iconic wide rounded hippo muzzle
    shadedCircle(plum, 44f, 50f, 9f)
    shadedCircle(plum, 68f, 50f, 9f)
    shadedOval(plum.lighten(0.05f), 28f, 52f, 56f, 52f)
    shadedOval(snout, 14f, 74f, 60f, 40f, highlightBoost = 0.22f)
    // Flared nostrils & peaceful curved mouth
    drawOval(dark, Offset(26f, 84f), Size(7f, 5f))
    drawOval(dark, Offset(44f, 84f), Size(7f, 5f))
    drawPath(Path().apply { moveTo(24f, 102f); quadraticTo(40f, 109f, 58f, 102f) }, dark, style = Stroke(2.2f, cap = StrokeCap.Round))
}

private fun DrawScope.drawRhino() {
    val slate = Color(0xFF8A9794)
    val ivory = Color(0xFFF3EAD3)
    val fold = slate.darken(0.32f)

    // Far legs
    taperedLeg(78f, 116f, 76f, 138f, 75f, 157f, 22f, 16f, slate, footColor = fold, isFarLeg = true)
    taperedLeg(136f, 116f, 138f, 138f, 138f, 157f, 22f, 16f, slate, footColor = fold, isFarLeg = true)

    // Armored heavy torso + skin fold plates
    shadedOval(slate, 52f, 72f, 110f, 64f)
    drawPath(Path().apply { moveTo(88f, 74f); quadraticTo(82f, 104f, 88f, 132f) }, fold.copy(alpha = 0.55f), style = Stroke(2.6f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(132f, 78f); quadraticTo(126f, 104f, 134f, 130f) }, fold.copy(alpha = 0.55f), style = Stroke(2.6f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(158f, 96f); quadraticTo(172f, 108f, 168f, 124f) }, fold, style = Stroke(4.5f, cap = StrokeCap.Round))

    // Near legs
    taperedLeg(64f, 116f, 62f, 138f, 62f, 158f, 24f, 17f, slate, footColor = fold)
    taperedLeg(146f, 116f, 148f, 138f, 148f, 158f, 24f, 17f, slate, footColor = fold)

    // Sculpted rhino head, rounded ears, and dual curved keratin horns (strictly eyeless)
    shadedOval(slate, 48f, 52f, 11f, 16f)
    shadedOval(slate.darken(0.08f), 62f, 52f, 11f, 16f)
    val head = Path().apply {
        moveTo(16f, 94f)
        cubicTo(22f, 76f, 56f, 56f, 78f, 66f)
        cubicTo(86f, 84f, 76f, 112f, 54f, 112f)
        cubicTo(32f, 112f, 16f, 106f, 16f, 94f)
        close()
    }
    shadedPath(head, slate.lighten(0.05f), 62f, 112f)

    // Front tall horn & smaller rear horn
    shadedPath(Path().apply { moveTo(18f, 90f); quadraticTo(16f, 56f, 30f, 44f); quadraticTo(32f, 68f, 36f, 90f); close() }, ivory, 44f, 90f)
    shadedPath(Path().apply { moveTo(38f, 86f); quadraticTo(40f, 66f, 49f, 62f); quadraticTo(50f, 76f, 52f, 88f); close() }, ivory.darken(0.06f), 62f, 88f)
}

private fun DrawScope.drawPig() {
    val blush = Color(0xFFE6A590)
    val snout = Color(0xFFD28779)
    val dark = Color(0xFF7D4842)

    // Curly spiral pig tail
    drawPath(
        Path().apply {
            moveTo(154f, 98f)
            cubicTo(176f, 82f, 184f, 106f, 168f, 112f)
            cubicTo(158f, 115f, 158f, 100f, 168f, 98f)
        },
        color = blush.darken(0.12f),
        style = Stroke(width = 4.5f, cap = StrokeCap.Round),
    )

    // Far legs
    taperedLeg(74f, 118f, 72f, 138f, 72f, 157f, 16f, 10f, blush, footColor = dark, isFarLeg = true)
    taperedLeg(132f, 118f, 134f, 138f, 134f, 157f, 16f, 10f, blush, footColor = dark, isFarLeg = true)

    // Plump rosy body
    shadedOval(blush, 50f, 76f, 108f, 62f)

    // Near legs
    taperedLeg(62f, 116f, 60f, 138f, 60f, 158f, 17f, 11f, blush, footColor = dark)
    taperedLeg(142f, 116f, 144f, 138f, 144f, 158f, 17f, 11f, blush, footColor = dark)

    // Sculpted head & forward-folded floppy ears (strictly eyeless)
    shadedOval(blush.lighten(0.05f), 26f, 54f, 56f, 56f)
    shadedPath(Path().apply { moveTo(42f, 56f); cubicTo(26f, 38f, 22f, 60f, 34f, 68f); close() }, blush.darken(0.08f), 38f, 68f)
    shadedPath(Path().apply { moveTo(64f, 56f); cubicTo(80f, 38f, 84f, 60f, 72f, 68f); close() }, blush.darken(0.08f), 38f, 68f)

    // Classic flat oval pig snout with nostrils
    shadedOval(snout, 14f, 78f, 32f, 25f)
    drawOval(dark, Offset(22f, 86f), Size(5f, 8f))
    drawOval(dark, Offset(32f, 86f), Size(5f, 8f))
}

private fun DrawScope.drawSheep() {
    val wool = Color(0xFFFFFAF0)
    val face = Color(0xFF6B4F3E)
    val horn = Color(0xFFD6B072)

    // Far legs
    taperedLeg(74f, 120f, 72f, 140f, 72f, 158f, 14f, 10f, face, footColor = Color(0xFF3E3028), isFarLeg = true)
    taperedLeg(132f, 120f, 134f, 140f, 134f, 158f, 14f, 10f, face, footColor = Color(0xFF3E3028), isFarLeg = true)

    // Near legs
    taperedLeg(64f, 120f, 62f, 140f, 62f, 159f, 15f, 10f, face, footColor = Color(0xFF3E3028))
    taperedLeg(142f, 120f, 144f, 140f, 144f, 159f, 15f, 10f, face, footColor = Color(0xFF3E3028))

    // Richly shaded billowing fleece cloud body
    val puffs = listOf(
        70f to 86f, 92f to 76f, 118f to 76f, 140f to 86f,
        150f to 108f, 134f to 122f, 108f to 124f, 82f to 122f, 64f to 108f,
    )
    puffs.forEach { (px, py) -> shadedCircle(wool, px, py, 22f, highlightBoost = 0.10f, shadowBoost = 0.16f, outlineAlpha = 0.08f) }
    shadedOval(wool, 70f, 80f, 72f, 44f, outlineAlpha = 0f)

    // Soft brown sheep head, floppy ears, crown wool puff, and curled horn (strictly eyeless)
    shadedOval(face, 28f, 64f, 44f, 50f)
    shadedOval(face.darken(0.10f), 18f, 74f, 16f, 11f)
    shadedOval(face.darken(0.10f), 64f, 74f, 16f, 11f)
    shadedCircle(wool, 46f, 62f, 14f)
    shadedCircle(wool, 58f, 64f, 12f)
    // Curled golden ram horn
    drawPath(
        Path().apply { moveTo(36f, 66f); cubicTo(12f, 54f, 12f, 92f, 32f, 88f) },
        color = horn,
        style = Stroke(width = 7f, cap = StrokeCap.Round),
    )
    naturalNoseAndMouth(46f, 102f, noseWidth = 10f, noseHeight = 6f, noseColor = Color(0xFF423027), showSmile = true)
}

private fun DrawScope.drawBovine(isYak: Boolean) {
    val coat = if (isYak) Color(0xFF4F382B) else Color(0xFF7B5036)
    val dark = Color(0xFF362721)
    val ivory = Color(0xFFF3E6CA)

    // Far legs
    taperedLeg(78f, 118f, 76f, 138f, 76f, 157f, 18f, 12f, dark, isFarLeg = true)
    taperedLeg(134f, 118f, 136f, 138f, 136f, 157f, 18f, 12f, dark, isFarLeg = true)

    // Heavy humped shoulders & torso
    val body = Path().apply {
        moveTo(46f, 84f)
        cubicTo(54f, 54f, 102f, 58f, 122f, 76f)
        cubicTo(144f, 78f, 162f, 90f, 158f, 114f)
        cubicTo(154f, 132f, 136f, 136f, 118f, 134f)
        lineTo(66f, 134f)
        cubicTo(48f, 134f, 42f, 110f, 46f, 84f)
        close()
    }
    shadedPath(body, coat, 56f, 136f)
    // Tail
    drawPath(Path().apply { moveTo(156f, 100f); quadraticTo(172f, 116f, 166f, 136f) }, dark, style = Stroke(5.5f, cap = StrokeCap.Round))

    // Near legs
    taperedLeg(64f, 118f, 62f, 138f, 62f, 158f, 20f, 13f, dark)
    taperedLeg(144f, 118f, 146f, 138f, 146f, 158f, 20f, 13f, dark)

    // Flowing shaggy mountain yak skirt
    if (isYak) {
        for (x in 56..148 step 12) {
            shadedPath(smoothPolygonPath(x.toFloat() to 116f, (x + 6f) to 149f, (x + 14f) to 116f), coat.darken(0.08f), 116f, 149f, outlineAlpha = 0.08f)
        }
    }

    // Sweeping curved ivory horns
    drawPath(Path().apply { moveTo(38f, 62f); cubicTo(10f, 60f, 14f, 28f, 28f, 32f) }, ivory, style = Stroke(7.5f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(68f, 62f); cubicTo(96f, 60f, 92f, 28f, 78f, 32f) }, ivory, style = Stroke(7.5f, cap = StrokeCap.Round))

    // Broad shaggy head (strictly eyeless)
    shadedOval(dark, 26f, 48f, 52f, 68f)
    shadedOval(coat.lighten(0.08f), 32f, 46f, 40f, 24f, outlineAlpha = 0f)
    // Broad snout & nostrils
    shadedOval(Color(0xFF56443D), 32f, 94f, 40f, 22f, outlineAlpha = 0.1f)
    drawCircle(Color(0xFF281E1A), 2.8f, Offset(44f, 104f))
    drawCircle(Color(0xFF281E1A), 2.8f, Offset(60f, 104f))
}

// -----------------------------------------------------------------------------
// SMALL MAMMALS (8)
// -----------------------------------------------------------------------------

private fun DrawScope.drawHedgehog() {
    val quillDark = Color(0xFF6B4C3B)
    val quillLight = Color(0xFFE7D3B3)
    val tan = Color(0xFFD9AE7E)
    val dark = Color(0xFF3E2F29)

    // Radial layered overlapping hedgehog spines
    for (i in 0..16) {
        val deg = 175.0 + i * 11.5
        val rad = Math.toRadians(deg)
        val cx = 104f
        val cy = 112f
        val tipX = cx + 74f * cos(rad).toFloat()
        val tipY = cy + 68f * sin(rad).toFloat()
        val sideX = -sin(rad).toFloat() * 7.5f
        val sideY = cos(rad).toFloat() * 7.5f
        val spine = Path().apply {
            moveTo(cx + sideX, cy + sideY)
            lineTo(tipX, tipY)
            lineTo(cx - sideX, cy - sideY)
            close()
        }
        shadedPath(spine, if (i % 2 == 0) quillDark else quillDark.darken(0.14f), 44f, 140f)
    }

    // Little paws peeking below
    shadedOval(tan.darken(0.15f), 64f, 144f, 18f, 11f)
    shadedOval(tan.darken(0.15f), 118f, 144f, 18f, 11f)

    // Rounded spiny back with pale quill tip accents
    shadedOval(quillDark, 56f, 74f, 108f, 74f)
    for ((qx, qy) in listOf(78f to 86f, 96f to 80f, 116f to 82f, 136f to 90f, 92f to 100f, 114f to 102f, 134f to 110f, 148f to 104f)) {
        drawLine(quillLight, Offset(qx, qy), Offset(qx + 7f, qy - 5f), 2.6f, StrokeCap.Round)
    }

    // Soft pointed furry face & tiny round nose (strictly eyeless)
    val face = Path().apply {
        moveTo(64f, 88f)
        cubicTo(48f, 92f, 30f, 112f, 20f, 126f)
        cubicTo(36f, 140f, 64f, 144f, 82f, 136f)
        cubicTo(84f, 114f, 78f, 94f, 64f, 88f)
        close()
    }
    shadedPath(face, tan, 88f, 144f)
    shadedCircle(tan.darken(0.12f), 58f, 94f, 8f) // tiny rounded ear
    shadedCircle(dark, 20f, 126f, 4.8f) // shiny little nose
}

private fun DrawScope.drawAnteater() {
    val fur = Color(0xFF8C725D)
    val dark = Color(0xFF3E3430)
    val cream = Color(0xFFEDE2CE)

    // Giant sweeping feathered plume tail
    val plume = Path().apply {
        moveTo(132f, 96f)
        cubicTo(156f, 60f, 190f, 68f, 186f, 114f)
        cubicTo(182f, 142f, 152f, 144f, 132f, 128f)
        close()
    }
    shadedPath(plume, fur.darken(0.14f), 64f, 144f)
    drawFurStrokes(listOf(152f to 84f, 162f to 94f, 166f to 110f, 158f to 124f), cream.copy(alpha = 0.45f), 11f, 0.7f)

    // Sturdy clawed legs
    taperedLeg(66f, 118f, 62f, 138f, 60f, 156f, 18f, 13f, cream.darken(0.08f), isPaw = true)
    taperedLeg(122f, 118f, 124f, 138f, 124f, 156f, 18f, 13f, fur, isPaw = true)

    // Body + iconic diagonal black-and-white shoulder stripe
    shadedOval(fur, 54f, 80f, 96f, 54f)
    val stripe = Path().apply {
        moveTo(76f, 82f); lineTo(106f, 84f); lineTo(74f, 134f); lineTo(58f, 126f); close()
    }
    shadedPath(stripe, dark, 82f, 134f, outlineAlpha = 0f)
    drawLine(cream, Offset(106f, 84f), Offset(74f, 134f), 3.0f, StrokeCap.Round)

    // Long gracefully curved tubular snout (strictly eyeless)
    val snout = Path().apply {
        moveTo(64f, 88f)
        cubicTo(42f, 92f, 22f, 112f, 10f, 126f)
        cubicTo(14f, 132f, 38f, 124f, 68f, 116f)
        close()
    }
    shadedPath(snout, fur.lighten(0.08f), 88f, 132f)
    shadedCircle(fur, 54f, 86f, 7.5f) // small rounded ear
    drawPath(Path().apply { moveTo(11f, 128f); quadraticTo(6f, 136f, 12f, 140f) }, Color(0xFFD97870), style = Stroke(2.2f, cap = StrokeCap.Round))
}

private fun DrawScope.drawRabbit() {
    val fur = Color(0xFFCBB194)
    val pink = Color(0xFFE7ACA0)
    val cotton = Color(0xFFFFFBF2)

    // Fluffy cotton tail
    shadedCircle(cotton, 156f, 118f, 16f)

    // Silky tall upright rabbit ears with soft pink inner shading
    val backEar = Path().apply {
        moveTo(62f, 76f); cubicTo(66f, 28f, 88f, 18f, 84f, 56f); cubicTo(82f, 74f, 72f, 82f, 62f, 76f); close()
    }
    val frontEar = Path().apply {
        moveTo(46f, 78f); cubicTo(34f, 26f, 56f, 16f, 62f, 54f); cubicTo(64f, 74f, 56f, 84f, 46f, 78f); close()
    }
    shadedPath(backEar, fur.darken(0.08f), 20f, 82f)
    shadedPath(frontEar, fur, 18f, 84f)
    shadedOval(pink, 44f, 34f, 10f, 34f, outlineAlpha = 0f)
    shadedOval(pink.darken(0.08f), 68f, 36f, 9f, 32f, outlineAlpha = 0f)

    // Rounded crouching bunny body & strong hind haunch
    shadedOval(fur, 56f, 82f, 98f, 64f)
    shadedOval(fur.lighten(0.06f), 104f, 106f, 44f, 40f)
    shadedOval(fur.lighten(0.10f), 108f, 140f, 34f, 16f) // hind foot
    shadedOval(fur.lighten(0.10f), 56f, 138f, 22f, 16f) // front paw

    // Soft round head (strictly eyeless) + pink twitchy nose & whiskers
    shadedCircle(fur.lighten(0.05f), 54f, 92f, 28f)
    shadedOval(cotton, 30f, 94f, 26f, 20f, outlineAlpha = 0f)
    naturalNoseAndMouth(32f, 98f, noseWidth = 9.5f, noseHeight = 6.5f, noseColor = pink.darken(0.15f), showSmile = true)
    drawWhiskers(34f, 102f, spreadX = 8f, length = 14f, color = Color(0xFF705848).copy(alpha = 0.45f))
}

private fun DrawScope.drawMustelid(isOtter: Boolean) {
    val coat = if (isOtter) Color(0xFF7F5B44) else Color(0xFFD6B996)
    val dark = Color(0xFF47352B)
    val cream = Color(0xFFF6EBD8)

    // Sweeping flexible tail
    drawPath(
        Path().apply { moveTo(146f, 114f); cubicTo(190f, 130f, 166f, 158f, 116f, 154f) },
        color = if (isOtter) coat else dark,
        style = Stroke(width = if (isOtter) 13f else 10f, cap = StrokeCap.Round),
    )

    // Arched sleek body
    val body = Path().apply {
        moveTo(52f, 96f)
        cubicTo(68f, 70f, 134f, 74f, 154f, 104f)
        cubicTo(158f, 126f, 140f, 140f, 114f, 138f)
        lineTo(68f, 138f)
        cubicTo(50f, 138f, 44f, 118f, 52f, 96f)
        close()
    }
    shadedPath(body, coat, 72f, 140f)
    shadedOval(cream, 58f, 112f, 58f, 22f, outlineAlpha = 0f)

    // Short agile paws
    val pawColor = if (isOtter) coat.darken(0.14f) else dark
    taperedLeg(66f, 124f, 62f, 140f, 58f, 155f, 16f, 12f, pawColor, isPaw = true)
    taperedLeg(128f, 124f, 130f, 140f, 128f, 155f, 17f, 12f, pawColor, isPaw = true)

    // Rounded ears & sleek head (strictly eyeless)
    shadedCircle(coat, 40f, 74f, 8.5f)
    shadedCircle(coat, 68f, 74f, 8.5f)
    shadedOval(coat.lighten(0.05f), 26f, 74f, 54f, 44f)
    shadedOval(cream, 26f, 92f, 42f, 24f, outlineAlpha = 0f)
    naturalNoseAndMouth(36f, 98f, noseWidth = 10f, noseHeight = 6.5f, noseColor = dark, showSmile = true)
    drawWhiskers(36f, 103f, spreadX = 10f, length = 15f, color = dark.copy(alpha = 0.45f))
}

private fun DrawScope.drawGuineaPig() {
    val chestnut = Color(0xFF9E623D)
    val cream = Color(0xFFF9F1DF)
    val gold = Color(0xFFDF9E52)
    val pink = Color(0xFFDF988C)

    // Cozy plump tricolor body (no tail!)
    shadedOval(chestnut, 46f, 78f, 114f, 68f)
    // Cream saddle patch & warm gold rump patch
    shadedOval(cream, 74f, 80f, 44f, 62f, outlineAlpha = 0f)
    shadedOval(gold, 116f, 84f, 38f, 50f, outlineAlpha = 0f)

    // Tiny pink feet
    shadedOval(pink, 60f, 140f, 18f, 11f)
    shadedOval(pink, 124f, 140f, 20f, 11f)

    // Soft rounded head & drooping petal ears (strictly eyeless)
    shadedOval(chestnut.lighten(0.06f), 26f, 76f, 58f, 56f)
    shadedOval(chestnut.darken(0.14f), 58f, 76f, 16f, 13f)
    shadedOval(cream, 28f, 98f, 26f, 26f, outlineAlpha = 0f)
    naturalNoseAndMouth(32f, 106f, noseWidth = 9f, noseHeight = 6f, noseColor = pink.darken(0.18f), showSmile = true)
}

private fun DrawScope.drawRaccoon() {
    val silver = Color(0xFF8C9699)
    val dark = Color(0xFF3A3C42)
    val cream = Color(0xFFECEAE2)

    // Iconic fluffy dark-ringed raccoon tail
    val tail = Path().apply {
        moveTo(142f, 110f)
        cubicTo(176f, 104f, 192f, 134f, 168f, 150f)
        cubicTo(150f, 156f, 130f, 148f, 128f, 134f)
        close()
    }
    shadedPath(tail, silver, 104f, 156f)
    for (rx in listOf(144f, 158f, 172f)) {
        drawLine(dark, Offset(rx, 118f), Offset(rx - 6f, 148f), 7.5f, StrokeCap.Round)
    }

    // Rounded fluffy body & paws
    shadedOval(silver, 54f, 80f, 100f, 58f)
    drawFurStrokes(listOf(84f to 94f, 104f to 90f, 124f to 96f, 96f to 112f, 118f to 114f), dark.copy(alpha = 0.25f), 7f, 0.4f)
    taperedLeg(66f, 122f, 62f, 138f, 60f, 156f, 16f, 11f, dark, isPaw = true)
    taperedLeg(126f, 122f, 128f, 138f, 126f, 156f, 17f, 11f, dark, isPaw = true)

    // Pointed cream-rimmed ears & smooth eyeless raccoon face (NO dark eye-mask!)
    shadedPath(smoothPolygonPath(38f to 76f, 38f to 52f, 54f to 70f), silver, 52f, 76f)
    shadedPath(smoothPolygonPath(62f to 70f, 76f to 52f, 78f to 76f), silver, 52f, 76f)
    shadedOval(silver.lighten(0.06f), 28f, 68f, 58f, 52f)
    shadedOval(cream, 22f, 90f, 34f, 24f, outlineAlpha = 0f)
    naturalNoseAndMouth(28f, 98f, noseWidth = 10f, noseHeight = 6.5f, noseColor = dark, showSmile = true)
    drawWhiskers(30f, 104f, spreadX = 9f, length = 14f, color = dark.copy(alpha = 0.45f))
}

private fun DrawScope.drawRat() {
    val grey = Color(0xFF969B99)
    val pink = Color(0xFFE0A098)

    // Graceful curling pink tail
    drawPath(
        Path().apply { moveTo(148f, 122f); cubicTo(192f, 136f, 168f, 162f, 104f, 156f) },
        color = pink,
        style = Stroke(width = 5.2f, cap = StrokeCap.Round),
    )

    // Plump mouse/rat body & tiny pink paws
    shadedOval(grey, 56f, 84f, 96f, 58f)
    shadedOval(pink, 62f, 138f, 18f, 11f)
    shadedOval(pink, 120f, 138f, 22f, 12f)

    // Large rounded translucent-pink ears & pointed snout (strictly eyeless)
    shadedCircle(grey, 52f, 72f, 15f)
    shadedCircle(pink, 52f, 73f, 9.5f, outlineAlpha = 0f)
    shadedCircle(grey.darken(0.08f), 74f, 72f, 14f)
    shadedCircle(pink.darken(0.06f), 74f, 73f, 8.5f, outlineAlpha = 0f)

    val head = Path().apply {
        moveTo(20f, 112f)
        cubicTo(26f, 86f, 60f, 74f, 82f, 92f)
        cubicTo(86f, 114f, 66f, 130f, 42f, 126f)
        cubicTo(28f, 124f, 20f, 118f, 20f, 112f)
        close()
    }
    shadedPath(head, grey.lighten(0.06f), 78f, 128f)
    shadedCircle(pink.darken(0.15f), 20f, 112f, 4.5f)
    drawWhiskers(24f, 116f, spreadX = 6f, length = 15f, color = Color(0xFF5A5D5B).copy(alpha = 0.55f))
}

// -----------------------------------------------------------------------------
// PREHISTORIC & EXTINCT (9)
// -----------------------------------------------------------------------------

private fun DrawScope.drawPteranodon() {
    val wing = Color(0xFFC4864F)
    val membrane = Color(0xFFE0B47C)
    val body = Color(0xFF8C5B38)
    val beak = Color(0xFFE5B44D)

    // Sweeping leathery wings with wing-finger ribs
    for (side in listOf(-1f, 1f)) {
        val outer = Path().apply {
            moveTo(100f + side * 10f, 88f)
            cubicTo(100f + side * 48f, 60f, 100f + side * 78f, 40f, 100f + side * 90f, 38f)
            cubicTo(100f + side * 86f, 74f, 100f + side * 74f, 104f, 100f + side * 60f, 114f)
            quadraticTo(100f + side * 36f, 104f, 100f + side * 10f, 112f)
            close()
        }
        shadedPath(outer, wing, 38f, 116f)
        val inner = Path().apply {
            moveTo(100f + side * 12f, 92f)
            lineTo(100f + side * 76f, 52f)
            quadraticTo(100f + side * 66f, 94f, 100f + side * 56f, 106f)
            quadraticTo(100f + side * 34f, 98f, 100f + side * 12f, 106f)
            close()
        }
        shadedPath(inner, membrane, 52f, 108f, outlineAlpha = 0f)
        drawLine(body.copy(alpha = 0.45f), Offset(100f + side * 12f, 90f), Offset(100f + side * 86f, 40f), 2.4f, StrokeCap.Round)
    }

    // Slender torso + delicate hind legs
    drawLine(body, Offset(93f, 118f), Offset(88f, 146f), 4f, StrokeCap.Round)
    drawLine(body, Offset(107f, 118f), Offset(112f, 146f), 4f, StrokeCap.Round)
    shadedOval(body, 85f, 76f, 30f, 46f)

    // Iconic aerodynamic cranial crest + long pointed beak (strictly eyeless)
    val crest = Path().apply {
        moveTo(88f, 78f)
        lineTo(140f, 44f)
        cubicTo(126f, 66f, 116f, 78f, 102f, 86f)
        close()
    }
    shadedPath(crest, body.lighten(0.08f), 44f, 86f)
    val jaw = Path().apply {
        moveTo(92f, 75f)
        lineTo(42f, 82f)
        lineTo(94f, 89f)
        close()
    }
    shadedPath(jaw, beak, 75f, 89f)
    drawLine(body.darken(0.3f), Offset(46f, 82f), Offset(88f, 83f), 1.5f, StrokeCap.Round)
}

private fun DrawScope.drawMosasaurus() {
    val teal = Color(0xFF4A7E86)
    val belly = Color(0xFFC2DEDC)
    val dark = Color(0xFF2C4D52)

    // Far paddles
    shadedPath(smoothPolygonPath(78f to 104f, 70f to 138f, 94f to 128f, 94f to 104f), teal.darken(0.22f), 104f, 138f)

    // Powerful sea-reptile body & notched fluke tail (strictly eyeless)
    val body = Path().apply {
        moveTo(16f, 88f)
        cubicTo(48f, 56f, 116f, 56f, 152f, 84f)
        lineTo(188f, 60f)
        cubicTo(180f, 80f, 176f, 88f, 174f, 94f)
        lineTo(188f, 122f)
        cubicTo(170f, 114f, 160f, 108f, 150f, 104f)
        cubicTo(116f, 126f, 54f, 124f, 16f, 98f)
        close()
    }
    shadedPath(body, teal, 56f, 126f, highlightBoost = 0.24f, shadowBoost = 0.24f)
    shadedOval(belly, 48f, 96f, 86f, 22f, outlineAlpha = 0f)

    // Near wide flippers
    shadedPath(Path().apply { moveTo(62f, 104f); cubicTo(52f, 130f, 54f, 150f, 68f, 148f); cubicTo(82f, 142f, 86f, 120f, 84f, 104f); close() }, teal.lighten(0.06f), 104f, 150f)
    shadedPath(Path().apply { moveTo(114f, 102f); cubicTo(110f, 126f, 116f, 142f, 128f, 138f); cubicTo(136f, 132f, 134f, 114f, 132f, 100f); close() }, teal.lighten(0.06f), 100f, 142f)

    // Subtle dorsal scale ridge & jaw line
    drawPath(Path().apply { moveTo(18f, 94f); quadraticTo(42f, 96f, 60f, 91f) }, dark, style = Stroke(2.2f, cap = StrokeCap.Round))
    for (sx in listOf(76f, 94f, 112f, 130f)) {
        shadedOval(dark.copy(alpha = 0.35f), sx, 74f, 9f, 5f, outlineAlpha = 0f)
    }
}

private fun DrawScope.drawPlesiosaurus() {
    val sea = Color(0xFF548A92)
    val pale = Color(0xFFB5D8DB)

    // Far paddles
    shadedPath(Path().apply { moveTo(96f, 116f); cubicTo(88f, 140f, 96f, 152f, 108f, 146f); lineTo(112f, 116f); close() }, sea.darken(0.22f), 116f, 152f)

    // Tapered swimming tail
    shadedPath(Path().apply { moveTo(148f, 100f); quadraticTo(172f, 104f, 188f, 116f); quadraticTo(166f, 124f, 146f, 122f); close() }, sea, 100f, 124f)

    // Buoyant rounded plesiosaur torso
    shadedOval(sea, 74f, 82f, 84f, 50f, highlightBoost = 0.24f)
    shadedOval(pale, 86f, 106f, 60f, 22f, outlineAlpha = 0f)

    // Long graceful S-curved neck
    val neck = Path().apply {
        moveTo(86f, 102f)
        cubicTo(48f, 98f, 44f, 54f, 52f, 40f)
        cubicTo(56f, 34f, 42f, 32f, 38f, 42f)
        cubicTo(30f, 64f, 42f, 112f, 86f, 116f)
        close()
    }
    shadedPath(neck, sea, 32f, 116f)

    // Small sculpted head (strictly eyeless)
    shadedOval(sea.lighten(0.06f), 20f, 32f, 30f, 18f)
    drawLine(sea.darken(0.4f), Offset(21f, 43f), Offset(38f, 43f), 1.6f, StrokeCap.Round)

    // Near long paddle flippers
    shadedPath(Path().apply { moveTo(84f, 116f); cubicTo(70f, 138f, 72f, 158f, 88f, 154f); cubicTo(100f, 148f, 104f, 128f, 102f, 116f); close() }, sea.lighten(0.08f), 116f, 158f)
    shadedPath(Path().apply { moveTo(126f, 116f); cubicTo(122f, 138f, 128f, 154f, 142f, 148f); cubicTo(148f, 140f, 144f, 124f, 142f, 116f); close() }, sea.lighten(0.08f), 116f, 154f)
}

private fun DrawScope.drawWoollyMammoth() {
    val fur = Color(0xFF7B4D33)
    val shaggy = Color(0xFF9A6646)
    val ivory = Color(0xFFF7ECCD)

    // Far sturdy legs
    taperedLeg(74f, 118f, 72f, 138f, 72f, 158f, 24f, 18f, fur, footColor = fur.darken(0.28f), isFarLeg = true)
    taperedLeg(128f, 118f, 130f, 138f, 130f, 158f, 24f, 18f, fur, footColor = fur.darken(0.28f), isFarLeg = true)

    // Sloping shaggy Ice Age torso
    val body = Path().apply {
        moveTo(56f, 70f)
        cubicTo(78f, 52f, 136f, 68f, 154f, 96f)
        cubicTo(160f, 124f, 146f, 142f, 124f, 140f)
        lineTo(66f, 140f)
        cubicTo(50f, 138f, 48f, 98f, 56f, 70f)
        close()
    }
    shadedPath(body, fur, 54f, 142f)

    // Near sturdy legs + hanging shaggy wool fringe
    taperedLeg(62f, 118f, 60f, 138f, 60f, 159f, 25f, 19f, fur, footColor = fur.darken(0.28f))
    taperedLeg(138f, 118f, 140f, 138f, 140f, 159f, 25f, 19f, fur, footColor = fur.darken(0.28f))
    for (x in 62..142 step 13) {
        shadedPath(smoothPolygonPath(x.toFloat() to 126f, (x + 6f) to 146f, (x + 13f) to 126f), shaggy, 126f, 146f, outlineAlpha = 0.08f)
    }

    // Domed woolly head & small ear (strictly eyeless)
    shadedOval(shaggy, 40f, 30f, 64f, 74f)
    shadedOval(fur, 84f, 54f, 18f, 30f)
    drawFurStrokes(listOf(52f to 44f, 64f to 38f, 76f to 44f, 96f to 84f, 114f to 88f, 132f to 96f), fur.darken(0.28f).copy(alpha = 0.45f), 8f, 1.3f)

    // Shaggy curved trunk
    val trunk = Path().apply {
        moveTo(54f, 84f)
        cubicTo(38f, 116f, 38f, 152f, 62f, 146f)
        cubicTo(68f, 144f, 66f, 136f, 60f, 138f)
        cubicTo(52f, 138f, 56f, 114f, 68f, 88f)
        close()
    }
    shadedPath(trunk, fur.lighten(0.04f), 84f, 152f)

    // Grand sweeping dual Ice Age ivory tusks
    drawPath(Path().apply { moveTo(54f, 94f); cubicTo(20f, 126f, 10f, 84f, 28f, 60f) }, ivory, style = Stroke(8.5f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(68f, 96f); cubicTo(36f, 122f, 24f, 92f, 40f, 72f) }, ivory.darken(0.10f), style = Stroke(7.0f, cap = StrokeCap.Round))
}

private fun DrawScope.drawSaberToothedCat() {
    val tawny = Color(0xFFD9984F)
    val cream = Color(0xFFFBF0DA)
    val dark = Color(0xFF473328)
    val ivory = Color(0xFFFFF8E8)

    // Far legs
    taperedLeg(74f, 116f, 70f, 136f, 68f, 157f, 19f, 13f, tawny, isPaw = true, isFarLeg = true)
    taperedLeg(132f, 116f, 136f, 136f, 136f, 157f, 20f, 13f, tawny, isPaw = true, isFarLeg = true)

    // Short bobbed Smilodon tail & muscular body
    shadedOval(tawny.darken(0.12f), 146f, 86f, 26f, 15f)
    shadedOval(tawny, 50f, 74f, 106f, 60f)
    shadedOval(cream.copy(alpha = 0.72f), 70f, 114f, 62f, 16f, outlineAlpha = 0f)

    // Near muscular legs
    taperedLeg(62f, 114f, 58f, 136f, 58f, 158f, 20f, 14f, tawny, isPaw = true)
    taperedLeg(142f, 114f, 146f, 136f, 146f, 158f, 20f, 14f, tawny, isPaw = true)

    // Subtle feline spots
    drawRosettes(listOf(84f to 92f, 106f to 88f, 128f to 96f, 98f to 108f, 122f to 110f), Color(0xFF9E642C).copy(alpha = 0.65f), tawny.darken(0.12f))

    // Broad Smilodon head, rounded ears, muzzle (strictly eyeless)
    shadedCircle(tawny, 36f, 48f, 10f)
    shadedCircle(tawny, 68f, 48f, 10f)
    shadedOval(tawny.lighten(0.04f), 26f, 46f, 56f, 56f)
    shadedOval(cream, 20f, 78f, 38f, 24f, outlineAlpha = 0.08f)

    // Iconic twin curved ivory saber fangs
    shadedPath(Path().apply { moveTo(28f, 94f); quadraticTo(24f, 114f, 28f, 128f); quadraticTo(35f, 112f, 36f, 94f); close() }, ivory, 94f, 128f)
    shadedPath(Path().apply { moveTo(40f, 94f); quadraticTo(38f, 112f, 42f, 124f); quadraticTo(48f, 110f, 48f, 94f); close() }, ivory.darken(0.05f), 94f, 124f)

    naturalNoseAndMouth(32f, 84f, noseWidth = 12f, noseHeight = 7.5f, noseColor = dark, showSmile = false)
}

private fun DrawScope.drawMegalodon() {
    val slate = Color(0xFF5D7484)
    val belly = Color(0xFFE2EBEF)

    // Towering ancient dorsal fin
    val dorsal = Path().apply {
        moveTo(74f, 68f)
        cubicTo(86f, 34f, 100f, 20f, 108f, 22f)
        cubicTo(106f, 46f, 112f, 62f, 120f, 74f)
        close()
    }
    shadedPath(dorsal, slate.darken(0.10f), 20f, 74f)

    // Massive prehistoric shark body + crescent tail (strictly eyeless)
    val body = Path().apply {
        moveTo(12f, 96f)
        cubicTo(48f, 50f, 118f, 52f, 152f, 86f)
        lineTo(188f, 50f)
        cubicTo(178f, 76f, 174f, 86f, 168f, 96f)
        lineTo(186f, 136f)
        cubicTo(168f, 124f, 158f, 114f, 148f, 108f)
        cubicTo(114f, 134f, 52f, 134f, 12f, 96f)
        close()
    }
    shadedPath(body, slate, 50f, 136f, highlightBoost = 0.24f, shadowBoost = 0.26f)
    shadedOval(belly, 40f, 100f, 98f, 26f, outlineAlpha = 0f)

    // Large sweeping pectoral fin
    shadedPath(Path().apply { moveTo(64f, 110f); cubicTo(62f, 136f, 74f, 156f, 88f, 152f); cubicTo(94f, 138f, 90f, 122f, 90f, 110f); close() }, slate.lighten(0.05f), 110f, 156f)

    // Five gill slits & serrated triangular teeth along jaw
    for (gx in listOf(52f, 59f, 66f, 73f)) {
        drawLine(slate.darken(0.45f), Offset(gx, 84f), Offset(gx - 2f, 104f), 2.5f, StrokeCap.Round)
    }
    drawPath(Path().apply { moveTo(20f, 102f); quadraticTo(38f, 110f, 50f, 106f) }, slate.darken(0.48f), style = Stroke(2.4f, cap = StrokeCap.Round))
    for (tx in listOf(26f, 34f, 42f)) {
        drawPath(smoothPolygonPath(tx to 104f, (tx + 3f) to 111f, (tx + 6f) to 105f), Color(0xFFFFFBF0))
    }
}

private fun DrawScope.drawDunkleosteus() {
    val bodyColor = Color(0xFF536F78)
    val bronze = Color(0xFF9C6D44)
    val plateLight = Color(0xFFC49261)
    val dark = Color(0xFF342720)

    // Sleek prehistoric fish body behind armor
    val body = Path().apply {
        moveTo(20f, 92f)
        cubicTo(54f, 56f, 122f, 62f, 154f, 88f)
        lineTo(188f, 62f)
        lineTo(172f, 96f)
        lineTo(184f, 126f)
        lineTo(150f, 108f)
        cubicTo(118f, 130f, 56f, 128f, 20f, 102f)
        close()
    }
    shadedPath(body, bodyColor, 58f, 130f)

    // Fin
    shadedPath(smoothPolygonPath(94f to 112f, 84f to 146f, 114f to 120f), bodyColor.lighten(0.05f), 112f, 146f)

    // Interlocking Devonian bronze armor plates on head & thorax (strictly eyeless)
    val mainShield = Path().apply {
        moveTo(18f, 94f)
        cubicTo(26f, 70f, 56f, 58f, 90f, 64f)
        lineTo(86f, 120f)
        cubicTo(54f, 122f, 28f, 114f, 18f, 102f)
        close()
    }
    shadedPath(mainShield, bronze, 60f, 122f, highlightBoost = 0.24f, shadowBoost = 0.26f)
    shadedPath(smoothPolygonPath(32f to 86f, 54f to 66f, 82f to 70f, 76f to 98f), plateLight, 66f, 98f, outlineAlpha = 0.22f)
    // Armored plate seam & tough shear jaw
    drawLine(dark.copy(alpha = 0.65f), Offset(56f, 64f), Offset(52f, 118f), 2.2f, StrokeCap.Round)
    drawPath(Path().apply { moveTo(18f, 98f); lineTo(42f, 96f); lineTo(50f, 102f); lineTo(62f, 96f) }, dark, style = Stroke(3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawTrilobite() {
    val shell = Color(0xFF9C704C)
    val ridge = Color(0xFFC79B71)
    val groove = Color(0xFF6A482F)

    // Delicate sweeping fossil antennae
    drawPath(Path().apply { moveTo(82f, 36f); cubicTo(62f, 14f, 48f, 18f, 44f, 34f) }, groove, style = Stroke(3.6f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(118f, 36f); cubicTo(138f, 14f, 152f, 18f, 156f, 34f) }, groove, style = Stroke(3.6f, cap = StrokeCap.Round))

    // Oval segmented carapace
    shadedOval(shell, 44f, 34f, 112f, 124f, highlightBoost = 0.20f, shadowBoost = 0.26f)

    // Arched cephalon head shield (strictly eyeless)
    val cephalon = Path().apply {
        moveTo(46f, 72f)
        cubicTo(48f, 26f, 152f, 26f, 154f, 72f)
        quadraticTo(100f, 66f, 46f, 72f)
        close()
    }
    shadedPath(cephalon, ridge, 30f, 74f)

    // Central raised axial lobe
    shadedOval(ridge, 80f, 42f, 40f, 108f, highlightBoost = 0.22f, shadowBoost = 0.22f)

    // Sculpted curved thoracic pleural ribs
    for (y in listOf(80f, 95f, 110f, 125f, 138f)) {
        drawPath(
            Path().apply { moveTo(50f, y + 4f); quadraticTo(100f, y - 4f, 150f, y + 4f) },
            color = groove,
            style = Stroke(width = 3.0f, cap = StrokeCap.Round),
        )
    }
    // Axial furrow grooves defining the 3 lobes
    drawLine(groove, Offset(80f, 66f), Offset(84f, 148f), 2.8f, StrokeCap.Round)
    drawLine(groove, Offset(120f, 66f), Offset(116f, 148f), 2.8f, StrokeCap.Round)
}

private fun DrawScope.drawMeganeura() {
    val wingTint = Color(0xFFB7E0D7)
    val vein = Color(0xFF578E84)
    val emerald = Color(0xFF3A7A62)
    val teal = Color(0xFF5EA18E)

    // 4 sweeping translucent veined dragonfly wings
    for (side in listOf(-1f, 1f)) {
        val foreWing = Path().apply {
            moveTo(100f + side * 8f, 60f)
            cubicTo(100f + side * 44f, 40f, 100f + side * 90f, 42f, 100f + side * 90f, 56f)
            cubicTo(100f + side * 88f, 70f, 100f + side * 44f, 72f, 100f + side * 8f, 66f)
            close()
        }
        val hindWing = Path().apply {
            moveTo(100f + side * 8f, 74f)
            cubicTo(100f + side * 42f, 68f, 100f + side * 82f, 72f, 100f + side * 82f, 86f)
            cubicTo(100f + side * 78f, 100f, 100f + side * 38f, 96f, 100f + side * 8f, 82f)
            close()
        }
        drawVeinedWing(
            foreWing, wingTint, vein,
            Offset(100f + side * 10f, 62f),
            listOf(Offset(100f + side * 84f, 52f), Offset(100f + side * 80f, 62f), Offset(100f + side * 56f, 66f)),
        )
        drawVeinedWing(
            hindWing, wingTint.darken(0.05f), vein,
            Offset(100f + side * 10f, 78f),
            listOf(Offset(100f + side * 76f, 82f), Offset(100f + side * 70f, 92f), Offset(100f + side * 46f, 92f)),
        )
    }

    // Smooth emerald head (strictly eyeless), muscular thorax & long iridescent segmented abdomen
    shadedOval(emerald, 86f, 50f, 28f, 38f, highlightBoost = 0.26f)
    shadedOval(emerald.lighten(0.08f), 89f, 32f, 22f, 20f)
    for (i in 0..5) {
        val w = 13f - i * 0.5f
        shadedOval(if (i % 2 == 0) emerald else teal, 100f - w * 0.5f, 88f + i * 11.5f, w, 13f, highlightBoost = 0.22f)
    }
}

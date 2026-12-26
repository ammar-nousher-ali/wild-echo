package com.origo.wildecho.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

/**
 * Naturalistic, strictly eyeless Canvas artwork for all extended species.
 * Coordinates use a 200 × 180 virtual canvas with soft ground shadow pre-drawn by AnimalArt.
 */
internal fun DrawScope.drawExtendedAnimal(name: String) {
    when (name) {
        // Birds (11)
        "African Grey Parrot" -> drawAfricanGreyParrot()
        "Crow" -> drawCrow()
        "Dove" -> drawDove()
        "Falcon" -> drawFalcon()
        "Robin" -> drawRobin()
        "Chicken" -> drawChicken()
        "Rooster" -> drawRooster()
        "Turkey" -> drawTurkey()
        "Duck" -> drawDuck()
        "Swan" -> drawSwan()
        "Penguin" -> drawPenguin()

        // Marine (3)
        "Bowhead Whale" -> drawWhale(isHumpback = false)
        "Humpback Whale" -> drawWhale(isHumpback = true)
        "Shark" -> drawShark()

        // Insects & Flyers (4)
        "Bee" -> drawBee()
        "Butterfly" -> drawButterfly()
        "Bat" -> drawBat()
        "Scorpion" -> drawScorpion()

        // Reptiles & Amphibians (6)
        "Alligator" -> drawAlligator()
        "Komodo Dragon" -> drawLizardLike(isKomodo = true)
        "Lizard" -> drawLizardLike(isKomodo = false)
        "Dinosaur" -> drawDinosaur()
        "Frog" -> drawFrog()
        "Rattlesnake" -> drawRattlesnake()

        // Mammals & Prehistoric (37)
        else -> drawMammalOrPrehistoric(name)
    }
}

// -----------------------------------------------------------------------------
// BIRDS (11)
// -----------------------------------------------------------------------------

/** Reusable organic perched bird with sculpted body, folded layered wing, tail, feet, and beak. */
private fun DrawScope.drawNaturalBird(
    bodyColor: Color,
    wingColor: Color,
    headColor: Color = bodyColor,
    tailColor: Color = wingColor,
    breastColor: Color? = null,
    beakColor: Color = Color(0xFFE0A43E),
    hookedBeak: Boolean = false,
    duckBill: Boolean = false,
    webbedFeet: Boolean = false,
    legColor: Color = Color(0xFF7B573A),
    featherTint: Color = bodyColor.lighten(0.28f),
) {
    // Feet / legs (behind belly)
    if (webbedFeet) {
        for (lx in listOf(88f, 114f)) {
            drawLine(legColor, Offset(lx, 134f), Offset(lx - 2f, 155f), 5.5f, StrokeCap.Round)
            shadedPath(
                smoothPolygonPath((lx - 2f) to 153f, (lx - 18f) to 161f, (lx - 4f) to 163f, (lx + 10f) to 161f),
                legColor, 152f, 163f,
            )
        }
    } else {
        for (lx in listOf(88f, 114f)) {
            drawLine(legColor, Offset(lx, 134f), Offset(lx - 3f, 157f), 4.5f, StrokeCap.Round)
            drawLine(legColor, Offset(lx - 3f, 157f), Offset(lx - 15f, 160f), 3.4f, StrokeCap.Round)
            drawLine(legColor, Offset(lx - 3f, 157f), Offset(lx - 6f, 162f), 3.4f, StrokeCap.Round)
            drawLine(legColor, Offset(lx - 3f, 157f), Offset(lx + 7f, 159f), 3.2f, StrokeCap.Round)
        }
    }

    // Layered tail feathers
    val tail = Path().apply {
        moveTo(126f, 106f)
        cubicTo(150f, 108f, 174f, 114f, 184f, 126f)
        cubicTo(172f, 134f, 150f, 135f, 122f, 128f)
        close()
    }
    shadedPath(tail, tailColor, 104f, 136f)
    drawLine(tailColor.darken(0.32f).copy(alpha = 0.45f), Offset(136f, 116f), Offset(176f, 125f), 1.5f, StrokeCap.Round)
    drawLine(tailColor.darken(0.32f).copy(alpha = 0.45f), Offset(132f, 122f), Offset(168f, 130f), 1.5f, StrokeCap.Round)

    // Smooth organic bird torso & curved neck
    val torso = Path().apply {
        moveTo(54f, 84f)
        cubicTo(54f, 60f, 96f, 62f, 126f, 82f)
        cubicTo(148f, 96f, 146f, 124f, 126f, 136f)
        cubicTo(100f, 148f, 62f, 142f, 52f, 116f)
        cubicTo(48f, 104f, 50f, 92f, 54f, 84f)
        close()
    }
    shadedPath(torso, bodyColor, 60f, 145f, highlightBoost = 0.20f, shadowBoost = 0.24f)

    // Optional tinted breast plumage
    if (breastColor != null) {
        val breast = Path().apply {
            moveTo(56f, 84f)
            cubicTo(68f, 80f, 84f, 90f, 88f, 112f)
            cubicTo(88f, 130f, 74f, 138f, 58f, 124f)
            cubicTo(50f, 112f, 50f, 96f, 56f, 84f)
            close()
        }
        shadedPath(breast, breastColor, 82f, 136f, outlineAlpha = 0f)
    }

    // Sculpted head & nape (strictly eyeless)
    val head = Path().apply {
        moveTo(52f, 70f)
        cubicTo(46f, 40f, 82f, 32f, 94f, 52f)
        cubicTo(102f, 66f, 98f, 88f, 80f, 94f)
        cubicTo(62f, 96f, 52f, 84f, 52f, 70f)
        close()
    }
    shadedPath(head, headColor, 34f, 96f, highlightBoost = 0.22f, shadowBoost = 0.18f)

    // Beak styles
    when {
        hookedBeak -> {
            val upper = Path().apply {
                moveTo(54f, 55f)
                cubicTo(34f, 52f, 26f, 66f, 34f, 81f)
                cubicTo(39f, 74f, 46f, 70f, 56f, 69f)
                close()
            }
            val lower = Path().apply {
                moveTo(41f, 70f)
                quadraticTo(46f, 78f, 56f, 74f)
                lineTo(55f, 68f)
                close()
            }
            shadedPath(lower, beakColor.darken(0.18f), 68f, 79f)
            shadedPath(upper, beakColor, 52f, 81f, highlightBoost = 0.28f)
            // Pale waxy cere at beak base
            shadedOval(Color(0xFFE6DFD3), 48f, 54f, 9f, 7f, outlineAlpha = 0.10f)
        }
        duckBill -> {
            val bill = Path().apply {
                moveTo(54f, 58f)
                cubicTo(34f, 58f, 22f, 62f, 22f, 68f)
                cubicTo(22f, 74f, 38f, 76f, 56f, 72f)
                close()
            }
            shadedPath(bill, beakColor, 58f, 76f, highlightBoost = 0.28f)
            drawLine(beakColor.darken(0.4f).copy(alpha = 0.6f), Offset(24f, 68f), Offset(52f, 69f), 1.4f, StrokeCap.Round)
            drawOval(beakColor.darken(0.45f), Offset(38f, 62f), Size(4.2f, 2.5f))
        }
        else -> {
            val beak = Path().apply {
                moveTo(54f, 56f)
                quadraticTo(38f, 58f, 28f, 66f)
                quadraticTo(40f, 72f, 56f, 70f)
                close()
            }
            shadedPath(beak, beakColor, 56f, 72f, highlightBoost = 0.28f)
            drawLine(beakColor.darken(0.38f).copy(alpha = 0.6f), Offset(31f, 66f), Offset(54f, 65f), 1.3f, StrokeCap.Round)
        }
    }

    // Layered folded wing with primary & secondary feather scallops
    val wing = Path().apply {
        moveTo(76f, 88f)
        cubicTo(94f, 78f, 134f, 86f, 148f, 114f)
        cubicTo(136f, 128f, 102f, 130f, 80f, 116f)
        cubicTo(72f, 108f, 70f, 96f, 76f, 88f)
        close()
    }
    shadedPath(wing, wingColor, 80f, 128f, highlightBoost = 0.18f, shadowBoost = 0.26f)
    drawFeatherScallops(86f, 96f, cols = 3, rows = 2, spacingX = 14f, spacingY = 11f, color = featherTint.copy(alpha = 0.45f))
    // Primary flight feather tips
    for (i in 0..2) {
        val sx = 110f + i * 9f
        val sy = 104f + i * 4f
        drawLine(wingColor.darken(0.38f).copy(alpha = 0.48f), Offset(sx, sy), Offset(sx + 20f, sy + 11f), 1.6f, StrokeCap.Round)
    }
}

private fun DrawScope.drawAfricanGreyParrot() {
    val silverGrey = Color(0xFF9EA8AC)
    val wingGrey = Color(0xFF7B878C)
    val crimson = Color(0xFFC9473A)
    drawNaturalBird(
        bodyColor = silverGrey,
        wingColor = wingGrey,
        headColor = Color(0xFFB5BEC2),
        tailColor = crimson,
        beakColor = Color(0xFF3E3A3B),
        hookedBeak = true,
        legColor = Color(0xFF67686B),
        featherTint = Color(0xFFE7ECEE),
    )
    // Characteristic pale scalloped face patch (smooth, strictly eyeless)
    shadedOval(Color(0xFFE8E9E4), 52f, 48f, 24f, 17f, highlightBoost = 0.1f, shadowBoost = 0.08f, outlineAlpha = 0f)
    drawFeatherScallops(64f, 74f, cols = 2, rows = 2, spacingX = 10f, spacingY = 8f, color = Color.White.copy(alpha = 0.42f))
}

private fun DrawScope.drawCrow() {
    drawNaturalBird(
        bodyColor = Color(0xFF393B4E),
        wingColor = Color(0xFF4F516C),
        headColor = Color(0xFF2F3142),
        tailColor = Color(0xFF2E3040),
        beakColor = Color(0xFF27272E),
        legColor = Color(0xFF343339),
        featherTint = Color(0xFF8388A8),
    )
}

private fun DrawScope.drawDove() {
    drawNaturalBird(
        bodyColor = Color(0xFFDDD6C6),
        wingColor = Color(0xFFC2BBA9),
        headColor = Color(0xFFE8E2D5),
        tailColor = Color(0xFFB8B09E),
        beakColor = Color(0xFF9C7B68),
        legColor = Color(0xFFB8786C),
        featherTint = Color(0xFFFFFCF4),
    )
    // Delicate subtle neck shimmer band
    drawPath(
        Path().apply { moveTo(60f, 80f); quadraticTo(74f, 86f, 86f, 80f) },
        color = Color(0xFF9EA69A).copy(alpha = 0.45f),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawFalcon() {
    drawNaturalBird(
        bodyColor = Color(0xFF7D8B94),
        wingColor = Color(0xFF5D666E),
        headColor = Color(0xFF4F5961),
        tailColor = Color(0xFF556068),
        breastColor = Color(0xFFF3E9D4),
        beakColor = Color(0xFF4A4A50),
        hookedBeak = true,
        legColor = Color(0xFFD5A140),
        featherTint = Color(0xFFDCE3E8),
    )
    // Falcon dark malar cheek stripe (below where eye would be — purely plumage bar) & barred chest
    for (y in listOf(96f, 106f, 116f, 125f)) {
        drawLine(Color(0xFF6B594B).copy(alpha = 0.65f), Offset(60f, y), Offset(76f, y + 2f), 2.2f, StrokeCap.Round)
    }
}

private fun DrawScope.drawRobin() {
    drawNaturalBird(
        bodyColor = Color(0xFF7D6554),
        wingColor = Color(0xFF645144),
        headColor = Color(0xFF6E5747),
        tailColor = Color(0xFF5B4A3E),
        breastColor = Color(0xFFD86B43),
        beakColor = Color(0xFFDCA645),
        legColor = Color(0xFF73533C),
        featherTint = Color(0xFFCBBBA9),
    )
}

private fun DrawScope.drawChicken() {
    drawNaturalBird(
        bodyColor = Color(0xFFDAA462),
        wingColor = Color(0xFFB37943),
        headColor = Color(0xFFE2AE6E),
        tailColor = Color(0xFF9A6337),
        beakColor = Color(0xFFE6B54D),
        legColor = Color(0xFFD49A42),
        featherTint = Color(0xFFFFE7BE),
    )
    val red = Color(0xFFC94B3F)
    // Scalloped red comb & wattle
    shadedCircle(red, 58f, 38f, 7.5f)
    shadedCircle(red, 68f, 35f, 8.5f)
    shadedCircle(red, 78f, 38f, 7f)
    shadedOval(red, 45f, 69f, 11f, 15f)
}

private fun DrawScope.drawRooster() {
    // Lush curved iridescent sickle tail plumes behind rooster
    val plumeColors = listOf(Color(0xFF2F5E52), Color(0xFF28454A), Color(0xFF427A66), Color(0xFF3A4958))
    plumeColors.forEachIndexed { idx, color ->
        val plume = Path().apply {
            moveTo(126f, 108f)
            cubicTo(156f, 68f - idx * 6f, 184f, 44f + idx * 8f, 180f - idx * 7f, 104f + idx * 5f)
            cubicTo(172f - idx * 5f, 74f + idx * 6f, 154f, 84f, 134f, 120f)
            close()
        }
        shadedPath(plume, color, 42f, 122f)
    }
    drawNaturalBird(
        bodyColor = Color(0xFFD89748),
        wingColor = Color(0xFF9C4B33),
        headColor = Color(0xFFE4AA56),
        tailColor = Color(0xFF2E5A4E),
        breastColor = Color(0xFF463B37),
        beakColor = Color(0xFFE8B54A),
        legColor = Color(0xFFD69F42),
        featherTint = Color(0xFFFFD8A2),
    )
    // Tall crimson comb & long wattle
    val red = Color(0xFFC94238)
    shadedCircle(red, 55f, 37f, 8f)
    shadedCircle(red, 66f, 32f, 9.5f)
    shadedCircle(red, 77f, 34f, 9f)
    shadedCircle(red, 87f, 39f, 7f)
    shadedOval(red, 44f, 70f, 12f, 20f)
}

private fun DrawScope.drawTurkey() {
    // Grand fanned bronze & ivory-tipped tail feathers
    val fanColors = listOf(Color(0xFF6B422B), Color(0xFF9A653A), Color(0xFF5A3929))
    for (i in 0..8) {
        val deg = -68.0 + i * 17.0
        val rad = Math.toRadians(deg)
        val cx = 114f
        val cy = 112f
        val tipX = cx + 76f * sin(rad).toFloat()
        val tipY = cy - 76f * cos(rad).toFloat()
        val perpX = cos(rad).toFloat() * 11f
        val perpY = sin(rad).toFloat() * 11f
        val feather = Path().apply {
            moveTo(cx, cy)
            quadraticTo(cx + (tipX - cx) * 0.65f - perpX, cy + (tipY - cy) * 0.65f - perpY, tipX, tipY)
            quadraticTo(cx + (tipX - cx) * 0.65f + perpX, cy + (tipY - cy) * 0.65f + perpY, cx, cy)
            close()
        }
        shadedPath(feather, fanColors[i % fanColors.size], 32f, 120f, outlineAlpha = 0.2f)
        // Pale cream tip band
        drawCircle(Color(0xFFEEDCC1), 4.5f, Offset(tipX - (tipX - cx) * 0.08f, tipY - (tipY - cy) * 0.08f))
    }
    drawNaturalBird(
        bodyColor = Color(0xFF6E4732),
        wingColor = Color(0xFF4F5F4E),
        headColor = Color(0xFFB55C4C),
        tailColor = Color(0xFF5D3A27),
        beakColor = Color(0xFFDDA84A),
        legColor = Color(0xFF9C7250),
        featherTint = Color(0xFFD6B593),
    )
    // Snood & red wattle
    shadedOval(Color(0xFFC94B3F), 43f, 65f, 11f, 28f)
    shadedOval(Color(0xFF8AA1B0), 54f, 44f, 22f, 14f, outlineAlpha = 0f)
}

private fun DrawScope.drawDuck() {
    drawNaturalBird(
        bodyColor = Color(0xFF9E8770),
        wingColor = Color(0xFF7C6957),
        headColor = Color(0xFF346E4E),
        tailColor = Color(0xFF594D43),
        breastColor = Color(0xFF874E3B),
        beakColor = Color(0xFFE8B744),
        duckBill = true,
        webbedFeet = true,
        legColor = Color(0xFFD88443),
        featherTint = Color(0xFFE9DFCE),
    )
    // Classic mallard white neck ring & metallic blue speculum wing patch
    drawPath(
        Path().apply { moveTo(54f, 84f); quadraticTo(72f, 92f, 90f, 85f) },
        color = Color(0xFFFFFAF0),
        style = Stroke(width = 4.5f, cap = StrokeCap.Round),
    )
    shadedPath(
        smoothPolygonPath(96f to 105f, 128f to 110f, 125f to 121f, 94f to 116f),
        Color(0xFF3E6F9A), 104f, 122f, outlineAlpha = 0.25f,
    )
}

private fun DrawScope.drawSwan() {
    val ivory = Color(0xFFFFFCF3)
    val creamWing = Color(0xFFEFE6D2)
    val coral = Color(0xFFD97246)
    val water = Color(0xFF6AA0AD)

    // Gentle pond water ripples beneath swan
    drawPath(
        Path().apply { moveTo(30f, 152f); quadraticTo(72f, 147f, 108f, 152f); quadraticTo(144f, 157f, 174f, 151f) },
        color = water.copy(alpha = 0.55f),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply { moveTo(52f, 160f); quadraticTo(100f, 164f, 150f, 159f) },
        color = water.copy(alpha = 0.35f),
        style = Stroke(width = 2.4f, cap = StrokeCap.Round),
    )

    // Buoyant sculpted swan body + lifted tail
    val body = Path().apply {
        moveTo(64f, 118f)
        cubicTo(68f, 88f, 138f, 84f, 162f, 102f)
        lineTo(184f, 90f)
        cubicTo(176f, 118f, 160f, 144f, 124f, 148f)
        cubicTo(86f, 150f, 62f, 140f, 64f, 118f)
        close()
    }
    shadedPath(body, ivory, 84f, 150f, highlightBoost = 0.14f, shadowBoost = 0.16f)

    // Graceful S-curved swan neck
    val neck = Path().apply {
        moveTo(74f, 118f)
        cubicTo(48f, 98f, 44f, 62f, 58f, 40f)
        cubicTo(68f, 26f, 84f, 26f, 84f, 40f)
        cubicTo(84f, 52f, 66f, 64f, 70f, 86f)
        cubicTo(74f, 98f, 86f, 104f, 92f, 114f)
        close()
    }
    shadedPath(neck, ivory, 26f, 118f, highlightBoost = 0.12f, shadowBoost = 0.16f)

    // Sculpted head & orange beak with black knob (strictly eyeless)
    shadedOval(ivory, 44f, 26f, 34f, 26f, highlightBoost = 0.12f, shadowBoost = 0.14f)
    shadedPath(smoothPolygonPath(46f to 36f, 24f to 44f, 47f to 48f), coral, 36f, 48f)
    shadedCircle(Color(0xFF3E3533), 45f, 38f, 3.8f, outlineAlpha = 0f)

    // Raised folded feather wing layers
    val wing1 = Path().apply {
        moveTo(92f, 102f)
        cubicTo(116f, 88f, 148f, 94f, 162f, 114f)
        cubicTo(144f, 128f, 108f, 130f, 92f, 118f)
        close()
    }
    shadedPath(wing1, creamWing, 90f, 130f)
    drawFeatherScallops(102f, 104f, cols = 3, rows = 2, spacingX = 14f, spacingY = 9f, color = Color(0xFFCBBFA5))
}

private fun DrawScope.drawPenguin() {
    val charcoal = Color(0xFF2F343D)
    val ivory = Color(0xFFFFFBF0)
    val gold = Color(0xFFE7A93C)
    val foot = Color(0xFFD97E42)

    // Webbed orange feet
    shadedOval(foot, 64f, 149f, 31f, 14f)
    shadedOval(foot, 106f, 149f, 31f, 14f)

    // Sleek flippers
    val leftFlipper = Path().apply {
        moveTo(64f, 70f)
        cubicTo(42f, 88f, 34f, 118f, 44f, 130f)
        cubicTo(54f, 132f, 64f, 114f, 68f, 94f)
        close()
    }
    val rightFlipper = Path().apply {
        moveTo(136f, 70f)
        cubicTo(158f, 88f, 166f, 118f, 156f, 130f)
        cubicTo(146f, 132f, 136f, 114f, 132f, 94f)
        close()
    }
    shadedPath(leftFlipper, charcoal, 70f, 132f)
    shadedPath(rightFlipper, charcoal, 70f, 132f)

    // Upright sculpted penguin body & head (strictly eyeless)
    val body = Path().apply {
        moveTo(64f, 72f)
        cubicTo(62f, 24f, 138f, 24f, 136f, 72f)
        cubicTo(146f, 112f, 140f, 154f, 100f, 156f)
        cubicTo(60f, 154f, 54f, 112f, 64f, 72f)
        close()
    }
    shadedPath(body, charcoal, 26f, 156f, highlightBoost = 0.20f, shadowBoost = 0.25f)

    // Warm Emperor-penguin golden neck blush & pearlescent white belly
    shadedOval(gold.lighten(0.18f), 74f, 58f, 52f, 30f, outlineAlpha = 0f)
    shadedOval(ivory, 73f, 72f, 54f, 78f, highlightBoost = 0.10f, shadowBoost = 0.14f, outlineAlpha = 0f)

    // Tapered sleek orange-and-black beak
    shadedPath(
        Path().apply {
            moveTo(74f, 48f)
            quadraticTo(54f, 52f, 44f, 59f)
            quadraticTo(58f, 64f, 76f, 60f)
            close()
        },
        gold, 48f, 64f,
    )
}

// -----------------------------------------------------------------------------
// MARINE (3)
// -----------------------------------------------------------------------------

private fun DrawScope.drawWhale(isHumpback: Boolean) {
    val ocean = if (isHumpback) Color(0xFF4D7B8F) else Color(0xFF456D80)
    val belly = Color(0xFFE7EFEF)

    // Subtle dorsal hump on Humpback
    if (isHumpback) {
        val hump = Path().apply {
            moveTo(106f, 68f)
            cubicTo(116f, 50f, 126f, 52f, 132f, 72f)
            close()
        }
        shadedPath(hump, ocean.darken(0.08f), 50f, 74f)
    }

    // Sweeping organic whale silhouette & split fluke (strictly eyeless)
    val whale = Path().apply {
        moveTo(20f, 94f)
        cubicTo(24f, 60f, 88f, 48f, 148f, 86f)
        // Upper fluke
        cubicTo(164f, 74f, 178f, 58f, 186f, 62f)
        cubicTo(182f, 78f, 176f, 88f, 172f, 96f)
        // Lower fluke
        cubicTo(178f, 106f, 184f, 118f, 186f, 130f)
        cubicTo(172f, 130f, 160f, 116f, 146f, 108f)
        // Curved underside
        cubicTo(106f, 134f, 44f, 136f, 20f, 108f)
        close()
    }
    shadedPath(whale, ocean, 52f, 136f, highlightBoost = 0.24f, shadowBoost = 0.24f)

    // Pale belly & pleated baleen throat grooves
    val throat = Path().apply {
        moveTo(24f, 104f)
        cubicTo(54f, 98f, 106f, 102f, 140f, 110f)
        cubicTo(114f, 130f, 52f, 132f, 24f, 104f)
        close()
    }
    shadedPath(throat, belly, 98f, 132f, highlightBoost = 0.12f, shadowBoost = 0.14f, outlineAlpha = 0f)
    val grooveColor = ocean.darken(0.18f).copy(alpha = 0.45f)
    for (i in 0..3) {
        val gy = 109f + i * 4.5f
        drawPath(
            Path().apply { moveTo(36f + i * 4f, gy); quadraticTo(78f, gy + 5f, 118f - i * 4f, gy - 1f) },
            color = grooveColor,
            style = Stroke(width = 1.6f, cap = StrokeCap.Round),
        )
    }

    // Mouth arch line (bowhead has iconic high arched mouth)
    drawPath(
        Path().apply {
            if (isHumpback) {
                moveTo(22f, 102f); quadraticTo(58f, 106f, 84f, 102f)
            } else {
                moveTo(21f, 103f); cubicTo(44f, 82f, 70f, 84f, 86f, 104f)
            }
        },
        color = ocean.darken(0.42f).copy(alpha = 0.65f),
        style = Stroke(width = 2.0f, cap = StrokeCap.Round),
    )

    // Long scalloped pectoral flipper for Humpback or shorter rounded paddle for Bowhead
    val flipper = if (isHumpback) {
        Path().apply {
            moveTo(76f, 108f)
            cubicTo(88f, 134f, 104f, 160f, 122f, 158f)
            cubicTo(126f, 146f, 114f, 124f, 106f, 108f)
            close()
        }
    } else {
        Path().apply {
            moveTo(82f, 110f)
            cubicTo(90f, 132f, 104f, 146f, 116f, 142f)
            cubicTo(120f, 132f, 110f, 118f, 104f, 108f)
            close()
        }
    }
    shadedPath(flipper, if (isHumpback) belly.darken(0.08f) else ocean.lighten(0.06f), 108f, 160f)

    // Subtle snout tubercles on Humpback
    if (isHumpback) {
        for ((tx, ty) in listOf(30f to 84f, 40f to 76f, 52f to 71f)) {
            shadedCircle(ocean.lighten(0.10f), tx, ty, 3.2f, outlineAlpha = 0f)
        }
    }
}

private fun DrawScope.drawShark() {
    val slate = Color(0xFF7B8E99)
    val belly = Color(0xFFEDF2F4)

    // Tall curved dorsal fin
    val dorsal = Path().apply {
        moveTo(82f, 70f)
        cubicTo(92f, 42f, 106f, 26f, 112f, 28f)
        cubicTo(110f, 48f, 114f, 62f, 122f, 74f)
        close()
    }
    shadedPath(dorsal, slate.darken(0.08f), 26f, 74f)

    // Hydrodynamic shark torso & asymmetrical crescent caudal tail (strictly eyeless)
    val body = Path().apply {
        moveTo(16f, 96f)
        cubicTo(48f, 60f, 116f, 60f, 152f, 88f)
        // Tall upper tail lobe
        lineTo(186f, 54f)
        cubicTo(180f, 76f, 174f, 88f, 168f, 96f)
        // Shorter lower tail lobe
        lineTo(182f, 128f)
        cubicTo(166f, 120f, 158f, 112f, 150f, 106f)
        cubicTo(114f, 126f, 56f, 126f, 16f, 96f)
        close()
    }
    shadedPath(body, slate, 54f, 128f, highlightBoost = 0.24f, shadowBoost = 0.24f)

    // Countershaded crisp pale belly
    val under = Path().apply {
        moveTo(24f, 101f)
        cubicTo(62f, 98f, 112f, 100f, 146f, 105f)
        cubicTo(112f, 124f, 58f, 124f, 24f, 101f)
        close()
    }
    shadedPath(under, belly, 98f, 124f, highlightBoost = 0.10f, shadowBoost = 0.12f, outlineAlpha = 0f)

    // Swept pectoral fin
    val pec = Path().apply {
        moveTo(74f, 108f)
        cubicTo(78f, 132f, 94f, 152f, 106f, 150f)
        cubicTo(106f, 136f, 100f, 120f, 98f, 108f)
        close()
    }
    shadedPath(pec, slate.lighten(0.05f), 108f, 152f)

    // Realistic gill slits & subtle mouth curve
    for (gx in listOf(58f, 65f, 72f, 79f)) {
        drawPath(
            Path().apply { moveTo(gx, 88f); quadraticTo(gx - 3f, 97f, gx - 1f, 105f) },
            color = slate.darken(0.45f).copy(alpha = 0.65f),
            style = Stroke(width = 1.9f, cap = StrokeCap.Round),
        )
    }
    drawPath(
        Path().apply { moveTo(28f, 103f); quadraticTo(42f, 107f, 52f, 104f) },
        color = slate.darken(0.45f).copy(alpha = 0.6f),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round),
    )
}

// -----------------------------------------------------------------------------
// INSECTS & FLYERS (4)
// -----------------------------------------------------------------------------

private fun DrawScope.drawBee() {
    val gold = Color(0xFFE7B23B)
    val charcoal = Color(0xFF3A312C)
    val wingTint = Color(0xFFD2EBE6)
    val vein = Color(0xFF7CA39C)

    // Translucent veined wings behind thorax
    val backWing = Path().apply {
        moveTo(86f, 82f)
        cubicTo(62f, 34f, 92f, 18f, 114f, 44f)
        cubicTo(122f, 58f, 110f, 78f, 92f, 86f)
        close()
    }
    val frontWing = Path().apply {
        moveTo(96f, 84f)
        cubicTo(102f, 30f, 146f, 24f, 152f, 54f)
        cubicTo(154f, 72f, 126f, 86f, 100f, 88f)
        close()
    }
    drawVeinedWing(backWing, wingTint, vein, Offset(88f, 82f), listOf(Offset(76f, 40f), Offset(94f, 32f), Offset(108f, 48f)))
    drawVeinedWing(frontWing, wingTint.lighten(0.15f), vein, Offset(98f, 84f), listOf(Offset(116f, 38f), Offset(138f, 44f), Offset(146f, 64f)))

    // 6 jointed legs
    for ((x, dx) in listOf(76f to -8f, 98f to -2f, 122f to 10f)) {
        drawPath(
            Path().apply { moveTo(x, 124f); lineTo(x + dx * 0.5f, 140f); lineTo(x + dx, 154f) },
            color = charcoal,
            style = Stroke(width = 3.8f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    // Tapered abdomen with soft stinger tip & curved honeybee stripes
    val abdomen = Path().apply {
        moveTo(84f, 86f)
        cubicTo(116f, 74f, 162f, 84f, 168f, 108f)
        cubicTo(162f, 134f, 114f, 142f, 82f, 126f)
        close()
    }
    shadedPath(abdomen, gold, 76f, 140f)
    for (sx in listOf(102f, 122f, 142f)) {
        drawPath(
            Path().apply {
                moveTo(sx, 83f + if (sx > 130f) 4f else 0f)
                quadraticTo(sx + 8f, 108f, sx - 2f, 133f - if (sx > 130f) 5f else 0f)
            },
            color = charcoal,
            style = Stroke(width = 9.5f, cap = StrokeCap.Round),
        )
    }

    // Fuzzy golden thorax & smooth eyeless head + curved antennae
    shadedCircle(gold.darken(0.06f), 78f, 102f, 24f)
    drawFurStrokes(listOf(70f to 88f, 78f to 86f, 86f to 90f, 74f to 112f, 84f to 114f), Color(0xFFFFF2C8).copy(alpha = 0.65f), 5.5f, 0.3f)
    shadedCircle(charcoal, 50f, 98f, 18f, highlightBoost = 0.28f)
    drawPath(Path().apply { moveTo(42f, 83f); quadraticTo(30f, 66f, 22f, 68f) }, charcoal, style = Stroke(3.2f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(52f, 80f); quadraticTo(50f, 62f, 40f, 58f) }, charcoal, style = Stroke(3.2f, cap = StrokeCap.Round))
}

private fun DrawScope.drawButterfly() {
    val amber = Color(0xFFE7A23C)
    val rust = Color(0xFFD26E41)
    val border = Color(0xFF3C2D27)
    val cream = Color(0xFFFFF5DE)

    // Symmetrical scalloped upper & lower Monarch wings
    for (side in listOf(-1f, 1f)) {
        val upper = Path().apply {
            moveTo(100f + side * 4f, 84f)
            cubicTo(100f + side * 34f, 26f, 100f + side * 86f, 22f, 100f + side * 84f, 66f)
            cubicTo(100f + side * 82f, 94f, 100f + side * 48f, 104f, 100f + side * 6f, 98f)
            close()
        }
        val lower = Path().apply {
            moveTo(100f + side * 5f, 98f)
            cubicTo(100f + side * 48f, 98f, 100f + side * 68f, 120f, 100f + side * 54f, 146f)
            cubicTo(100f + side * 38f, 162f, 100f + side * 12f, 142f, 100f + side * 4f, 114f)
            close()
        }
        shadedPath(upper, amber, 26f, 104f, highlightBoost = 0.24f, shadowBoost = 0.16f)
        shadedPath(lower, rust, 96f, 158f, highlightBoost = 0.22f, shadowBoost = 0.18f)
        drawPath(upper, border, style = Stroke(width = 4.5f, join = StrokeJoin.Round))
        drawPath(lower, border, style = Stroke(width = 4.0f, join = StrokeJoin.Round))

        // Delicate wing veins
        for ((tx, ty) in listOf(76f to 52f, 76f to 74f, 58f to 90f)) {
            drawLine(border.copy(alpha = 0.6f), Offset(100f + side * 8f, 88f), Offset(100f + side * tx, ty), 1.6f, StrokeCap.Round)
        }
        for ((tx, ty) in listOf(52f to 122f, 42f to 142f)) {
            drawLine(border.copy(alpha = 0.55f), Offset(100f + side * 8f, 104f), Offset(100f + side * tx, ty), 1.4f, StrokeCap.Round)
        }
        // Pearly border spots
        for ((sx, sy) in listOf(76f to 44f, 79f to 58f, 76f to 72f, 52f to 134f, 38f to 146f)) {
            drawCircle(cream, 3.0f, Offset(100f + side * sx, sy))
        }
        // Warm golden center shimmer
        shadedOval(cream.copy(alpha = 0.48f), if (side < 0) 44f else 128f, 50f, 28f, 24f, outlineAlpha = 0f)
    }

    // Slender segmented body + curled antennae (strictly eyeless)
    shadedOval(border, 94f, 64f, 12f, 72f, highlightBoost = 0.30f)
    shadedCircle(border, 100f, 58f, 8f, highlightBoost = 0.30f)
    drawPath(Path().apply { moveTo(97f, 52f); quadraticTo(86f, 32f, 76f, 36f) }, border, style = Stroke(2.4f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(103f, 52f); quadraticTo(114f, 32f, 124f, 36f) }, border, style = Stroke(2.4f, cap = StrokeCap.Round))
    drawCircle(border, 2.8f, Offset(76f, 36f))
    drawCircle(border, 2.8f, Offset(124f, 36f))
}

private fun DrawScope.drawBat() {
    val wing = Color(0xFF4F6472)
    val fur = Color(0xFF6B5349)
    val earInner = Color(0xFFC29A8B)

    // Scalloped leathery wings with anatomical wing-finger bones
    for (side in listOf(-1f, 1f)) {
        val membrane = Path().apply {
            moveTo(100f + side * 12f, 76f)
            cubicTo(100f + side * 42f, 52f, 100f + side * 74f, 34f, 100f + side * 90f, 44f)
            cubicTo(100f + side * 92f, 72f, 100f + side * 86f, 96f, 100f + side * 78f, 114f)
            quadraticTo(100f + side * 64f, 98f, 100f + side * 52f, 122f)
            quadraticTo(100f + side * 36f, 106f, 100f + side * 22f, 126f)
            lineTo(100f + side * 10f, 116f)
            close()
        }
        shadedPath(membrane, wing, 34f, 128f, highlightBoost = 0.22f, shadowBoost = 0.28f)
        // Wing ribs
        val ribColor = wing.lighten(0.28f).copy(alpha = 0.65f)
        val joint = Offset(100f + side * 52f, 56f)
        drawLine(ribColor, Offset(100f + side * 12f, 78f), joint, 2.4f, StrokeCap.Round)
        drawLine(ribColor, joint, Offset(100f + side * 88f, 46f), 2.0f, StrokeCap.Round)
        drawLine(ribColor, joint, Offset(100f + side * 78f, 112f), 1.8f, StrokeCap.Round)
        drawLine(ribColor, joint, Offset(100f + side * 52f, 120f), 1.8f, StrokeCap.Round)
        drawLine(ribColor, joint, Offset(100f + side * 24f, 124f), 1.6f, StrokeCap.Round)
    }

    // Fuzzy bat body & tall upright leaf-ears (strictly eyeless)
    shadedOval(fur, 82f, 74f, 36f, 62f)
    shadedPath(smoothPolygonPath(84f to 74f, 80f to 38f, 98f to 64f), fur, 38f, 74f)
    shadedPath(smoothPolygonPath(116f to 74f, 120f to 38f, 102f to 64f), fur, 38f, 74f)
    shadedPath(smoothPolygonPath(86f to 70f, 84f to 48f, 95f to 65f), earInner, 48f, 70f, outlineAlpha = 0f)
    shadedPath(smoothPolygonPath(114f to 70f, 116f to 48f, 105f to 65f), earInner, 48f, 70f, outlineAlpha = 0f)
    shadedCircle(fur.lighten(0.06f), 100f, 74f, 20f)
    // Tiny cute bat nose
    naturalNoseAndMouth(100f, 80f, noseWidth = 9f, noseHeight = 6f, noseColor = Color(0xFF42322D), showSmile = false)
    // Little toes tucked at bottom
    for (tx in listOf(92f, 96f, 104f, 108f)) {
        drawLine(fur.darken(0.3f), Offset(tx, 134f), Offset(tx, 144f), 2.5f, StrokeCap.Round)
    }
}

private fun DrawScope.drawScorpion() {
    val amber = Color(0xFFC98D47)
    val carapace = Color(0xFF8C562C)

    // 4 pairs of jointed legs (far legs shaded behind)
    for (i in 0..3) {
        val sx = 72f + i * 14f
        drawPath(
            Path().apply { moveTo(sx, 116f); lineTo(sx - 10f + i * 4f, 136f); lineTo(sx - 18f + i * 7f, 154f) },
            color = carapace,
            style = Stroke(width = 4.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    // Curved segmented metasoma tail + venomous telson stinger
    val tailSegs = listOf(
        128f to 104f, 146f to 96f, 160f to 82f, 162f to 62f, 152f to 44f, 134f to 36f
    )
    tailSegs.forEachIndexed { idx, (tx, ty) ->
        shadedCircle(if (idx % 2 == 0) amber else amber.darken(0.10f), tx, ty, 10.5f - idx * 0.7f)
    }
    // Stinger tip
    shadedPath(
        Path().apply {
            moveTo(132f, 34f)
            quadraticTo(116f, 28f, 110f, 44f)
            quadraticTo(122f, 44f, 132f, 42f)
            close()
        },
        carapace.darken(0.22f), 28f, 46f,
    )

    // Armored segmented body
    shadedOval(amber, 62f, 88f, 76f, 40f)
    for (rx in listOf(84f, 98f, 112f)) {
        drawPath(
            Path().apply { moveTo(rx, 90f); quadraticTo(rx + 4f, 108f, rx, 126f) },
            color = carapace.copy(alpha = 0.55f),
            style = Stroke(width = 2.0f, cap = StrokeCap.Round),
        )
    }

    // Sculpted dual front pedipalp pincers
    drawPath(Path().apply { moveTo(68f, 102f); quadraticTo(48f, 90f, 42f, 78f) }, amber.darken(0.08f), style = Stroke(8f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(70f, 114f); quadraticTo(46f, 120f, 38f, 126f) }, amber.darken(0.08f), style = Stroke(8f, cap = StrokeCap.Round))
    // Top pincer claw
    shadedPath(
        Path().apply {
            moveTo(44f, 76f)
            cubicTo(30f, 54f, 12f, 64f, 20f, 74f)
            lineTo(32f, 74f)
            lineTo(22f, 82f)
            cubicTo(22f, 94f, 42f, 92f, 46f, 80f)
            close()
        },
        carapace, 56f, 94f,
    )
    // Bottom pincer claw
    shadedPath(
        Path().apply {
            moveTo(40f, 122f)
            cubicTo(24f, 110f, 10f, 124f, 18f, 130f)
            lineTo(30f, 128f)
            lineTo(22f, 138f)
            cubicTo(26f, 148f, 44f, 140f, 44f, 128f)
            close()
        },
        carapace, 112f, 148f,
    )
}

// -----------------------------------------------------------------------------
// REPTILES & AMPHIBIANS (6)
// -----------------------------------------------------------------------------

private fun DrawScope.drawAlligator() {
    val swamp = Color(0xFF63834E)
    val ridge = Color(0xFF476137)
    val belly = Color(0xFFC9D4A6)

    // Sweeping scaled tail
    val tail = Path().apply {
        moveTo(136f, 100f)
        cubicTo(170f, 98f, 192f, 124f, 174f, 140f)
        cubicTo(160f, 150f, 136f, 146f, 128f, 136f)
        cubicTo(148f, 138f, 164f, 130f, 160f, 120f)
        cubicTo(156f, 114f, 144f, 114f, 134f, 114f)
        close()
    }
    shadedPath(tail, swamp, 98f, 150f)

    // Sturdy clawed legs
    taperedLeg(72f, 114f, 64f, 134f, 58f, 154f, 18f, 13f, swamp, isPaw = true)
    taperedLeg(124f, 114f, 120f, 134f, 116f, 154f, 18f, 13f, swamp, isPaw = true)

    // Armored dorsal scutes along back
    for (sx in 66..140 step 14) {
        shadedPath(
            smoothPolygonPath(sx.toFloat() to 86f, (sx + 6f) to 74f, (sx + 13f) to 86f),
            ridge, 74f, 88f,
        )
    }

    // Low muscular torso & pale ribbed underbelly
    shadedOval(swamp, 52f, 82f, 102f, 44f)
    shadedOval(belly, 66f, 110f, 74f, 14f, outlineAlpha = 0f)

    // Broad sculpted alligator snout (strictly eyeless)
    val head = Path().apply {
        moveTo(12f, 96f)
        cubicTo(12f, 84f, 38f, 82f, 54f, 76f)
        cubicTo(68f, 72f, 80f, 82f, 78f, 102f)
        cubicTo(68f, 112f, 30f, 112f, 14f, 104f)
        close()
    }
    shadedPath(head, swamp.lighten(0.05f), 74f, 112f)
    // Nostril bumps at snout tip & subtle toothy grin line
    shadedCircle(swamp.darken(0.15f), 20f, 89f, 3.2f, outlineAlpha = 0f)
    drawPath(
        Path().apply { moveTo(14f, 100f); quadraticTo(40f, 104f, 68f, 98f) },
        color = ridge.darken(0.25f),
        style = Stroke(width = 2.0f, cap = StrokeCap.Round),
    )
    for (tx in listOf(26f, 38f, 50f)) {
        drawPath(smoothPolygonPath(tx to 101f, (tx + 3f) to 107f, (tx + 6f) to 101f), Color(0xFFFFF8E8))
    }
}

private fun DrawScope.drawLizardLike(isKomodo: Boolean) {
    val bodyColor = if (isKomodo) Color(0xFF6B7760) else Color(0xFF729E54)
    val accent = if (isKomodo) Color(0xFF4F5647) else Color(0xFFD7B657)

    // Far legs
    taperedLeg(84f, 112f, 80f, 130f, 78f, 148f, 14f, 10f, bodyColor, isPaw = true, isFarLeg = true)
    taperedLeg(132f, 112f, 134f, 130f, 136f, 148f, 14f, 10f, bodyColor, isPaw = true, isFarLeg = true)

    // Graceful sweeping lizard tail
    val tail = Path().apply {
        moveTo(136f, 96f)
        cubicTo(176f, 92f, 192f, 128f, 168f, 144f)
        cubicTo(156f, 150f, 138f, 148f, 132f, 140f)
        cubicTo(154f, 142f, 170f, 128f, 162f, 114f)
        cubicTo(156f, 108f, 144f, 110f, 134f, 112f)
        close()
    }
    shadedPath(tail, bodyColor, 92f, 150f)

    // Sleek or muscular torso
    shadedOval(bodyColor, 54f, 82f, 98f, if (isKomodo) 42f else 34f)

    // Near legs
    taperedLeg(70f, 110f, 64f, 132f, 58f, 152f, if (isKomodo) 17f else 13f, 11f, bodyColor, isPaw = true)
    taperedLeg(124f, 110f, 124f, 132f, 120f, 152f, if (isKomodo) 17f else 13f, 11f, bodyColor, isPaw = true)

    // Tapered reptile head (strictly eyeless)
    val head = Path().apply {
        moveTo(20f, 94f)
        cubicTo(24f, 78f, 52f, 72f, 72f, 82f)
        cubicTo(78f, 94f, 72f, 108f, 52f, 108f)
        cubicTo(34f, 108f, 20f, 102f, 20f, 94f)
        close()
    }
    shadedPath(head, bodyColor.lighten(0.06f), 74f, 108f)

    // Dappled scales / pebbled hide markings
    for ((sx, sy) in listOf(76f to 92f, 94f to 88f, 112f to 95f, 130f to 90f, 88f to 105f, 108f to 107f, 126f to 104f)) {
        shadedOval(accent.copy(alpha = 0.72f), sx, sy, 8.5f, 6.2f, outlineAlpha = 0f)
    }

    // Forked coral tongue on Komodo Dragon
    if (isKomodo) {
        val coral = Color(0xFFD96D54)
        drawLine(coral, Offset(22f, 99f), Offset(11f, 108f), 2.4f, StrokeCap.Round)
        drawLine(coral, Offset(11f, 108f), Offset(5f, 106f), 2.0f, StrokeCap.Round)
        drawLine(coral, Offset(11f, 108f), Offset(9f, 115f), 2.0f, StrokeCap.Round)
    }
}

private fun DrawScope.drawDinosaur() {
    val sage = Color(0xFF6B9354)
    val belly = Color(0xFFD8DFB4)
    val ridge = Color(0xFFD9A652)

    // Far hind leg
    taperedLeg(122f, 114f, 132f, 134f, 134f, 156f, 24f, 15f, sage, isPaw = true, isFarLeg = true)

    // Sweeping muscular tail
    val tail = Path().apply {
        moveTo(122f, 96f)
        cubicTo(154f, 96f, 174f, 84f, 190f, 76f)
        cubicTo(176f, 106f, 156f, 128f, 122f, 126f)
        close()
    }
    shadedPath(tail, sage, 76f, 128f)

    // Dorsal crest plates along neck & back
    for (i in 0..4) {
        val px = 98f + i * 11f
        val py = 54f + i * 9f
        shadedPath(smoothPolygonPath(px to py, (px + 10f) to (py - 8f), (px + 11f) to (py + 10f)), ridge, py - 8f, py + 10f)
    }

    // Sculpted upright T-Rex torso + neck + belly
    val body = Path().apply {
        moveTo(74f, 64f)
        cubicTo(98f, 52f, 134f, 76f, 140f, 106f)
        cubicTo(142f, 132f, 112f, 144f, 86f, 134f)
        cubicTo(64f, 124f, 60f, 92f, 74f, 64f)
        close()
    }
    shadedPath(body, sage, 54f, 144f)
    shadedOval(belly, 70f, 86f, 34f, 44f, outlineAlpha = 0f)

    // Near muscular hind leg + tiny T-Rex arm
    taperedLeg(98f, 112f, 90f, 134f, 84f, 157f, 26f, 16f, sage, isPaw = true)
    drawPath(
        Path().apply { moveTo(74f, 88f); lineTo(56f, 94f); lineTo(48f, 102f) },
        color = sage.darken(0.08f),
        style = Stroke(width = 7.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Iconic sculpted T-Rex head & jaw (strictly eyeless)
    val head = Path().apply {
        moveTo(42f, 44f)
        cubicTo(42f, 26f, 94f, 24f, 110f, 38f)
        cubicTo(116f, 52f, 104f, 68f, 84f, 68f)
        lineTo(50f, 64f)
        cubicTo(42f, 60f, 40f, 52f, 42f, 44f)
        close()
    }
    shadedPath(head, sage.lighten(0.06f), 26f, 68f)
    drawPath(
        Path().apply { moveTo(44f, 55f); quadraticTo(64f, 60f, 84f, 54f) },
        color = sage.darken(0.45f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Round),
    )
    shadedCircle(sage.darken(0.32f), 50f, 42f, 2.5f, outlineAlpha = 0f)
}

private fun DrawScope.drawFrog() {
    val moss = Color(0xFF6F9A4E)
    val lime = Color(0xFF9AC066)
    val cream = Color(0xFFE7EFC5)

    // Folded muscular hind thigh & webbed back foot
    shadedOval(moss.darken(0.08f), 108f, 102f, 62f, 36f)
    drawPath(
        Path().apply { moveTo(156f, 128f); quadraticTo(140f, 146f, 122f, 156f) },
        color = moss,
        style = Stroke(width = 11f, cap = StrokeCap.Round),
    )
    for (tx in listOf(114f, 126f, 138f)) {
        shadedCircle(lime, tx, 157f, 4.8f)
    }

    // Glossy domed frog body & pale throat sac
    val body = Path().apply {
        moveTo(46f, 98f)
        cubicTo(56f, 62f, 124f, 58f, 156f, 96f)
        cubicTo(164f, 120f, 142f, 142f, 104f, 144f)
        cubicTo(64f, 144f, 40f, 124f, 46f, 98f)
        close()
    }
    shadedPath(body, moss, 60f, 144f, highlightBoost = 0.28f, shadowBoost = 0.22f)
    shadedOval(cream, 48f, 104f, 54f, 32f, outlineAlpha = 0f)

    // Rounded brow ridge silhouette (smooth & strictly eyeless — no eyeballs/dots!)
    shadedOval(lime, 36f, 68f, 68f, 44f, highlightBoost = 0.24f, shadowBoost = 0.14f)

    // Front slender leg with tree-frog toe pads
    drawPath(
        Path().apply { moveTo(68f, 118f); quadraticTo(54f, 134f, 44f, 152f) },
        color = moss.lighten(0.05f),
        style = Stroke(width = 9.5f, cap = StrokeCap.Round),
    )
    for (tx in listOf(32f, 43f, 54f)) {
        drawLine(moss, Offset(44f, 150f), Offset(tx, 158f), 3.6f, StrokeCap.Round)
        shadedCircle(lime, tx, 159f, 4.2f)
    }

    // Gentle wide frog smile & tiny nostrils
    drawPath(
        Path().apply { moveTo(38f, 94f); quadraticTo(58f, 104f, 82f, 98f) },
        color = moss.darken(0.45f).copy(alpha = 0.7f),
        style = Stroke(width = 2.0f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawRattlesnake() {
    val olive = Color(0xFF7B9358)
    val diamond = Color(0xFF5D4632)
    val rattle = Color(0xFFDAB672)

    // Sinuous coiled base rings
    shadedOval(olive.darken(0.10f), 34f, 122f, 132f, 36f)
    shadedOval(olive, 46f, 104f, 104f, 30f)

    // Raised S-curved neck
    val neck = Path().apply {
        moveTo(118f, 116f)
        cubicTo(148f, 108f, 138f, 64f, 96f, 56f)
    }
    drawPath(neck, olive.darken(0.28f), style = Stroke(width = 23f, cap = StrokeCap.Round))
    drawPath(neck, olive, style = Stroke(width = 19f, cap = StrokeCap.Round))

    // Iconic diamondback scale markings along coils
    for ((dx, dy) in listOf(64f to 136f, 96f to 138f, 128f to 134f, 82f to 116f, 114f to 114f, 124f to 84f)) {
        shadedPath(
            smoothPolygonPath(dx to (dy - 6f), (dx + 8f) to dy, dx to (dy + 6f), (dx - 8f) to dy),
            diamond, dy - 6f, dy + 6f, outlineAlpha = 0f,
        )
    }

    // Raised tail with interlocking keratin rattle segments
    drawPath(
        Path().apply { moveTo(148f, 136f); cubicTo(176f, 134f, 174f, 104f, 168f, 86f) },
        color = olive,
        style = Stroke(width = 10f, cap = StrokeCap.Round),
    )
    for (i in 0..3) {
        shadedOval(if (i % 2 == 0) rattle else rattle.darken(0.12f), 161f, 64f + i * 7.5f, 14f - i * 0.6f, 8.5f)
    }

    // Diamond-shaped pit viper head (strictly eyeless) + forked coral tongue
    val head = Path().apply {
        moveTo(56f, 54f)
        cubicTo(64f, 40f, 96f, 38f, 104f, 54f)
        cubicTo(98f, 68f, 68f, 68f, 56f, 54f)
        close()
    }
    shadedPath(head, olive.lighten(0.08f), 40f, 68f)
    val coral = Color(0xFFD86B52)
    drawLine(coral, Offset(57f, 57f), Offset(43f, 62f), 2.2f, StrokeCap.Round)
    drawLine(coral, Offset(43f, 62f), Offset(37f, 59f), 1.8f, StrokeCap.Round)
    drawLine(coral, Offset(43f, 62f), Offset(39f, 68f), 1.8f, StrokeCap.Round)
}

package com.origo.wildecho.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure Jetpack Compose Canvas naturalistic animal artwork.
 * Uses layered Bezier anatomy, volume gradients, and tactile fur/feather/scale textures
 * while deliberately remaining strictly eyeless (no eyes, dots, lines, or sockets).
 */
@Composable
fun AnimalArt(name: String, modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = "$name illustration, eyeless naturalistic vector art" }) {
        val unit = minOf(size.width / 200f, size.height / 180f)
        withTransform({
            translate((size.width - 200f * unit) / 2f, (size.height - 180f * unit) / 2f)
            scale(unit, unit, Offset.Zero)
        }) {
            softGroundShadow(cx = 100f, cy = 162f, rx = 68f, ry = 8.5f, alpha = 0.16f)
            when (name) {
                "Lion" -> drawHeroLion()
                "Elephant" -> drawHeroElephant()
                "Cow" -> drawHeroCow()
                "Owl" -> drawHeroOwl()
                "Tiger" -> drawHeroTiger()
                "Monkey" -> drawHeroMonkey()
                "Dolphin" -> drawHeroDolphin()
                else -> drawExtendedAnimal(name)
            }
        }
    }
}

private fun DrawScope.drawHeroLion() {
    val gold = Color(0xFFE4AA49)
    val maneOuter = Color(0xFF9C542A)
    val maneInner = Color(0xFFC27239)
    val cream = Color(0xFFFFECC5)
    val nose = Color(0xFF563526)

    // Curving tufted tail behind body
    drawPath(
        Path().apply {
            moveTo(132f, 138f)
            cubicTo(176f, 148f, 182f, 102f, 166f, 110f)
        },
        color = gold.darken(0.14f),
        style = Stroke(width = 7.5f, cap = StrokeCap.Round),
    )
    shadedPath(
        Path().apply {
            moveTo(162f, 113f)
            cubicTo(156f, 100f, 174f, 94f, 178f, 108f)
            cubicTo(179f, 116f, 169f, 120f, 162f, 113f)
            close()
        },
        maneOuter, 94f, 120f,
    )

    // Seated body & hind haunches
    shadedOval(gold.darken(0.08f), 62f, 100f, 78f, 60f)
    shadedOval(cream.copy(alpha = 0.72f), 78f, 112f, 44f, 40f, outlineAlpha = 0f)

    // Back paws peeking smoothly
    shadedOval(gold.darken(0.12f), 55f, 142f, 26f, 18f)
    shadedOval(gold.darken(0.12f), 119f, 142f, 26f, 18f)

    // Front muscular legs + sculpted paws
    taperedLeg(80f, 116f, 78f, 136f, 78f, 156f, 20f, 15f, gold, isPaw = true)
    taperedLeg(120f, 116f, 122f, 136f, 122f, 156f, 20f, 15f, gold, isPaw = true)

    // Layered shaggy painterly mane (outer dark locks + inner warm locks)
    for (i in 0 until 16) {
        val angle = i * (Math.PI * 2.0 / 16.0)
        val rx = if (i % 2 == 0) 48f else 44f
        val ry = if (i % 2 == 0) 50f else 45f
        val cx = 100f + rx * cos(angle).toFloat()
        val cy = 78f + ry * sin(angle).toFloat()
        shadedCircle(if (i % 2 == 0) maneOuter else maneInner, cx, cy, 18f, outlineAlpha = 0.08f)
    }
    shadedOval(maneInner, 55f, 34f, 90f, 94f, highlightBoost = 0.16f, shadowBoost = 0.28f)

    // Rounded sculpted lion ears tucked into mane
    shadedCircle(gold.darken(0.05f), 65f, 42f, 15f)
    shadedCircle(gold.darken(0.05f), 135f, 42f, 15f)
    shadedCircle(maneOuter.lighten(0.12f), 65f, 43f, 8.5f, outlineAlpha = 0f)
    shadedCircle(maneOuter.lighten(0.12f), 135f, 43f, 8.5f, outlineAlpha = 0f)

    // Sculpted lion face (completely smooth, serene, strictly eyeless upper face)
    shadedPath(
        Path().apply {
            moveTo(64f, 66f)
            cubicTo(62f, 40f, 138f, 40f, 136f, 66f)
            cubicTo(138f, 96f, 122f, 116f, 100f, 116f)
            cubicTo(78f, 116f, 62f, 96f, 64f, 66f)
            close()
        },
        gold, 42f, 116f, highlightBoost = 0.20f, shadowBoost = 0.16f,
    )

    // Soft muzzle, warm chin, natural nose & whiskers
    shadedOval(cream, 76f, 82f, 48f, 31f, highlightBoost = 0.18f, shadowBoost = 0.12f, outlineAlpha = 0.08f)
    shadedOval(cream.lighten(0.12f), 89f, 104f, 22f, 13f, outlineAlpha = 0f)
    naturalNoseAndMouth(100f, 91f, noseWidth = 17f, noseHeight = 11f, noseColor = nose, showSmile = true)
    drawWhiskers(100f, 97f, spreadX = 16f, length = 22f, color = Color(0xFFFFF8E8).copy(alpha = 0.72f))
}

private fun DrawScope.drawHeroElephant() {
    val slate = Color(0xFF8C9F9A)
    val earInner = Color(0xFFB5B9B3)
    val ivory = Color(0xFFF9F1DC)
    val nail = Color(0xFFDED6C2)

    // Subtle thin tail with tuft
    drawPath(
        Path().apply { moveTo(152f, 108f); quadraticTo(170f, 120f, 165f, 140f) },
        color = slate.darken(0.22f),
        style = Stroke(width = 4f, cap = StrokeCap.Round),
    )
    shadedOval(slate.darken(0.35f), 160f, 136f, 9f, 12f, outlineAlpha = 0f)

    // Far legs (depth-shaded)
    taperedLeg(74f, 118f, 73f, 138f, 72f, 158f, 22f, 18f, slate, footColor = nail, isFarLeg = true)
    taperedLeg(128f, 118f, 129f, 138f, 130f, 158f, 22f, 18f, slate, footColor = nail, isFarLeg = true)

    // Sculpted organic rounded elephant back & torso
    shadedPath(
        Path().apply {
            moveTo(52f, 92f)
            cubicTo(58f, 62f, 136f, 58f, 155f, 92f)
            cubicTo(164f, 116f, 152f, 136f, 132f, 136f)
            lineTo(70f, 136f)
            cubicTo(52f, 136f, 46f, 116f, 52f, 92f)
            close()
        },
        slate, 60f, 136f,
    )

    // Near sturdy legs with toenails
    taperedLeg(60f, 116f, 59f, 138f, 60f, 159f, 25f, 20f, slate, footColor = slate.darken(0.14f))
    taperedLeg(140f, 116f, 141f, 138f, 140f, 159f, 25f, 20f, slate, footColor = slate.darken(0.14f))
    for (fx in listOf(54f, 61f, 134f, 141f)) {
        shadedOval(nail, fx - 2.5f, 156f, 6f, 4.5f, outlineAlpha = 0.15f)
    }

    // Large sculpted African ears
    val leftEar = Path().apply {
        moveTo(64f, 44f)
        cubicTo(24f, 34f, 16f, 84f, 32f, 112f)
        cubicTo(46f, 124f, 64f, 108f, 68f, 88f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(136f, 44f)
        cubicTo(176f, 34f, 184f, 84f, 168f, 112f)
        cubicTo(154f, 124f, 136f, 108f, 132f, 88f)
        close()
    }
    shadedPath(leftEar, slate, 36f, 120f)
    shadedPath(rightEar, slate, 36f, 120f)
    shadedOval(earInner, 30f, 54f, 30f, 48f, outlineAlpha = 0f)
    shadedOval(earInner, 140f, 54f, 30f, 48f, outlineAlpha = 0f)

    // Domed sculpted head (completely smooth & eyeless)
    shadedPath(
        Path().apply {
            moveTo(64f, 64f)
            cubicTo(62f, 24f, 138f, 24f, 136f, 64f)
            cubicTo(138f, 96f, 122f, 114f, 100f, 114f)
            cubicTo(78f, 114f, 62f, 96f, 64f, 64f)
            close()
        },
        slate.lighten(0.05f), 26f, 114f,
    )

    // Curved ivory tusks
    val leftTusk = Path().apply {
        moveTo(78f, 96f)
        quadraticTo(62f, 112f, 56f, 104f)
        quadraticTo(66f, 120f, 84f, 106f)
        close()
    }
    val rightTusk = Path().apply {
        moveTo(122f, 96f)
        quadraticTo(138f, 112f, 144f, 104f)
        quadraticTo(134f, 120f, 116f, 106f)
        close()
    }
    shadedPath(leftTusk, ivory, 96f, 120f)
    shadedPath(rightTusk, ivory, 96f, 120f)

    // Tapered organic curved trunk with subtle skin creases
    val trunk = Path().apply {
        moveTo(88f, 84f)
        cubicTo(88f, 122f, 80f, 152f, 110f, 156f)
        cubicTo(124f, 157f, 130f, 144f, 121f, 139f)
        cubicTo(116f, 136f, 112f, 142f, 108f, 142f)
        cubicTo(100f, 140f, 108f, 116f, 112f, 84f)
        close()
    }
    shadedPath(trunk, slate.lighten(0.04f), 84f, 156f)
    val crease = slate.darken(0.32f).copy(alpha = 0.48f)
    for (wy in listOf(96f, 106f, 116f, 126f)) {
        drawPath(
            Path().apply { moveTo(92f, wy); quadraticTo(99f, wy + 2.5f, 106f, wy) },
            color = crease,
            style = Stroke(width = 1.6f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawHeroCow() {
    val cream = Color(0xFFFFF8EA)
    val spot = Color(0xFF563B2D)
    val horn = Color(0xFFE0BA72)
    val muzzle = Color(0xFFE7A994)

    // Cozy rounded body behind head
    shadedOval(cream, 58f, 94f, 86f, 64f)
    shadedOval(spot, 104f, 104f, 34f, 30f, outlineAlpha = 0f)
    taperedLeg(74f, 124f, 73f, 142f, 73f, 158f, 18f, 13f, cream, footColor = spot)
    taperedLeg(126f, 124f, 127f, 142f, 127f, 158f, 18f, 13f, cream, footColor = spot)

    // Curved natural horns
    val leftHorn = Path().apply {
        moveTo(68f, 44f)
        quadraticTo(54f, 24f, 66f, 14f)
        quadraticTo(72f, 26f, 80f, 38f)
        close()
    }
    val rightHorn = Path().apply {
        moveTo(132f, 44f)
        quadraticTo(146f, 24f, 134f, 14f)
        quadraticTo(128f, 26f, 120f, 38f)
        close()
    }
    shadedPath(leftHorn, horn, 14f, 44f)
    shadedPath(rightHorn, horn, 14f, 44f)

    // Natural drooping cow ears
    val leftEar = Path().apply {
        moveTo(64f, 48f)
        cubicTo(34f, 40f, 22f, 58f, 34f, 69f)
        cubicTo(48f, 74f, 64f, 64f, 66f, 58f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(136f, 48f)
        cubicTo(166f, 40f, 178f, 58f, 166f, 69f)
        cubicTo(152f, 74f, 136f, 64f, 134f, 58f)
        close()
    }
    shadedPath(leftEar, spot, 42f, 72f)
    shadedPath(rightEar, spot, 42f, 72f)
    shadedOval(muzzle.lighten(0.18f), 36f, 54f, 22f, 10f, outlineAlpha = 0f)
    shadedOval(muzzle.lighten(0.18f), 142f, 54f, 22f, 10f, outlineAlpha = 0f)

    // Sculpted head with classic Holstein/chestnut asymmetric patch (strictly eyeless)
    shadedPath(
        Path().apply {
            moveTo(64f, 54f)
            cubicTo(64f, 30f, 136f, 30f, 136f, 54f)
            cubicTo(142f, 86f, 136f, 114f, 100f, 116f)
            cubicTo(64f, 114f, 58f, 86f, 64f, 54f)
            close()
        },
        cream, 32f, 116f,
    )
    // Organic brow patch (placed high on crown/cheek so it never reads as an eye)
    shadedPath(
        Path().apply {
            moveTo(68f, 40f)
            cubicTo(86f, 34f, 100f, 44f, 94f, 62f)
            cubicTo(86f, 74f, 66f, 74f, 62f, 60f)
            close()
        },
        spot, 36f, 74f, outlineAlpha = 0f,
    )

    // Broad soft rosy snout with realistic curved nostrils and gentle smile
    shadedOval(muzzle, 58f, 94f, 84f, 46f, highlightBoost = 0.24f, shadowBoost = 0.16f)
    val nostril = Color(0xFF7B483D)
    drawOval(nostril, Offset(78f, 108f), Size(10f, 7f))
    drawOval(nostril, Offset(112f, 108f), Size(10f, 7f))
    drawPath(
        Path().apply { moveTo(86f, 126f); quadraticTo(100f, 134f, 114f, 126f) },
        color = nostril.copy(alpha = 0.75f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawHeroOwl() {
    val tawny = Color(0xFF8C6B58)
    val wingDark = Color(0xFF6B5041)
    val belly = Color(0xFFEADBC4)
    val disc = Color(0xFFF7EFE0)
    val beak = Color(0xFFE0A43E)
    val branch = Color(0xFF7D5A3E)

    // Cozy twig perch
    drawPath(
        Path().apply { moveTo(42f, 160f); quadraticTo(100f, 155f, 158f, 162f) },
        color = branch,
        style = Stroke(width = 7f, cap = StrokeCap.Round),
    )

    // Tail feathers peeking below perch
    shadedPath(smoothPolygonPath(82f to 144f, 118f to 144f, 112f to 170f, 88f to 170f), wingDark, 144f, 170f)

    // Plump feathered owl body
    shadedOval(tawny, 48f, 42f, 104f, 116f, highlightBoost = 0.18f, shadowBoost = 0.24f)

    // Feathered ear tufts
    val leftTuft = Path().apply { moveTo(54f, 62f); quadraticTo(44f, 24f, 78f, 44f); close() }
    val rightTuft = Path().apply { moveTo(146f, 62f); quadraticTo(156f, 24f, 122f, 44f); close() }
    shadedPath(leftTuft, wingDark, 24f, 62f)
    shadedPath(rightTuft, wingDark, 24f, 62f)

    // Soft cream belly with realistic scalloped owl plumage
    shadedOval(belly, 66f, 84f, 68f, 70f, highlightBoost = 0.16f, shadowBoost = 0.14f, outlineAlpha = 0f)
    drawFeatherScallops(76f, 98f, cols = 4, rows = 4, spacingX = 12f, spacingY = 12f, color = tawny.copy(alpha = 0.55f))

    // Layered folded wings on left and right
    val leftWing = Path().apply {
        moveTo(56f, 72f)
        cubicTo(34f, 88f, 34f, 132f, 58f, 148f)
        cubicTo(68f, 134f, 68f, 98f, 56f, 72f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(144f, 72f)
        cubicTo(166f, 88f, 166f, 132f, 142f, 148f)
        cubicTo(132f, 134f, 132f, 98f, 144f, 72f)
        close()
    }
    shadedPath(leftWing, wingDark, 72f, 148f)
    shadedPath(rightWing, wingDark, 72f, 148f)
    drawFeatherScallops(42f, 96f, cols = 2, rows = 3, spacingX = 10f, spacingY = 13f, color = belly.copy(alpha = 0.45f))
    drawFeatherScallops(138f, 96f, cols = 2, rows = 3, spacingX = 10f, spacingY = 13f, color = belly.copy(alpha = 0.45f))

    // Iconic smooth heart-shaped owl facial disc (completely serene & eyeless)
    val faceDisc = Path().apply {
        moveTo(100f, 54f)
        cubicTo(82f, 38f, 54f, 52f, 60f, 76f)
        cubicTo(64f, 92f, 84f, 96f, 100f, 92f)
        cubicTo(116f, 96f, 136f, 92f, 140f, 76f)
        cubicTo(146f, 52f, 118f, 38f, 100f, 54f)
        close()
    }
    shadedPath(faceDisc, disc, 44f, 96f, highlightBoost = 0.12f, shadowBoost = 0.14f, outlineAlpha = 0.22f)

    // Sculpted glossy amber beak
    shadedPath(
        Path().apply {
            moveTo(93f, 75f)
            quadraticTo(100f, 70f, 107f, 75f)
            quadraticTo(104f, 88f, 100f, 94f)
            quadraticTo(96f, 88f, 93f, 75f)
            close()
        },
        beak, 70f, 94f, highlightBoost = 0.30f, shadowBoost = 0.22f,
    )

    // Curved golden talons gripping the perch
    for (tx in listOf(78f, 84f, 90f, 110f, 116f, 122f)) {
        drawLine(beak.darken(0.18f), Offset(tx, 152f), Offset(tx, 162f), 3.6f, StrokeCap.Round)
    }
}

private fun DrawScope.drawHeroTiger() {
    val orange = Color(0xFFE69138)
    val stripe = Color(0xFF3E291E)
    val cream = Color(0xFFFFF2D9)

    // Striped curved tail
    drawPath(
        Path().apply { moveTo(134f, 136f); cubicTo(176f, 146f, 182f, 98f, 164f, 104f) },
        color = orange.darken(0.10f),
        style = Stroke(width = 8.5f, cap = StrokeCap.Round),
    )
    drawLine(stripe, Offset(158f, 134f), Offset(164f, 126f), 4f, StrokeCap.Round)
    drawLine(stripe, Offset(168f, 119f), Offset(176f, 117f), 4f, StrokeCap.Round)

    // Muscular seated tiger body + cream chest
    shadedOval(orange, 60f, 98f, 82f, 62f)
    shadedOval(cream, 78f, 112f, 44f, 42f, outlineAlpha = 0f)
    taperedLeg(78f, 118f, 76f, 138f, 76f, 157f, 21f, 15f, orange, isPaw = true)
    taperedLeg(122f, 118f, 124f, 138f, 124f, 157f, 21f, 15f, orange, isPaw = true)

    // Rounded tiger ears with characteristic white back spots
    shadedCircle(stripe, 62f, 42f, 17f)
    shadedCircle(stripe, 138f, 42f, 17f)
    shadedCircle(orange.lighten(0.14f), 63f, 44f, 10f, outlineAlpha = 0f)
    shadedCircle(orange.lighten(0.14f), 137f, 44f, 10f, outlineAlpha = 0f)

    // Broad sculpted tiger head with fluffy cheek ruffs (strictly eyeless)
    shadedPath(
        Path().apply {
            moveTo(54f, 68f)
            cubicTo(52f, 30f, 148f, 30f, 146f, 68f)
            cubicTo(154f, 94f, 134f, 118f, 100f, 118f)
            cubicTo(66f, 118f, 46f, 94f, 54f, 68f)
            close()
        },
        orange, 32f, 118f,
    )
    // Cream lower cheeks & chin
    shadedOval(cream, 58f, 84f, 36f, 24f, outlineAlpha = 0f)
    shadedOval(cream, 106f, 84f, 36f, 24f, outlineAlpha = 0f)
    shadedOval(cream, 76f, 88f, 48f, 30f, outlineAlpha = 0.08f)

    // Organic tapered crown & cheek stripes
    val crownStripes = listOf(
        smoothPolygonPath(90f to 35f, 98f to 35f, 95f to 58f),
        smoothPolygonPath(102f to 35f, 110f to 35f, 105f to 58f),
        smoothPolygonPath(53f to 68f, 74f to 73f, 52f to 77f),
        smoothPolygonPath(147f to 68f, 126f to 73f, 148f to 77f),
        smoothPolygonPath(54f to 84f, 72f to 87f, 56f to 92f),
        smoothPolygonPath(146f to 84f, 128f to 87f, 144f to 92f),
        smoothPolygonPath(62f to 124f, 84f to 130f, 60f to 135f),
        smoothPolygonPath(138f to 124f, 116f to 130f, 140f to 135f),
    )
    crownStripes.forEach { drawPath(it, stripe) }

    // Sculpted nose + whiskers
    naturalNoseAndMouth(100f, 95f, noseWidth = 17f, noseHeight = 11f, noseColor = Color(0xFF9C5447), showSmile = true)
    drawWhiskers(100f, 100f, spreadX = 18f, length = 22f, color = Color(0xFF3E291E).copy(alpha = 0.55f))
}

private fun DrawScope.drawHeroMonkey() {
    val fur = Color(0xFF8C5332)
    val face = Color(0xFFF6D6A6)
    val dark = Color(0xFF5D341E)

    // Graceful curling prehensile tail
    drawPath(
        Path().apply {
            moveTo(132f, 142f)
            cubicTo(186f, 152f, 188f, 84f, 160f, 94f)
            cubicTo(148f, 99f, 152f, 114f, 162f, 110f)
        },
        color = fur.darken(0.10f),
        style = Stroke(width = 8.5f, cap = StrokeCap.Round),
    )

    // Cozy seated body & belly
    shadedOval(fur, 64f, 94f, 74f, 66f)
    shadedOval(face, 80f, 108f, 42f, 44f, outlineAlpha = 0f)
    // Arms & feet
    taperedLeg(74f, 106f, 66f, 130f, 72f, 154f, 15f, 11f, fur, isPaw = true)
    taperedLeg(126f, 106f, 134f, 130f, 128f, 154f, 15f, 11f, fur, isPaw = true)

    // Soft rounded ears
    shadedCircle(fur, 48f, 68f, 21f)
    shadedCircle(fur, 152f, 68f, 21f)
    shadedCircle(face.darken(0.08f), 48f, 69f, 12.5f, outlineAlpha = 0f)
    shadedCircle(face.darken(0.08f), 152f, 69f, 12.5f, outlineAlpha = 0f)

    // Head with playful fur tuft
    shadedCircle(fur, 100f, 70f, 46f)
    shadedPath(
        Path().apply {
            moveTo(92f, 26f)
            quadraticTo(100f, 10f, 112f, 26f)
            quadraticTo(104f, 34f, 92f, 26f)
            close()
        },
        fur.lighten(0.08f), 10f, 34f,
    )

    // Heart-arched monkey face mask (strictly smooth & eyeless)
    val mask = Path().apply {
        moveTo(100f, 48f)
        cubicTo(84f, 36f, 62f, 50f, 66f, 74f)
        cubicTo(62f, 98f, 80f, 114f, 100f, 114f)
        cubicTo(120f, 114f, 138f, 98f, 134f, 74f)
        cubicTo(138f, 50f, 116f, 36f, 100f, 48f)
        close()
    }
    shadedPath(mask, face, 40f, 114f, highlightBoost = 0.14f, shadowBoost = 0.14f, outlineAlpha = 0.10f)

    // Subtle nostrils & warm gentle smile
    drawOval(dark.copy(alpha = 0.65f), Offset(93f, 82f), Size(4.5f, 3.2f))
    drawOval(dark.copy(alpha = 0.65f), Offset(102.5f, 82f), Size(4.5f, 3.2f))
    drawPath(
        Path().apply { moveTo(85f, 94f); quadraticTo(100f, 106f, 115f, 94f) },
        color = dark,
        style = Stroke(width = 2.6f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawHeroDolphin() {
    val ocean = Color(0xFF5D9BA7)
    val belly = Color(0xFFE4F0F2)

    // Swept dorsal fin
    val dorsal = Path().apply {
        moveTo(86f, 68f)
        cubicTo(94f, 42f, 116f, 30f, 120f, 36f)
        cubicTo(114f, 52f, 118f, 66f, 124f, 76f)
        close()
    }
    shadedPath(dorsal, ocean.darken(0.08f), 30f, 76f)

    // Far pectoral flipper
    val farFin = Path().apply {
        moveTo(116f, 104f)
        cubicTo(128f, 124f, 136f, 138f, 122f, 136f)
        cubicTo(112f, 132f, 104f, 116f, 104f, 104f)
        close()
    }
    shadedPath(farFin, ocean.darken(0.22f), 104f, 138f)

    // Sleek hydrodynamic dolphin silhouette (strictly eyeless)
    val body = Path().apply {
        moveTo(30f, 108f)
        cubicTo(56f, 60f, 118f, 46f, 158f, 88f)
        cubicTo(170f, 94f, 184f, 98f, 185f, 104f)
        cubicTo(184f, 112f, 166f, 116f, 146f, 112f)
        cubicTo(112f, 128f, 68f, 124f, 36f, 116f)
        // Tail fluke
        cubicTo(22f, 128f, 12f, 138f, 8f, 132f)
        cubicTo(12f, 120f, 18f, 114f, 22f, 110f)
        cubicTo(16f, 100f, 12f, 88f, 16f, 82f)
        cubicTo(24f, 88f, 28f, 98f, 30f, 108f)
        close()
    }
    shadedPath(body, ocean, 52f, 136f, highlightBoost = 0.24f, shadowBoost = 0.22f)

    // Pale pearl underbelly contour
    val underbelly = Path().apply {
        moveTo(52f, 113f)
        cubicTo(86f, 104f, 128f, 98f, 162f, 108f)
        cubicTo(148f, 116f, 104f, 124f, 52f, 113f)
        close()
    }
    drawPath(
        underbelly,
        brush = Brush.linearGradient(listOf(belly, belly.darken(0.10f)), Offset(60f, 100f), Offset(150f, 122f)),
    )

    // Near pectoral flipper
    val nearFin = Path().apply {
        moveTo(96f, 106f)
        cubicTo(100f, 130f, 112f, 148f, 122f, 144f)
        cubicTo(124f, 134f, 118f, 116f, 116f, 106f)
        close()
    }
    shadedPath(nearFin, ocean.lighten(0.05f), 106f, 148f)

    // Gentle dolphin beak smile line
    drawPath(
        Path().apply { moveTo(154f, 104f); quadraticTo(168f, 107f, 182f, 104f) },
        color = ocean.darken(0.45f).copy(alpha = 0.65f),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round),
    )
}

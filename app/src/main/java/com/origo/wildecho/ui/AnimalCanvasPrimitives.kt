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
import androidx.compose.ui.graphics.lerp
import kotlin.math.cos
import kotlin.math.sin

/** Soft light/dark tint helpers for storybook gouache volume shading. */
internal fun Color.lighten(fraction: Float = 0.22f): Color = lerp(this, Color(0xFFFFFCF2), fraction.coerceIn(0f, 1f))
internal fun Color.darken(fraction: Float = 0.24f): Color = lerp(this, Color(0xFF1F1915), fraction.coerceIn(0f, 1f))

/** Grounded elliptical contact shadow beneath paws, hooves, or feet. */
internal fun DrawScope.softGroundShadow(
    cx: Float = 100f,
    cy: Float = 162f,
    rx: Float = 64f,
    ry: Float = 8f,
    alpha: Float = 0.16f,
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = alpha), Color.Black.copy(alpha = alpha * 0.45f), Color.Transparent),
            center = Offset(cx, cy),
            radius = rx,
        ),
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f),
    )
}

/** 3D volume-shaded oval with warm top-left sunlight and soft underside shadow. */
internal fun DrawScope.shadedOval(
    base: Color,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    highlightBoost: Float = 0.22f,
    shadowBoost: Float = 0.22f,
    outlineAlpha: Float = 0.12f,
) {
    val radius = maxOf(w, h) * 0.82f
    val center = Offset(x + w * 0.36f, y + h * 0.28f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(base.lighten(highlightBoost), base, base.darken(shadowBoost)),
            center = center,
            radius = radius.coerceAtLeast(1f),
        ),
        topLeft = Offset(x, y),
        size = Size(w, h),
    )
    if (outlineAlpha > 0f) {
        drawOval(
            color = base.darken(0.45f).copy(alpha = outlineAlpha),
            topLeft = Offset(x, y),
            size = Size(w, h),
            style = Stroke(width = 1.2f),
        )
    }
}

/** 3D volume-shaded circle with top-left specular warmth. */
internal fun DrawScope.shadedCircle(
    base: Color,
    cx: Float,
    cy: Float,
    r: Float,
    highlightBoost: Float = 0.22f,
    shadowBoost: Float = 0.22f,
    outlineAlpha: Float = 0.10f,
) = shadedOval(base, cx - r, cy - r, r * 2f, r * 2f, highlightBoost, shadowBoost, outlineAlpha)

/** Linear-gradient shaded Bezier path with optional subtle painterly rim outline. */
internal fun DrawScope.shadedPath(
    path: Path,
    base: Color,
    topY: Float,
    bottomY: Float,
    highlightBoost: Float = 0.20f,
    shadowBoost: Float = 0.24f,
    outlineAlpha: Float = 0.14f,
) {
    val endY = if (bottomY <= topY) topY + 40f else bottomY
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(base.lighten(highlightBoost), base, base.darken(shadowBoost)),
            start = Offset(60f, topY),
            end = Offset(120f, endY),
        ),
    )
    if (outlineAlpha > 0f) {
        drawPath(
            path = path,
            color = base.darken(0.48f).copy(alpha = outlineAlpha),
            style = Stroke(width = 1.2f, join = StrokeJoin.Round, cap = StrokeCap.Round),
        )
    }
}

/** Smoothly curved polygon helper for ears, fins, horns, crests, and beaks. */
internal fun smoothPolygonPath(vararg points: Pair<Float, Float>): Path = Path().apply {
    moveTo(points[0].first, points[0].second)
    for (i in 1 until points.size) {
        lineTo(points[i].first, points[i].second)
    }
    close()
}

/**
 * Tapered anatomical animal leg with subtle bend, knee joint, depth shading for far legs,
 * and either a realistic hoof or soft rounded paw with subtle toe lines.
 */
internal fun DrawScope.taperedLeg(
    xTop: Float,
    yTop: Float,
    xMid: Float,
    yMid: Float,
    xBot: Float,
    yBot: Float,
    wTop: Float,
    wBot: Float,
    baseColor: Color,
    footColor: Color? = null,
    isPaw: Boolean = false,
    isFarLeg: Boolean = false,
) {
    val legColor = if (isFarLeg) baseColor.darken(0.18f) else baseColor
    val halfTop = wTop * 0.5f
    val halfMid = (wTop * 0.32f + wBot * 0.26f)
    val halfBot = wBot * 0.5f

    val path = Path().apply {
        moveTo(xTop - halfTop, yTop)
        quadraticTo(xMid - halfMid, yMid, xBot - halfBot, yBot)
        lineTo(xBot + halfBot, yBot)
        quadraticTo(xMid + halfMid, yMid, xTop + halfTop, yTop)
        close()
    }
    shadedPath(path, legColor, topY = yTop, bottomY = yBot, highlightBoost = 0.14f, shadowBoost = 0.24f)

    if (isPaw) {
        val pawW = wBot * 1.45f
        val pawH = wBot * 0.72f
        val pawX = xBot - pawW * 0.58f
        val pawY = yBot - pawH * 0.55f
        shadedOval(legColor.lighten(0.06f), pawX, pawY, pawW, pawH, outlineAlpha = 0.16f)
        val toeColor = legColor.darken(0.38f).copy(alpha = 0.55f)
        drawLine(toeColor, Offset(pawX + pawW * 0.30f, pawY + pawH * 0.45f), Offset(pawX + pawW * 0.28f, pawY + pawH * 0.88f), 1.3f, StrokeCap.Round)
        drawLine(toeColor, Offset(pawX + pawW * 0.54f, pawY + pawH * 0.45f), Offset(pawX + pawW * 0.54f, pawY + pawH * 0.90f), 1.3f, StrokeCap.Round)
    } else {
        val hoof = footColor ?: Color(0xFF3E342E)
        val hw = wBot * 1.18f
        val hh = wBot * 0.65f
        shadedPath(
            Path().apply {
                moveTo(xBot - hw * 0.52f, yBot - hh * 0.2f)
                lineTo(xBot + hw * 0.48f, yBot - hh * 0.2f)
                lineTo(xBot + hw * 0.56f, yBot + hh * 0.65f)
                lineTo(xBot - hw * 0.62f, yBot + hh * 0.65f)
                close()
            },
            if (isFarLeg) hoof.darken(0.16f) else hoof,
            topY = yBot - hh,
            bottomY = yBot + hh,
            highlightBoost = 0.15f,
            shadowBoost = 0.25f,
        )
    }
}

/** Realistic nose + soft philtrum mouth curve (eyeless-friendly focal anchor). */
internal fun DrawScope.naturalNoseAndMouth(
    cx: Float,
    cy: Float,
    noseWidth: Float = 13f,
    noseHeight: Float = 8.5f,
    noseColor: Color = Color(0xFF47332A),
    showSmile: Boolean = true,
) {
    val nw = noseWidth / 2f
    val nosePath = Path().apply {
        moveTo(cx - nw, cy - noseHeight * 0.25f)
        quadraticTo(cx, cy - noseHeight * 0.65f, cx + nw, cy - noseHeight * 0.25f)
        quadraticTo(cx + nw * 0.65f, cy + noseHeight * 0.45f, cx, cy + noseHeight * 0.65f)
        quadraticTo(cx - nw * 0.65f, cy + noseHeight * 0.45f, cx - nw, cy - noseHeight * 0.25f)
        close()
    }
    shadedPath(nosePath, noseColor, cy - noseHeight, cy + noseHeight, highlightBoost = 0.30f, shadowBoost = 0.20f, outlineAlpha = 0f)
    // Subtle nose highlight
    drawOval(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(cx - nw * 0.55f, cy - noseHeight * 0.38f),
        size = Size(nw * 0.75f, noseHeight * 0.28f),
    )
    if (showSmile) {
        val mouthStroke = Stroke(width = 1.8f, cap = StrokeCap.Round)
        drawLine(noseColor.darken(0.2f), Offset(cx, cy + noseHeight * 0.6f), Offset(cx, cy + noseHeight * 1.15f), 1.6f, StrokeCap.Round)
        drawPath(
            Path().apply {
                moveTo(cx - noseWidth * 0.62f, cy + noseHeight * 1.05f)
                quadraticTo(cx - noseWidth * 0.28f, cy + noseHeight * 1.55f, cx, cy + noseHeight * 1.15f)
                quadraticTo(cx + noseWidth * 0.28f, cy + noseHeight * 1.55f, cx + noseWidth * 0.62f, cy + noseHeight * 1.05f)
            },
            color = noseColor.darken(0.2f),
            style = mouthStroke,
        )
    }
}

/** Delicate symmetrical whiskers for cats, lions, tigers, otters, rats, rabbits. */
internal fun DrawScope.drawWhiskers(
    cx: Float,
    cy: Float,
    spreadX: Float = 16f,
    length: Float = 20f,
    color: Color = Color(0xFF4B3D35).copy(alpha = 0.45f),
) {
    val angles = listOf(-0.18f, 0.04f, 0.24f)
    for (side in listOf(-1f, 1f)) {
        angles.forEachIndexed { idx, slope ->
            val sx = cx + side * spreadX
            val sy = cy + (idx - 1) * 3.5f
            val ex = sx + side * length
            val ey = sy + slope * length
            drawPath(
                Path().apply {
                    moveTo(sx, sy)
                    quadraticTo((sx + ex) * 0.5f, sy - 1.5f, ex, ey)
                },
                color = color,
                style = Stroke(width = 1.1f, cap = StrokeCap.Round),
            )
        }
    }
}

/** Soft scalloped feather rows for birds and owls. */
internal fun DrawScope.drawFeatherScallops(
    startX: Float,
    startY: Float,
    cols: Int,
    rows: Int,
    spacingX: Float,
    spacingY: Float,
    color: Color,
) {
    val stroke = Stroke(width = 1.6f, cap = StrokeCap.Round)
    for (r in 0 until rows) {
        val offset = if (r % 2 == 1) spacingX * 0.45f else 0f
        for (c in 0 until cols) {
            val x = startX + c * spacingX + offset
            val y = startY + r * spacingY
            drawPath(
                Path().apply {
                    moveTo(x, y)
                    quadraticTo(x + spacingX * 0.4f, y + spacingY * 0.65f, x + spacingX * 0.8f, y)
                },
                color = color,
                style = stroke,
            )
        }
    }
}

/** Organic tapered fur-coat texture ticks along a body region. */
internal fun DrawScope.drawFurStrokes(
    points: List<Pair<Float, Float>>,
    color: Color,
    length: Float = 7f,
    angleRad: Float = 0.5f,
) {
    val dx = cos(angleRad) * length
    val dy = sin(angleRad) * length
    points.forEach { (x, y) ->
        drawLine(color, Offset(x, y), Offset(x + dx, y + dy), strokeWidth = 1.5f, cap = StrokeCap.Round)
    }
}

/** Translucent veined insect wing with delicate glass highlight. */
internal fun DrawScope.drawVeinedWing(
    path: Path,
    tint: Color,
    veinColor: Color,
    origin: Offset,
    tips: List<Offset>,
) {
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.72f), tint.copy(alpha = 0.58f), tint.darken(0.15f).copy(alpha = 0.45f)),
            center = origin,
            radius = 75f,
        ),
    )
    drawPath(path, color = veinColor.copy(alpha = 0.65f), style = Stroke(width = 1.4f, join = StrokeJoin.Round))
    tips.forEach { tip ->
        drawPath(
            Path().apply {
                moveTo(origin.x, origin.y)
                quadraticTo((origin.x + tip.x) * 0.5f, (origin.y + tip.y) * 0.46f, tip.x, tip.y)
            },
            color = veinColor.copy(alpha = 0.48f),
            style = Stroke(width = 1.1f, cap = StrokeCap.Round),
        )
    }
}

/** Realistic leopard rosette cluster (dark broken ring with warm amber center). */
internal fun DrawScope.drawRosettes(
    centers: List<Pair<Float, Float>>,
    ringColor: Color,
    coreColor: Color,
) {
    centers.forEach { (cx, cy) ->
        drawOval(coreColor, Offset(cx - 4.2f, cy - 3.4f), Size(8.4f, 6.8f))
        drawArc(
            color = ringColor,
            startAngle = 18f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - 5.2f, cy - 4.4f),
            size = Size(10.4f, 8.8f),
            style = Stroke(width = 2.0f, cap = StrokeCap.Round),
        )
        drawArc(
            color = ringColor,
            startAngle = 195f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - 5.2f, cy - 4.4f),
            size = Size(10.4f, 8.8f),
            style = Stroke(width = 2.0f, cap = StrokeCap.Round),
        )
    }
}

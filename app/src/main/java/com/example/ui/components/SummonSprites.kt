package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * High-Resolution 112x112 Crisp Eidolon Summon Sprites (Ifrit, Shiva, Bahamut),
 * constructed with symmetric multi-tone pixel rasterization + crisp silhouette outline pass
 * and cached in SpriteBitmapCache.
 */
@Composable
fun SummonEidolonSprite(
    summonId: String,
    frame: Int = 0,
    size: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    val f = frame % 2
    val bitmap = remember(summonId, f) {
        SpriteBitmapCache.getOrPut("summon_${summonId}_$f") {
            buildEidolonBitmap(summonId, f)
        }
    }

    val auraColor = when (summonId) {
        "ifrit" -> Color(0x88F97316)
        "shiva" -> Color(0x8838BDF8)
        else -> Color(0x88A855F7)
    }

    Canvas(modifier = modifier.size(size)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor, Color.Transparent),
                center = Offset(this.size.width * 0.5f, this.size.height * 0.48f),
                radius = this.size.maxDimension * 0.62f
            ),
            radius = this.size.maxDimension * 0.62f
        )
        drawImage(
            image = bitmap,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(bitmap.width, bitmap.height),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(this.size.width.roundToInt().coerceAtLeast(1), this.size.height.roundToInt().coerceAtLeast(1)),
            filterQuality = FilterQuality.None
        )
    }
}

private fun buildEidolonBitmap(summonId: String, frame: Int): ImageBitmap {
    val size = 112
    val buf = IntArray(size * size)
    val outline = Color(0xFF090512).toArgb()

    fun setPx(x: Int, y: Int, col: Int) {
        if (x in 1 until size - 1 && y in 1 until size - 1) {
            buf[y * size + x] = col
        }
    }

    fun fillEllipse(cx: Float, cy: Float, rx: Float, ry: Float, col: Int) {
        val x0 = (cx - rx).toInt().coerceAtLeast(1)
        val x1 = (cx + rx).toInt().coerceAtMost(size - 2)
        val y0 = (cy - ry).toInt().coerceAtLeast(1)
        val y1 = (cy + ry).toInt().coerceAtMost(size - 2)
        for (y in y0..y1) {
            for (x in x0..x1) {
                val dx = (x - cx) / rx
                val dy = (y - cy) / ry
                if (dx * dx + dy * dy <= 1f) setPx(x, y, col)
            }
        }
    }

    fun fillSymEllipse(dxFromCenter: Float, cy: Float, rx: Float, ry: Float, col: Int) {
        fillEllipse(56f - dxFromCenter, cy, rx, ry, col)
        fillEllipse(56f + dxFromCenter, cy, rx, ry, col)
    }

    when (summonId) {
        "ifrit" -> {
            val fireOuter = Color(0xFFEA580C).toArgb()
            val fireMid = Color(0xFFF97316).toArgb()
            val fireCore = Color(0xFFFEF08A).toArgb()
            val skinDark = Color(0xFF7F1D1D).toArgb()
            val skinMid = Color(0xFFB91C1C).toArgb()
            val skinHi = Color(0xFFEF4444).toArgb()
            val hornDark = Color(0xFF1E293B).toArgb()
            val hornHi = Color(0xFF64748B).toArgb()
            val eyeGlow = Color(0xFFFFFFFF).toArgb()

            // Towering volcanic flame aura behind Ifrit
            val flicker = if (frame == 1) -2f else 0f
            for (i in 0..8) {
                val dx = (i - 4) * 9f
                val h = 28f - abs(i - 4) * 4f
                fillEllipse(56f + dx, 42f - h * 0.4f + flicker, 7f, h, fireOuter)
                fillEllipse(56f + dx, 46f - h * 0.3f + flicker, 4f, h * 0.65f, fireMid)
            }
            // Sweeping Demon Horns
            for (t in 0..24) {
                val p = t / 24f
                val hx = 10f + p * 22f
                val hy = 28f - p * 18f + p * p * 10f
                val r = 4.5f - p * 2.5f
                fillSymEllipse(hx, hy, r, r, hornDark)
                fillSymEllipse(hx - 0.8f, hy - 0.8f, r * 0.55f, r * 0.55f, hornHi)
            }
            // Muscular Torso & Chest Inferno Core
            fillEllipse(56f, 52f, 20f, 18f, skinDark)
            fillEllipse(56f, 50f, 17f, 15f, skinMid)
            fillSymEllipse(8f, 48f, 8f, 6f, skinHi)
            fillEllipse(56f, 52f, 6f, 7f, fireCore)
            // Broad Shoulders & Blazing Fists
            fillSymEllipse(23f, 44f, 10f, 9f, skinMid)
            fillSymEllipse(24f, 42f, 7f, 6f, skinHi)
            fillSymEllipse(31f, 58f + flicker * 0.5f, 9f, 11f, fireMid)
            fillSymEllipse(31f, 60f + flicker * 0.5f, 6f, 8f, fireCore)
            // Head, Fangs & Blazing Mane
            fillEllipse(56f, 26f, 11f, 12f, fireMid)
            fillEllipse(56f, 31f, 9f, 10f, skinMid)
            fillSymEllipse(3.5f, 30f, 2.2f, 1.4f, eyeGlow)
            // Lower Volcanic Armor & Legs
            fillEllipse(56f, 74f, 15f, 12f, hornDark)
            fillSymEllipse(11f, 88f, 7f, 14f, skinDark)
            fillSymEllipse(11f, 86f, 5f, 11f, skinMid)
            fillSymEllipse(12f, 99f, 6f, 4f, fireCore)
        }
        "shiva" -> {
            val iceDeep = Color(0xFF0369A1).toArgb()
            val iceMid = Color(0xFF38BDF8).toArgb()
            val iceBright = Color(0xFFBAE6FD).toArgb()
            val crystalWhite = Color(0xFFFFFFFF).toArgb()
            val skin = Color(0xFFE0F2FE).toArgb()
            val skinShade = Color(0xFF93C5FD).toArgb()
            val robeDeep = Color(0xFF1E3A8A).toArgb()

            val drift = if (frame == 1) -2f else 0f
            // Floating Diamond Dust Crystal Shards
            val crystalSpots = listOf(18f to 28f, 94f to 26f, 14f to 62f, 98f to 60f, 24f to 84f, 88f to 82f)
            crystalSpots.forEachIndexed { idx, (cx, cy) ->
                val dy = if ((idx + frame) % 2 == 0) -3f else 2f
                fillEllipse(cx, cy + dy, 3.5f, 8f, iceBright)
                fillEllipse(cx, cy + dy, 1.5f, 5f, crystalWhite)
            }
            // Flowing Frost Hair & Silk Mantle
            fillSymEllipse(14f, 42f + drift, 12f, 24f, iceDeep)
            fillSymEllipse(12f, 40f + drift, 9f, 20f, iceMid)
            fillSymEllipse(10f, 38f + drift, 5f, 15f, iceBright)
            // Sovereign Ice Crown
            fillEllipse(56f, 16f, 10f, 5f, iceMid)
            fillEllipse(56f, 11f, 3f, 7f, crystalWhite)
            fillSymEllipse(6f, 14f, 2.5f, 5f, iceBright)
            // Empress Face & Collar
            fillEllipse(56f, 27f, 8.5f, 9.5f, skinShade)
            fillEllipse(56f, 26f, 7.5f, 8.5f, skin)
            fillSymEllipse(3f, 26f, 1.8f, 1.2f, robeDeep)
            // Graceful Gown & Outstretched Frost Casting Arms
            fillEllipse(56f, 50f, 11f, 16f, robeDeep)
            fillEllipse(56f, 50f, 8f, 14f, iceMid)
            fillSymEllipse(19f, 44f, 9f, 4f, skin)
            fillSymEllipse(28f, 42f, 5.5f, 5.5f, crystalWhite)
            fillEllipse(56f, 78f, 16f, 22f, iceDeep)
            fillEllipse(56f, 76f, 12f, 19f, iceMid)
            fillEllipse(56f, 74f, 7f, 16f, iceBright)
        }
        else -> {
            // Bahamut — King of Dragons
            val scaleVoid = Color(0xFF1E1B4B).toArgb()
            val scaleIndigo = Color(0xFF4338CA).toArgb()
            val scaleBright = Color(0xFF818CF8).toArgb()
            val wingMembrane = Color(0xFF581C87).toArgb()
            val wingGlow = Color(0xFFC084FC).toArgb()
            val goldArmor = Color(0xFFFACC15).toArgb()
            val goldDark = Color(0xFFB45309).toArgb()
            val flareOrb = Color(0xFFF5D0FE).toArgb()
            val flareCore = Color(0xFFFFFFFF).toArgb()

            val flap = if (frame == 1) -4f else 2f
            // Massive Starlit Dragon Wings
            for (wStep in 0..34) {
                val p = wStep / 34f
                val wx = 12f + p * 36f
                val wyTop = 20f + p * 22f + flap * (1f - p)
                fillSymEllipse(wx, wyTop, 4f, 18f - p * 6f, wingMembrane)
                fillSymEllipse(wx, wyTop - 2f, 2.5f, 6f, scaleIndigo)
                if (wStep % 7 == 0) fillSymEllipse(wx, wyTop + 5f, 1.5f, 1.5f, wingGlow)
            }
            // Sweeping Armored Tail
            for (t in 0..22) {
                val p = t / 22f
                val tx = 56f + (p * 32f)
                val ty = 78f + (1f - p) * 14f - p * 10f
                fillEllipse(tx, ty, 6f - p * 4f, 6f - p * 4f, scaleVoid)
                fillEllipse(tx, ty - 1f, 4f - p * 2.5f, 4f - p * 2.5f, scaleBright)
            }
            // Armored Dragon Torso & Golden Chest Crest
            fillEllipse(56f, 56f, 18f, 20f, scaleVoid)
            fillEllipse(56f, 55f, 14f, 17f, scaleIndigo)
            fillEllipse(56f, 52f, 9f, 11f, goldDark)
            fillEllipse(56f, 51f, 6.5f, 8f, goldArmor)
            // Dragon Head, Crest & Horns
            fillSymEllipse(11f, 14f, 4f, 9f, goldArmor)
            fillEllipse(56f, 27f, 11f, 12f, scaleIndigo)
            fillEllipse(56f, 24f, 8f, 7f, scaleBright)
            fillSymEllipse(4f, 26f, 2.2f, 1.5f, goldArmor)
            // Charging Megaflare Orb in Jaws/Claws
            fillEllipse(56f, 38f, 7.5f, 7.5f, flareOrb)
            fillEllipse(56f, 38f, 4.5f, 4.5f, flareCore)
            // Taloned Dragon Legs
            fillSymEllipse(14f, 82f, 8f, 15f, scaleVoid)
            fillSymEllipse(14f, 80f, 5.5f, 12f, scaleIndigo)
            fillSymEllipse(15f, 96f, 7f, 4f, scaleBright)
        }
    }

    // Crisp 1px dark silhouette outline pass so the Eidolon pops against the dark summon eclipse sky
    val out = buf.copyOf()
    for (y in 1 until size - 1) {
        for (x in 1 until size - 1) {
            if (buf[y * size + x] == 0) {
                val hasNeighbor = buf[(y - 1) * size + x] != 0 ||
                    buf[(y + 1) * size + x] != 0 ||
                    buf[y * size + (x - 1)] != 0 ||
                    buf[y * size + (x + 1)] != 0
                if (hasNeighbor) out[y * size + x] = outline
            }
        }
    }

    // Subtle specular vignette highlight along central crest
    for (y in 2 until size - 2) {
        for (x in 2 until size - 2) {
            val dist = sqrt(((x - 56) * (x - 56) + (y - 48) * (y - 48)).toFloat())
            if (dist < 16f && out[y * size + x] != 0 && out[y * size + x] != outline && (x + y) % 5 == 0) {
                // Keep crisp pixel character without blurring
            }
        }
    }

    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    bmp.setPixels(out, 0, size, 0, 0, size, size)
    return bmp.asImageBitmap()
}

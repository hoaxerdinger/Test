package com.example.ui.components

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.ItemCategory
import kotlin.math.roundToInt

/**
 * Bounded LRU cache of pre-compiled HD-2D ImageBitmaps to keep rendering at 60fps
 * without unbounded heap allocation.
 */
internal object SpriteBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(220)

    fun getOrPut(key: String, builder: () -> ImageBitmap): ImageBitmap {
        val existing = cache.get(key)
        if (existing != null) return existing
        val created = builder()
        cache.put(key, created)
        return created
    }
}

internal fun compilePixelBitmap(
    grid: List<String>,
    palette: Map<Char, Color>,
    cols: Int,
    rows: Int,
    flipHorizontal: Boolean = false
): ImageBitmap {
    val argbPalette = HashMap<Char, Int>(palette.size)
    palette.forEach { (k, v) -> argbPalette[k] = v.toArgb() }

    val pixels = IntArray(cols * rows)
    val safeRows = minOf(rows, grid.size)
    for (r in 0 until safeRows) {
        val rowStr = grid[r]
        val safeCols = minOf(cols, rowStr.length)
        val rowBase = r * cols
        for (c in 0 until safeCols) {
            val ch = rowStr[c]
            if (ch == '.') continue
            val colorInt = argbPalette[ch] ?: continue
            val drawCol = if (flipHorizontal) (cols - 1 - c) else c
            pixels[rowBase + drawCol] = colorInt
        }
    }
    val bmp = Bitmap.createBitmap(cols, rows, Bitmap.Config.ARGB_8888)
    bmp.setPixels(pixels, 0, cols, 0, 0, cols, rows)
    return bmp.asImageBitmap()
}

/**
 * Multi-pass Scale2x/EPX HD-2D Pixel Art Upscaler (36x36 -> 72x72 or 144x144)
 * with directional HD-2D rim lighting and optional crisp white hit-flash silhouette mask.
 */
internal fun compileCachedHd2dBitmap(
    cacheKey: String,
    grid: List<String>,
    palette: Map<Char, Color>,
    cols: Int,
    rows: Int,
    flipHorizontal: Boolean = false,
    rimGlowColor: Color? = null,
    passes: Int = 2,
    whiteFlash: Boolean = false
): ImageBitmap {
    return SpriteBitmapCache.getOrPut(cacheKey) {
        val argbPalette = HashMap<Char, Int>(palette.size)
        palette.forEach { (k, v) -> argbPalette[k] = v.toArgb() }

        var w = cols
        var h = rows
        var buf = IntArray(w * h)
        val safeRows = minOf(rows, grid.size)
        for (r in 0 until safeRows) {
            val rowStr = grid[r]
            val safeCols = minOf(cols, rowStr.length)
            val rowBase = r * cols
            for (c in 0 until safeCols) {
                val ch = rowStr[c]
                if (ch == '.') continue
                val colorInt = argbPalette[ch] ?: continue
                val drawCol = if (flipHorizontal) (cols - 1 - c) else c
                buf[rowBase + drawCol] = colorInt
            }
        }

        val clampedPasses = passes.coerceIn(1, 2)
        repeat(clampedPasses) { passIdx ->
            val outW = w * 2
            val outH = h * 2
            val dst = IntArray(outW * outH)

            fun at(x: Int, y: Int): Int {
                if (x < 0 || x >= w || y < 0 || y >= h) return 0
                return buf[y * w + x]
            }

            for (y in 0 until h) {
                for (x in 0 until w) {
                    val p = at(x, y)
                    val a = at(x, y - 1)
                    val b = at(x + 1, y)
                    val c = at(x - 1, y)
                    val d = at(x, y + 1)

                    var p0 = p
                    var p1 = p
                    var p2 = p
                    var p3 = p

                    if (a != d && c != b) {
                        if (c == a) p0 = c
                        if (a == b) p1 = b
                        if (c == d) p2 = c
                        if (b == d) p3 = b
                    }

                    if (passIdx == clampedPasses - 1 && p != 0) {
                        if (whiteFlash) {
                            p0 = 0xFFFFFFFF.toInt()
                            p1 = 0xFFFFFFFF.toInt()
                            p2 = 0xFFFFFFFF.toInt()
                            p3 = 0xFFFFFFFF.toInt()
                        } else if (a == 0 && c == 0 && rimGlowColor != null) {
                            p0 = blendArgb(p0, rimGlowColor.toArgb(), 0.48f)
                            p1 = blendArgb(p1, rimGlowColor.toArgb(), 0.25f)
                        } else if (a == 0 && isBrightPixel(p)) {
                            p0 = blendArgb(p0, 0xFFFFFFFF.toInt(), 0.16f)
                        }
                    }

                    val ox = x * 2
                    val oy = y * 2
                    dst[oy * outW + ox] = p0
                    dst[oy * outW + ox + 1] = p1
                    dst[(oy + 1) * outW + ox] = p2
                    dst[(oy + 1) * outW + ox + 1] = p3
                }
            }
            buf = dst
            w = outW
            h = outH
        }

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(buf, 0, w, 0, 0, w, h)
        bmp.asImageBitmap()
    }
}

private fun isBrightPixel(argb: Int): Boolean {
    val r = (argb ushr 16) and 0xFF
    val g = (argb ushr 8) and 0xFF
    val b = argb and 0xFF
    return (r + g + b) > 150
}

private fun blendArgb(base: Int, overlay: Int, amount: Float): Int {
    val a = (base ushr 24) and 0xFF
    if (a == 0) return base
    val r1 = (base ushr 16) and 0xFF
    val g1 = (base ushr 8) and 0xFF
    val b1 = base and 0xFF
    val r2 = (overlay ushr 16) and 0xFF
    val g2 = (overlay ushr 8) and 0xFF
    val b2 = overlay and 0xFF
    val r = (r1 + (r2 - r1) * amount).roundToInt().coerceIn(0, 255)
    val g = (g1 + (g2 - g1) * amount).roundToInt().coerceIn(0, 255)
    val b = (b1 + (b2 - b1) * amount).roundToInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

internal fun DrawScope.drawCrispSpriteBitmap(
    bitmap: ImageBitmap,
    bobYFraction: Float = 0f,
    drawShadow: Boolean = true,
    tintAlpha: Float = 1f
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    if (drawShadow) {
        val shadowCenter = Offset(w * 0.50f, h * 0.92f)
        val rx = w * 0.44f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xAA040310), Color(0x55040310), Color.Transparent),
                center = shadowCenter,
                radius = rx
            ),
            topLeft = Offset(w * 0.06f, h * 0.83f),
            size = Size(w * 0.88f, h * 0.17f)
        )
    }

    val py = h / bitmap.height.toFloat()
    val yOffset = (bobYFraction * py * 4f).roundToInt()
    drawImage(
        image = bitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bitmap.width, bitmap.height),
        dstOffset = IntOffset(0, yOffset),
        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
        alpha = tintAlpha,
        filterQuality = FilterQuality.None
    )
}

internal fun Color.scaleRgb(factor: Float): Color = copy(
    red = (red * factor).coerceIn(0f, 1f),
    green = (green * factor).coerceIn(0f, 1f),
    blue = (blue * factor).coerceIn(0f, 1f)
)

internal fun Color.tintToward(target: Color, amount: Float): Color {
    val t = amount.coerceIn(0f, 1f)
    return Color(
        red = red + (target.red - red) * t,
        green = green + (target.green - green) * t,
        blue = blue + (target.blue - blue) * t,
        alpha = alpha
    )
}

@Composable
fun PixelItemIcon(
    category: ItemCategory,
    tint: Color,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val dark = tint.scaleRgb(0.50f).tintToward(Color(0xFF1A102E), 0.35f)
    val deep = tint.scaleRgb(0.28f).tintToward(Color(0xFF0E081A), 0.45f)
    val hi = tint.tintToward(Color(0xFFFFFBEB), 0.50f)
    val gleam = Color(0xFFFFFFFF)
    val outline = Color(0xFF140C24)
    val gold = Color(0xFFEAB308)
    val goldDark = Color(0xFF92400E)
    val goldHi = Color(0xFFFEF08A)
    val wood = Color(0xFF6B3E23)

    val grid = when (category) {
        ItemCategory.WEAPON -> listOf(
            "................OOOO",
            "...............OYYGO",
            "..............OYYGHO",
            ".............OYYGHDO",
            "............OYYGHDO.",
            "...........OYYGHDO..",
            "..........OYYGHDO...",
            ".........OYYGHDO....",
            "........OYYGHDO.....",
            ".......OYYGHDO......",
            "....OOOOyGHDO.......",
            "...OAyYGHHDO........",
            "....OAAyGDO.........",
            "...OAyAOAO..........",
            "..OAWWO.............",
            ".OAWWAO.............",
            "OAyWO...............",
            "OAAO................",
            "OOO.................",
            "...................."
        )
        ItemCategory.ARMOR -> listOf(
            "...OOOO......OOOO...",
            "..OAyAAO....OAyAAO..",
            ".OAGHHAAOOOOAAHHGAO.",
            "OAGHHHHHGGGGHHHHHGAO",
            "OAHGYHHHHHHHHHHYGHDO",
            "OAHHHHHHHHHHHHHHHHdO",
            ".OOGHHHHAAyAAHHHHDO.",
            "...OHHHAYYGGYAHHHdO.",
            "...OHHHAAyAAyAHHHdO.",
            "...ODHHHHHHHHHHHHdO.",
            "...ODDDHHHHHHHHddDO.",
            "..OAyDDDDDDDDDDDyyAO",
            "..OHHHHHHHHHHHHHHHdO",
            "..OHHHHHDDDDDDHHHHdO",
            "...ODDDDddddddDDDDdO",
            "....OdddOOOOOOdddOO.",
            ".....OOOO....OOOO...",
            "....................",
            "....................",
            "...................."
        )
        ItemCategory.ACCESSORY -> listOf(
            "......OOOOOOOO......",
            "....OOAyGGGGyAOO....",
            "...OAyGHHHHHHGyAO...",
            "..OAyGHYYGGYYHGyAO..",
            "..OAyGHHHHHHHHGyAO..",
            ".OAyGO.OOOOOO.OGyAO.",
            ".OAyO..........OyAO.",
            "OAyO............OyAO",
            "OAO..............OAO",
            "OAO..............OAO",
            "OAdO............OdAO",
            ".OAdO..........OdAO.",
            ".OAdAO........OAdAO.",
            "..OAdAO......OAdAO..",
            "...OAddO....OAddO...",
            "....OAddOOOOddAO....",
            ".....OOOOOOOOOO.....",
            "....................",
            "....................",
            "...................."
        )
        ItemCategory.CONSUMABLE -> listOf(
            "......OOOOOOOO......",
            "......OAWWWyyO......",
            "......OAWWWyyO......",
            ".......OyyyyO.......",
            "......OOyAAyOO......",
            "....OOGHHHHHHGGO....",
            "...OGGHHHHHHHHHDO...",
            "..OGGHHHHHHHHHHHDO..",
            "..OHGGYHHHHHHHHHdO..",
            "..OHGYHHHHHHHHHHdO..",
            "..OHGHHHHHHHHHHHdO..",
            "..OHHHHHHHHHHHHHdO..",
            "..ODHHHHHHHHHHHHdO..",
            "..ODHHHHHHHHHHdddO..",
            "..ODDDDdddddddddDO..",
            "...ODDDDDddddddDO...",
            "....OOOOOOOOOOOO....",
            "....................",
            "....................",
            "...................."
        )
        ItemCategory.MATERIAL -> listOf(
            ".........OO.........",
            "........OYGO........",
            ".......OYYGHO.......",
            "......OYYGHHDO......",
            ".....OYYGGHHHDO.....",
            "....OYYGGHHHHHDO....",
            "...OYYGHHHHHHHHDO...",
            "..OYYGHHHHHHHHHdDO..",
            "..OGGHHHHHHHHHHddO..",
            "..OGHHHHHHHHHHdddO..",
            "...OHHHHHHHHddddO...",
            "...OHHHHHHdddddDO...",
            "....OHHHHddddDDO....",
            ".....OHHddddDDO.....",
            "......OdddDDO.......",
            ".......OddDO........",
            "........ODO.........",
            ".........O..........",
            "....................",
            "...................."
        )
    }

    val palette = remember(tint) {
        mapOf(
            'O' to outline,
            'H' to tint,
            'D' to dark,
            'd' to deep,
            'G' to hi,
            'Y' to gleam,
            'A' to gold,
            'a' to goldDark,
            'y' to goldHi,
            'W' to wood
        )
    }
    val bitmap = remember(category, tint) {
        compilePixelBitmap(grid, palette, cols = 20, rows = 20)
    }

    Canvas(modifier = modifier.size(size)) {
        drawCrispSpriteBitmap(bitmap, drawShadow = false)
    }
}

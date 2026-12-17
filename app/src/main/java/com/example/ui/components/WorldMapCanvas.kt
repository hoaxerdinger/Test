package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.GameCatalog
import com.example.model.StoryChapter
import com.example.model.TileType
import com.example.ui.theme.RoyalGold
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private data class OverworldTileAtlas(
    val grassA: ImageBitmap,
    val grassB: ImageBitmap,
    val forest: ImageBitmap,
    val mountain: ImageBitmap,
    val waterA: ImageBitmap,
    val waterB: ImageBitmap,
    val sand: ImageBitmap,
    val snow: ImageBitmap,
    val bridge: ImageBitmap,
    val town: ImageBitmap,
    val shrine: ImageBitmap,
    val dungeon: ImageBitmap
) {
    fun get(tile: TileType, animFrame: Int, hash: Int): ImageBitmap = when (tile) {
        TileType.GRASS -> if (hash % 2 == 0) grassA else grassB
        TileType.FOREST -> forest
        TileType.MOUNTAIN -> mountain
        TileType.WATER -> if (animFrame % 2 == 0) waterA else waterB
        TileType.SAND -> sand
        TileType.SNOW -> snow
        TileType.BRIDGE -> bridge
        TileType.TOWN -> town
        TileType.SHRINE -> shrine
        TileType.DUNGEON -> dungeon
    }
}

/**
 * 24x24 SNES Chrono Trigger Overworld Tilemap Canvas backed by a pre-compiled ImageBitmap Atlas.
 * Blits cached 24x24 tiles with FilterQuality.None at 60fps with crisp pixel shoreline borders,
 * animated waves, and smooth sub-tile fractional camera scrolling.
 */
@Composable
fun WorldMapCanvas(
    heroX: Int,
    heroY: Int,
    camXf: Float,
    camYf: Float,
    viewCols: Int,
    viewRows: Int,
    animFrame: Int,
    chapter: StoryChapter?,
    onMove: (dx: Int, dy: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val atlas = remember {
        val p = WorldTileMatrices.palette
        val mp = WorldTileMatrices.mountainPalette
        OverworldTileAtlas(
            grassA = compilePixelBitmap(WorldTileMatrices.grassA, p, 24, 24),
            grassB = compilePixelBitmap(WorldTileMatrices.grassB, p, 24, 24),
            forest = compilePixelBitmap(WorldTileMatrices.forest, p, 24, 24),
            mountain = compilePixelBitmap(WorldTileMatrices.mountain, mp, 24, 24),
            waterA = compilePixelBitmap(WorldTileMatrices.waterA, p, 24, 24),
            waterB = compilePixelBitmap(WorldTileMatrices.waterB, p, 24, 24),
            sand = compilePixelBitmap(WorldTileMatrices.sand, p, 24, 24),
            snow = compilePixelBitmap(WorldTileMatrices.snow, p, 24, 24),
            bridge = compilePixelBitmap(WorldTileMatrices.bridge, p, 24, 24),
            town = compilePixelBitmap(WorldTileMatrices.town, p, 24, 24),
            shrine = compilePixelBitmap(WorldTileMatrices.shrine, p, 24, 24),
            dungeon = compilePixelBitmap(WorldTileMatrices.dungeon, p, 24, 24)
        )
    }

    Canvas(
        modifier = modifier
            .clipToBounds()
            .pointerInput(heroX, heroY, camXf, camYf) {
                detectTapGestures { offset ->
                    val tileW = size.width / viewCols.toFloat()
                    val tileH = size.height / viewRows.toFloat()
                    val tappedX = floor(camXf + offset.x / tileW).toInt()
                    val tappedY = floor(camYf + offset.y / tileH).toInt()
                    val dx = (tappedX - heroX).coerceIn(-1, 1)
                    val dy = (tappedY - heroY).coerceIn(-1, 1)
                    if (dx != 0 || dy != 0) {
                        if (abs(tappedX - heroX) >= abs(tappedY - heroY)) {
                            onMove(dx, 0)
                        } else {
                            onMove(0, dy)
                        }
                    }
                }
            }
    ) {
        val tileW = size.width / viewCols.toFloat()
        val tileH = size.height / viewRows.toFloat()
        val pxW = tileW / 24f
        val pxH = tileH / 24f

        val startCol = floor(camXf).toInt().coerceIn(0, GameCatalog.MAP_WIDTH - 1)
        val endCol = ceil(camXf + viewCols).toInt().coerceAtMost(GameCatalog.MAP_WIDTH - 1)
        val startRow = floor(camYf).toInt().coerceIn(0, GameCatalog.MAP_HEIGHT - 1)
        val endRow = ceil(camYf + viewRows).toInt().coerceAtMost(GameCatalog.MAP_HEIGHT - 1)

        val tileSizeInt = IntSize(ceil(tileW + 0.7f).toInt(), ceil(tileH + 0.7f).toInt())

        for (wy in startRow..endRow) {
            for (wx in startCol..endCol) {
                val tile = GameCatalog.tileAt(wx, wy)
                val left = (wx - camXf) * tileW
                val top = (wy - camYf) * tileH
                val hash = ((wx * 73856093) xor (wy * 19349663)) and 0x7fffffff
                val bmp = atlas.get(tile, animFrame, hash)

                drawImage(
                    image = bmp,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(24, 24),
                    dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                    dstSize = tileSizeInt,
                    filterQuality = FilterQuality.None
                )

                // Crisp pixel shoreline foam borders where WATER meets land tiles
                if (tile == TileType.WATER) {
                    val foam = Color(0xFFA6ECFF)
                    val foamDeep = Color(0xFF3898EC)
                    if (GameCatalog.tileAt(wx, wy - 1) != TileType.WATER) {
                        drawRect(foam, Offset(left, top), Size(tileW + 0.5f, pxH * 1.6f))
                        drawRect(foamDeep, Offset(left, top + pxH * 1.6f), Size(tileW + 0.5f, pxH * 1.2f))
                    }
                    if (GameCatalog.tileAt(wx, wy + 1) != TileType.WATER) {
                        drawRect(foam, Offset(left, top + tileH - pxH * 1.6f), Size(tileW + 0.5f, pxH * 1.6f))
                    }
                    if (GameCatalog.tileAt(wx - 1, wy) != TileType.WATER) {
                        drawRect(foam, Offset(left, top), Size(pxW * 1.6f, tileH + 0.5f))
                    }
                    if (GameCatalog.tileAt(wx + 1, wy) != TileType.WATER) {
                        drawRect(foam, Offset(left + tileW - pxW * 1.6f, top), Size(pxW * 1.6f, tileH + 0.5f))
                    }
                }

                // HD-2D Warm Lantern & Arcane Crystal Glows over Landmarks
                if (tile == TileType.TOWN || tile == TileType.SHRINE || tile == TileType.DUNGEON) {
                    val glowCol = when (tile) {
                        TileType.TOWN -> Color(0x66FACC15)
                        TileType.SHRINE -> Color(0x663CE8FF)
                        else -> Color(0x66E879F9)
                    }
                    val center = Offset(left + tileW * 0.5f, top + tileH * 0.5f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowCol, Color.Transparent),
                            center = center,
                            radius = tileW * 0.95f
                        ),
                        center = center,
                        radius = tileW * 0.95f
                    )
                }
            }
        }

        // Story Chapter Objective Pixel Bracket Cursor
        if (chapter != null) {
            val sx = chapter.shrineX - camXf
            val sy = chapter.shrineY - camYf
            if (sx > -1f && sx < viewCols && sy > -1f && sy < viewRows) {
                val l = sx * tileW
                val t = sy * tileH
                val pad = if (animFrame == 1) pxW * 1.5f else pxW * 3f
                val corner = tileW * 0.28f
                val stroke = 3f
                val pulseColor = if (animFrame == 1) RoyalGold else Color(0xFFFEF08A)

                drawLine(pulseColor, Offset(l + pad, t + pad), Offset(l + pad + corner, t + pad), strokeWidth = stroke)
                drawLine(pulseColor, Offset(l + pad, t + pad), Offset(l + pad, t + pad + corner), strokeWidth = stroke)

                drawLine(pulseColor, Offset(l + tileW - pad, t + pad), Offset(l + tileW - pad - corner, t + pad), strokeWidth = stroke)
                drawLine(pulseColor, Offset(l + tileW - pad, t + pad), Offset(l + tileW - pad, t + pad + corner), strokeWidth = stroke)

                drawLine(pulseColor, Offset(l + pad, t + tileH - pad), Offset(l + pad + corner, t + tileH - pad), strokeWidth = stroke)
                drawLine(pulseColor, Offset(l + pad, t + tileH - pad), Offset(l + pad, t + tileH - pad - corner), strokeWidth = stroke)

                drawLine(pulseColor, Offset(l + tileW - pad, t + tileH - pad), Offset(l + tileW - pad - corner, t + tileH - pad), strokeWidth = stroke)
                drawLine(pulseColor, Offset(l + tileW - pad, t + tileH - pad), Offset(l + tileW - pad, t + tileH - pad - corner), strokeWidth = stroke)
            }
        }

        // HD-2D Tilt-Shift Depth-of-Field Top/Bottom Vignette
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x55040615), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.16f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0x66040615)),
                startY = size.height * 0.82f,
                endY = size.height
            )
        )
    }
}

package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class EnemyAccentPalette(
    val eyeColor: Color,
    val coreColor: Color,
    val coreBright: Color,
    val hornColor: Color,
    val hornDark: Color,
    val steelColor: Color
)

/**
 * High-Resolution 144x144 Articulated HD-2D Monsters & Bosses:
 * - Two-pass Scale2x/EPX refinement
 * - Smooth organic breathing & levitation for aerial/magic entities
 * - Distinct attack windup/strike tilt + white impact hit-flash mask
 * - Boss Phase-II visual metamorphosis (translucent spectral wings + orbiting arcane sigils)
 */
@Composable
fun PixelEnemySprite(
    enemyId: String,
    colorHex: Long,
    frame: Int = 0,
    size: Dp = 84.dp,
    phase: Int = 1,
    isHurt: Boolean = false,
    isAttacking: Boolean = false,
    actionProgress: Float = 0f,
    ambientTint: Color? = null,
    modifier: Modifier = Modifier
) {
    val body = Color(colorHex)
    val dark = body.scaleRgb(0.56f).tintToward(Color(0xFF140D28), 0.34f)
    val deep = body.scaleRgb(0.30f).tintToward(Color(0xFF090514), 0.50f)
    val light = body.tintToward(Color(0xFFFFF8E7), 0.44f)
    val spec = body.tintToward(Color(0xFFFFFFFF), 0.78f)
    val outline = Color(0xFF0E091A)
    val abyss = Color(0xFF05040B)

    val isBoss = enemyId.contains("djinn") || enemyId.contains("kraken") ||
        enemyId.contains("colossus") || enemyId.contains("xande")
    val isFloating = enemyId.contains("djinn") || enemyId.contains("harpy") ||
        enemyId.contains("wraith") || enemyId.contains("xande")

    val motion = rememberInfiniteTransition(label = "enemy_motion")
    val breathPhase by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (isBoss) 1800 else 1500, easing = LinearEasing), RepeatMode.Restart),
        label = "enemy_breath"
    )

    val accent = remember(enemyId, phase) {
        val base = when {
            enemyId.contains("djinn_embers") -> EnemyAccentPalette(
                Color(0xFFFEF08A), Color(0xFFF97316), Color(0xFFFFFFFF),
                Color(0xFF334155), Color(0xFF0F172A), Color(0xFFFACC15)
            )
            enemyId.contains("djinn_gales") || enemyId.contains("harpy") -> EnemyAccentPalette(
                Color(0xFFFEF08A), Color(0xFF3CE8FF), Color(0xFFFFFFFF),
                Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFFE0F2FE)
            )
            enemyId.contains("kraken") -> EnemyAccentPalette(
                Color(0xFFF43F5E), Color(0xFF38BDF8), Color(0xFFE0F2FE),
                Color(0xFF1E3A8A), Color(0xFF0F172A), Color(0xFF7DD3FC)
            )
            enemyId.contains("xande") -> EnemyAccentPalette(
                Color(0xFFFACC15), Color(0xFFE879F9), Color(0xFFFFFFFF),
                Color(0xFFF59E0B), Color(0xFF78350F), Color(0xFFFDA4AF)
            )
            enemyId.contains("colossus") || enemyId.contains("golem") -> EnemyAccentPalette(
                Color(0xFF3CE8FF), Color(0xFFA855F7), Color(0xFFF5D0FE),
                Color(0xFFD97706), Color(0xFF78350F), Color(0xFFE2E8F0)
            )
            enemyId.contains("wraith") -> EnemyAccentPalette(
                Color(0xFF3CE8FF), Color(0xFFA5F3FC), Color(0xFFFFFFFF),
                Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFFE0F2FE)
            )
            enemyId.contains("sand_stalker") -> EnemyAccentPalette(
                Color(0xFFEF4444), Color(0xFF84CC16), Color(0xFFFEF08A),
                Color(0xFF78350F), Color(0xFF451A03), Color(0xFFFDE68A)
            )
            else -> EnemyAccentPalette(
                Color(0xFFFACC15), Color(0xFF3CE8FF), Color(0xFFFFFFFF),
                Color(0xFFB45309), Color(0xFF451A03), Color(0xFFE2E8F0)
            )
        }
        if (phase >= 2) {
            base.copy(
                eyeColor = Color(0xFFFFFFFF),
                coreColor = Color(0xFFF43F5E),
                coreBright = Color(0xFFFEF08A)
            )
        } else base
    }

    val palette = remember(enemyId, colorHex, phase) {
        mapOf(
            'O' to outline,
            'K' to abyss,
            'H' to body,
            'D' to dark,
            'h' to dark,
            'd' to deep,
            'L' to light,
            'S' to spec,
            'E' to accent.eyeColor,
            'G' to Color(0xFFFFFFFF),
            'A' to accent.coreColor,
            'a' to accent.coreBright,
            'C' to accent.hornColor,
            'c' to accent.hornDark,
            'W' to accent.steelColor,
            'w' to Color(0xFFFFFFFF),
            'z' to Color(0xFF475569)
        )
    }

    val monsterResId = when {
        enemyId.contains("goblin") -> R.drawable.enemy_goblin_scout
        enemyId.contains("slime") -> R.drawable.enemy_crystal_slime
        enemyId.contains("stalker") -> R.drawable.enemy_sand_stalker
        enemyId.contains("harpy") -> R.drawable.enemy_storm_harpy
        enemyId.contains("wraith") -> R.drawable.enemy_frost_wraith
        enemyId.contains("golem") -> R.drawable.enemy_iron_golem
        enemyId.contains("djinn_gales") -> R.drawable.enemy_djinn_gales
        enemyId.contains("djinn_embers") -> R.drawable.enemy_djinn_embers
        enemyId.contains("kraken") -> R.drawable.enemy_abyssal_kraken
        enemyId.contains("colossus") -> R.drawable.enemy_iron_colossus
        enemyId.contains("xande") -> R.drawable.enemy_xande_echo
        else -> R.drawable.enemy_goblin_scout
    }

    val enemyBitmap = ImageBitmap.imageResource(id = monsterResId)
    val saveLayerPaint = remember { Paint() }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val floatOffset = if (isFloating) sin(breathPhase * 2f * PI.toFloat()) * h * 0.045f else 0f
        val breathScaleY = 1f + sin(breathPhase * 2f * PI.toFloat()) * 0.03f
        val breathScaleX = 1f - sin(breathPhase * 2f * PI.toFloat()) * 0.02f

        // 1. Boss Phase-II Spectral Energy Wings & Radial Overdrive Aura
        if (isBoss && phase >= 2) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x99F43F5E), Color(0x44A855F7), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.50f),
                    radius = w * 0.75f
                ),
                center = Offset(w * 0.5f, h * 0.50f),
                radius = w * 0.75f,
                blendMode = BlendMode.Plus
            )
        }

        // 2. Attack Windup & Strike Articulated Rig Tilt
        val attackTilt = when {
            !isAttacking -> 0f
            actionProgress < 0.35f -> -12f * (actionProgress / 0.35f)
            actionProgress < 0.75f -> 15f
            else -> 15f * (1f - (actionProgress - 0.75f) / 0.25f)
        }
        val hurtTilt = if (isHurt) -14f else 0f

        withTransform({
            translate(top = floatOffset)
            scale(
                scaleX = if (isHurt) 0.92f else breathScaleX,
                scaleY = if (isHurt) 1.06f else breathScaleY,
                pivot = Offset(w * 0.5f, h * 0.90f)
            )
            val totalTilt = attackTilt + hurtTilt
            if (totalTilt != 0f) rotate(degrees = totalTilt, pivot = Offset(w * 0.5f, h * 0.76f))
        }) {
            drawContext.canvas.withSaveLayer(Rect(0f, 0f, w, h), saveLayerPaint) {
                drawImage(
                    image = enemyBitmap,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                    alpha = if (isHurt) 0.85f else 1f,
                    colorFilter = if (ambientTint != null && ambientTint != Color.Transparent) {
                        ColorFilter.tint(ambientTint, BlendMode.Modulate)
                    } else null,
                    filterQuality = FilterQuality.High
                )

                if (isHurt) {
                    drawImage(
                        image = enemyBitmap,
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                        alpha = 0.86f,
                        colorFilter = ColorFilter.tint(Color.White, BlendMode.SrcAtop),
                        filterQuality = FilterQuality.High
                    )
                }
            }
        }

        // 3. Orbiting Boss Arcane Runes & Elemental Sparks
        if (isBoss) {
            val runeCount = if (phase >= 2) 4 else 2
            for (i in 0 until runeCount) {
                val angle = (breathPhase * 2f * PI.toFloat()) + (i / runeCount.toFloat()) * 2f * PI.toFloat()
                val rx = w * 0.5f + cos(angle) * w * 0.44f
                val ry = h * 0.46f + sin(angle) * h * 0.24f
                drawCircle(accent.coreColor, radius = 4.2f, center = Offset(rx, ry), blendMode = BlendMode.Plus)
                drawCircle(accent.coreBright, radius = 2.0f, center = Offset(rx, ry), blendMode = BlendMode.Plus)
            }
        }
    }
}

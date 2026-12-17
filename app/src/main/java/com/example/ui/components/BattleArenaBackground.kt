package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BattleBiome
import com.example.model.ElementType
import com.example.model.WeatherType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private data class BiomeAtmosphere(
    val rayColor: Color,
    val mistColor: Color,
    val motePrimary: Color,
    val moteAlt: Color,
    val rimLight: Color,
    val floorShadowTint: Color
)

/**
 * Painted 2.5D HD-2D Layered Diorama Stage:
 * 1) High-resolution AI-painted biome backdrop with smooth camera parallax
 * 2) Weather & Boss Phase-II atmospheric color grading
 * 3) Perspective arena floor shadow & crystal dais depth grounding
 * 4) Volumetric diagonal god-rays, rolling mist & rising magic motes
 * 5) Swaying foreground ruin/foliage silhouettes moving in opposite parallax
 * 6) Real-time elemental spell bounce lighting + soft tilt-shift depth vignette
 */
@Composable
fun BattleArenaBackground(
    weather: WeatherType,
    animFrame: Int,
    modifier: Modifier = Modifier,
    biome: BattleBiome = BattleBiome.MEADOW_RUINS,
    bossPhase: Int = 1,
    isBoss: Boolean = false,
    cameraPanX: Float = 0f,
    cinematicDimAlpha: Float = 0f,
    activeElementWash: ElementType = ElementType.NONE,
    elementWashAlpha: Float = 0f
) {
    val transition = rememberInfiniteTransition(label = "hd2d_painted_diorama")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "diorama_drift"
    )

    val drawableId = remember(biome) {
        when (biome) {
            BattleBiome.MEADOW_RUINS -> R.drawable.bg_meadow_ruins_1797502222472
            BattleBiome.CRYSTAL_SHRINE -> R.drawable.bg_crystal_shrine_1797502222666
            BattleBiome.VOLCANO_CAVERN -> R.drawable.bg_volcano_cavern_1797502222391
            BattleBiome.FROST_CITADEL -> R.drawable.bg_frost_citadel_1797502223112
            BattleBiome.ASTRAL_VOID -> R.drawable.bg_astral_void_1797502223911
        }
    }

    val atmo = remember(biome, weather, bossPhase, isBoss) {
        resolveBiomeAtmosphere(biome, weather, isBoss && bossPhase >= 2)
    }

    val washColorTarget = when {
        elementWashAlpha > 0.02f && activeElementWash != ElementType.NONE -> elementVfxColor(activeElementWash)
        isBoss && bossPhase >= 2 -> Color(0xFFF43F5E)
        else -> Color.Transparent
    }
    val smoothWashColor by animateColorAsState(washColorTarget, tween(180), label = "elem_wash")

    Box(
        modifier = modifier
            .clipToBounds()
            .background(Color(0xFF050716))
    ) {
        // Layer 1: High-Res Painted HD-2D Biome Backdrop with subtle camera dolly parallax
        Image(
            painter = painterResource(id = drawableId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = -cameraPanX * 0.42f
                    scaleX = 1.12f
                    scaleY = 1.12f
                }
        )

        // Layer 2: Weather Mood Grade, Boss Phase-II Crimson Eclipse, Arena Floor Grounding & God-Rays
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle sky/horizon weather & phase tint
            val skyGrade = when {
                isBoss && bossPhase >= 2 -> Color(0x664C0519)
                weather == WeatherType.THUNDERSTORM -> Color(0x4A090B21)
                weather == WeatherType.RAIN -> Color(0x360F172A)
                weather == WeatherType.STARFALL -> Color(0x441E1B4B)
                weather == WeatherType.SANDSTORM -> Color(0x3678350F)
                else -> Color(0x14060A1E)
            }
            drawRect(skyGrade)

            // Perspective Grounded Combat Stage Vignette & Subtle Floor Shadow Oval
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(atmo.floorShadowTint.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.78f),
                    radius = w * 0.52f
                ),
                topLeft = Offset(w * 0.04f, h * 0.54f),
                size = Size(w * 0.92f, h * 0.44f)
            )

            // Animated Diagonal Volumetric God-Rays
            for (i in 0..3) {
                val baseX = w * (0.16f + i * 0.22f) + sin((drift + i * 0.27f) * 2f * PI.toFloat()) * 16f
                val beam = Path().apply {
                    moveTo(baseX, 0f)
                    lineTo(baseX + w * 0.085f, 0f)
                    lineTo(baseX - w * 0.11f, h * 0.88f)
                    lineTo(baseX - w * 0.23f, h * 0.88f)
                    close()
                }
                drawPath(
                    path = beam,
                    brush = Brush.verticalGradient(listOf(atmo.rayColor, Color.Transparent)),
                    blendMode = BlendMode.Plus
                )
            }

            // Rolling Atmospheric Mist Band across mid-ground horizon
            val mistShift = sin(drift * 2f * PI.toFloat()) * w * 0.04f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, atmo.mistColor, Color.Transparent),
                    startY = h * 0.36f,
                    endY = h * 0.76f
                ),
                topLeft = Offset(mistShift - w * 0.05f, 0f),
                size = Size(w * 1.1f, h)
            )

            // Floating Luminous Motes / Spores / Embers
            for (i in 0..18) {
                val seed = (i * 0.173f) % 1f
                val mx = ((seed + drift * (0.35f + (i % 4) * 0.16f)) % 1f) * w
                val my = h * (0.20f + ((i * 0.29f) % 0.72f)) + sin((drift * 3f + i) * PI.toFloat()) * 12f
                val r = 2.2f + (i % 3) * 1.7f
                val col = if (i % 2 == 0) atmo.motePrimary else atmo.moteAlt
                val alpha = 0.28f + 0.45f * abs(sin((drift * 2f + i * 0.6f) * PI.toFloat()))
                drawCircle(
                    color = col.copy(alpha = alpha),
                    radius = r,
                    center = Offset(mx, my),
                    blendMode = BlendMode.Plus
                )
            }

            // Real-Time Spell / Summon Elemental Scene Color Wash
            if (elementWashAlpha > 0.02f && smoothWashColor != Color.Transparent) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            smoothWashColor.copy(alpha = elementWashAlpha * 0.42f),
                            smoothWashColor.copy(alpha = elementWashAlpha * 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.50f, h * 0.52f),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.50f, h * 0.52f),
                    radius = w * 0.75f,
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Layer 3: Near-Camera Foreground Silhouettes (opposite parallax for true 2.5D depth)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = cameraPanX * 0.58f
                    scaleX = 1.08f
                }
        ) {
            val w = size.width
            val h = size.height
            val sway = sin(drift * 2f * PI.toFloat()) * 8f

            // Bottom-left blurred foreground stone/foliage cluster silhouette
            val leftCluster = Path().apply {
                moveTo(-12f, h + 4f)
                lineTo(-12f, h * 0.78f)
                lineTo(w * 0.06f + sway * 0.5f, h * 0.84f)
                lineTo(w * 0.12f + sway, h * 0.90f)
                lineTo(w * 0.18f, h + 4f)
                close()
            }
            drawPath(leftCluster, Color(0xCC040512))

            // Bottom-right foreground silhouette
            val rightCluster = Path().apply {
                moveTo(w + 12f, h + 4f)
                lineTo(w + 12f, h * 0.79f)
                lineTo(w * 0.93f - sway * 0.5f, h * 0.85f)
                lineTo(w * 0.86f - sway, h * 0.91f)
                lineTo(w * 0.80f, h + 4f)
                close()
            }
            drawPath(rightCluster, Color(0xCC040512))

            // HD-2D Soft Tilt-Shift Top & Bottom Depth Vignette
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x88030512), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.22f
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xB8030512)),
                    startY = h * 0.74f,
                    endY = h
                )
            )

            // Summon / Limit Break / Phase-II Eclipse Dimmer
            if (cinematicDimAlpha > 0.01f) {
                drawRect(Color(0xFF03020D).copy(alpha = cinematicDimAlpha.coerceIn(0f, 0.84f)))
            }
        }
    }
}

private fun resolveBiomeAtmosphere(
    biome: BattleBiome,
    weather: WeatherType,
    phase2Boss: Boolean
): BiomeAtmosphere {
    if (phase2Boss) {
        return BiomeAtmosphere(
            rayColor = Color(0x38FB7185),
            mistColor = Color(0x44881337),
            motePrimary = Color(0xFFF43F5E),
            moteAlt = Color(0xFFFACC15),
            rimLight = Color(0xFFFB7185),
            floorShadowTint = Color(0xFF1F0616)
        )
    }
    return when (biome) {
        BattleBiome.MEADOW_RUINS -> BiomeAtmosphere(
            rayColor = Color(0x30FEF08A),
            mistColor = Color(0x28BAE6FD),
            motePrimary = Color(0xFFFDE047),
            moteAlt = Color(0xFF86EFAC),
            rimLight = Color(0xFFFEF08A),
            floorShadowTint = Color(0xFF0B2214)
        )
        BattleBiome.CRYSTAL_SHRINE -> BiomeAtmosphere(
            rayColor = Color(0x323CE8FF),
            mistColor = Color(0x3238BDF8),
            motePrimary = Color(0xFF3CE8FF),
            moteAlt = Color(0xFFE0F2FE),
            rimLight = Color(0xFF3CE8FF),
            floorShadowTint = Color(0xFF071B36)
        )
        BattleBiome.VOLCANO_CAVERN -> BiomeAtmosphere(
            rayColor = Color(0x32F97316),
            mistColor = Color(0x367C2D12),
            motePrimary = Color(0xFFF97316),
            moteAlt = Color(0xFFFEF08A),
            rimLight = Color(0xFFFB923C),
            floorShadowTint = Color(0xFF280C05)
        )
        BattleBiome.FROST_CITADEL -> BiomeAtmosphere(
            rayColor = Color(0x2CE0F2FE),
            mistColor = Color(0x427DD3FC),
            motePrimary = Color(0xFFBAE6FD),
            moteAlt = Color(0xFFFFFFFF),
            rimLight = Color(0xFF93C5FD),
            floorShadowTint = Color(0xFF0C1E38)
        )
        BattleBiome.ASTRAL_VOID -> BiomeAtmosphere(
            rayColor = Color(0x2EE879F9),
            mistColor = Color(0x3A4C1D95),
            motePrimary = Color(0xFFE879F9),
            moteAlt = Color(0xFF3CE8FF),
            rimLight = Color(0xFFC084FC),
            floorShadowTint = Color(0xFF13072B)
        )
    }.let { base ->
        if (weather == WeatherType.STARFALL) base.copy(moteAlt = Color(0xFFF472B6))
        else base
    }
}

/**
 * Iconic white gloved Final Fantasy pixel pointer hand (16x8 cached).
 */
@Composable
fun PixelPointerCursor(
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember {
        val grid = listOf(
            "....OOOOO.......",
            "...OWWWWWOO.....",
            "..OWWWWWWWOOOO..",
            ".OWWWWWWWWWWWWO.",
            ".OWWWOOOOOOOOWO.",
            ".OWWWOOOOO......",
            "..OWWWOO........",
            "...OOOOO........"
        )
        compilePixelBitmap(
            grid = grid,
            palette = mapOf('O' to Color(0xFF06060D), 'W' to Color(0xFFFFFFFF)),
            cols = 16,
            rows = 8
        )
    }
    Canvas(modifier = modifier.size(width = size, height = size * 0.55f)) {
        drawCrispSpriteBitmap(bitmap, drawShadow = false)
    }
}

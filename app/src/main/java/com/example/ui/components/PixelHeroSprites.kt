package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.example.R
import com.example.model.WeaponStyle
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

enum class SpritePose {
    IDLE_A,
    IDLE_B,
    WALK_1,
    WALK_2,
    WALK_3,
    ATTACK_WINDUP,
    ATTACK_STRIKE,
    CAST_CHARGE,
    CAST_RELEASE,
    GUARD_HURT,
    VICTORY_A,
    VICTORY_B,
    LIMIT_BREAK,
    DEFEATED
}

enum class CharacterAnimationState {
    IDLE,
    BATTLE_READY,
    WALK,
    RUN,
    ATTACK,
    HEAVY_ATTACK,
    SKILL,
    CAST,
    DAMAGE,
    DODGE,
    DEFEND,
    VICTORY,
    DEFEAT,
    SUMMON
}

data class SpriteAnimationFrame(
    val resId: Int,
    val weight: Float = 1f
)

data class SpriteAnimationSpec(
    val id: String,
    val frames: List<SpriteAnimationFrame>,
    val frameDurationMs: Int = 80,
    val loop: Boolean = false,
    val playbackSpeed: Float = 1f,
    val onComplete: (() -> Unit)? = null
) {
    val totalWeight: Float = frames.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(1f)
    val totalDurationMs: Int = ((frames.size * frameDurationMs) / playbackSpeed.coerceAtLeast(0.1f)).roundToInt()

    fun resolveFrameIndex(normalizedProgress: Float): Int {
        if (frames.isEmpty()) return 0
        val p = normalizedProgress.coerceIn(0f, 1f)
        val targetWeight = p * totalWeight
        var acc = 0f
        for (i in frames.indices) {
            acc += frames[i].weight
            if (targetWeight <= acc || i == frames.lastIndex) return i
        }
        return frames.lastIndex
    }
}

data class CharacterAnimationConfig(
    val jobId: String,
    val animations: Map<CharacterAnimationState, SpriteAnimationSpec>
)

object CharacterAnimationRegistry {
    private val onionKnightAttackSpec = SpriteAnimationSpec(
        id = "onion_knight_sword_attack",
        frames = listOf(
            SpriteAnimationFrame(R.drawable.hero_onion_knight_idle, weight = 0.6f),    // 1. Neutral stance
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_02, weight = 0.6f),  // 2. Weight shift & pivot left
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_03, weight = 0.6f),  // 3. Attack anticipation crouch
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_04, weight = 0.6f),  // 4. Sword raising overhead
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_05, weight = 0.7f),  // 5. Peak sword windup coil
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_06, weight = 2.0f),  // 6. Forward dash sprint to enemy
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_07, weight = 0.8f),  // 7. Initial sword swing lunge
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_08, weight = 0.8f),  // 8. Mid-swing cleave
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_09, weight = 1.0f),  // 9. Full sword extension & impact
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_10, weight = 0.9f),  // 10. Follow-through cleave
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_11, weight = 0.9f),  // 11. Recovery parry guard
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_12, weight = 1.7f),  // 12. Return backstep leap
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_13, weight = 0.8f),  // 13. Landing settle
            SpriteAnimationFrame(R.drawable.hero_onion_knight_idle, weight = 0.6f)     // 14. Final battle stance
        ),
        frameDurationMs = 82,
        loop = false,
        playbackSpeed = 1f
    )

    private val warriorAttackSpec = SpriteAnimationSpec(
        id = "warrior_greatsword_attack",
        frames = listOf(
            SpriteAnimationFrame(R.drawable.hero_warrior_idle, weight = 0.6f),    // 1. Neutral stance
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_02, weight = 0.6f),  // 2. Weight shift & pivot left
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_03, weight = 0.6f),  // 3. Crouched anticipation lunge
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_04, weight = 0.6f),  // 4. Overhead greatsword raise
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_05, weight = 0.7f),  // 5. Peak shoulder windup
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_06, weight = 2.0f),  // 6. Forward dash sprint to enemy
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_07, weight = 0.8f),  // 7. Braking lunge shoulder cock
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_08, weight = 0.8f),  // 8. Mid-swing torso drive
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_09, weight = 1.0f),  // 9. Full horizontal greatsword impact
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_10, weight = 0.9f),  // 10. Heavy cleave follow-through
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_11, weight = 0.9f),  // 11. Recovery parry guard
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_12, weight = 1.7f),  // 12. Return backstep leap
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_13, weight = 0.8f),  // 13. Landing shock-absorb settle
            SpriteAnimationFrame(R.drawable.hero_warrior_idle, weight = 0.6f)     // 14. Final battle stance
        ),
        frameDurationMs = 82,
        loop = false,
        playbackSpeed = 1f
    )

    private val whiteMageAttackSpec = SpriteAnimationSpec(
        id = "white_mage_staff_attack",
        frames = listOf(
            SpriteAnimationFrame(R.drawable.hero_white_mage_idle, weight = 0.6f),    // 1. Neutral stance
            SpriteAnimationFrame(R.drawable.hero_white_mage_atk_02, weight = 1.2f),  // 2. Ready pivot & shoulder windup
            SpriteAnimationFrame(R.drawable.hero_white_mage_atk_03, weight = 1.4f),  // 3. Overhead swing start
            SpriteAnimationFrame(R.drawable.hero_white_mage_atk_04, weight = 1.4f),  // 4. Full horizontal crystal impact
            SpriteAnimationFrame(R.drawable.hero_white_mage_atk_05, weight = 1.2f),  // 5. Low follow-through sweep
            SpriteAnimationFrame(R.drawable.hero_white_mage_atk_06, weight = 0.9f),  // 6. Braced recovery step back
            SpriteAnimationFrame(R.drawable.hero_white_mage_atk_07, weight = 0.7f),  // 7. Gentle settle
            SpriteAnimationFrame(R.drawable.hero_white_mage_idle, weight = 0.6f)     // 8. Final battle stance
        ),
        frameDurationMs = 138,
        loop = false,
        playbackSpeed = 1f
    )

    private val blackMageAttackSpec = SpriteAnimationSpec(
        id = "black_mage_staff_attack",
        frames = listOf(
            SpriteAnimationFrame(R.drawable.hero_black_mage_idle, weight = 0.6f),    // 1. Neutral stance
            SpriteAnimationFrame(R.drawable.hero_black_mage_atk_02, weight = 1.2f),  // 2. Ready coil across chest
            SpriteAnimationFrame(R.drawable.hero_black_mage_atk_03, weight = 1.3f),  // 3. Orb flare buildup
            SpriteAnimationFrame(R.drawable.hero_black_mage_atk_05, weight = 1.4f),  // 4. Downward staff slam impact
            SpriteAnimationFrame(R.drawable.hero_black_mage_atk_06, weight = 1.3f),  // 5. Airborne backstep recoil
            SpriteAnimationFrame(R.drawable.hero_black_mage_idle, weight = 0.7f)     // 6. Final battle stance
        ),
        frameDurationMs = 180,
        loop = false,
        playbackSpeed = 1f
    )

    private val onionKnightSkillSpec = SpriteAnimationSpec(
        id = "onion_knight_skill_combo",
        frames = listOf(
            SpriteAnimationFrame(R.drawable.hero_onion_knight_idle, weight = 0.5f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_cast, weight = 0.9f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_05, weight = 0.6f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_06, weight = 1.8f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_08, weight = 0.7f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_09, weight = 1.2f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_10, weight = 0.9f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_11, weight = 0.8f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_12, weight = 1.5f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_atk_13, weight = 0.7f),
            SpriteAnimationFrame(R.drawable.hero_onion_knight_idle, weight = 0.5f)
        ),
        frameDurationMs = 76,
        loop = false,
        playbackSpeed = 1f
    )

    private val warriorSkillSpec = SpriteAnimationSpec(
        id = "warrior_skill_combo",
        frames = listOf(
            SpriteAnimationFrame(R.drawable.hero_warrior_idle, weight = 0.5f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_03, weight = 0.7f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_04, weight = 0.7f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_05, weight = 0.7f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_06, weight = 1.8f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_08, weight = 0.7f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_09, weight = 1.2f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_10, weight = 0.9f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_11, weight = 0.8f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_12, weight = 1.5f),
            SpriteAnimationFrame(R.drawable.hero_warrior_atk_13, weight = 0.7f),
            SpriteAnimationFrame(R.drawable.hero_warrior_idle, weight = 0.5f)
        ),
        frameDurationMs = 72,
        loop = false,
        playbackSpeed = 1f
    )

    private val configs: Map<String, CharacterAnimationConfig> = mapOf(
        "onion_knight" to CharacterAnimationConfig(
            jobId = "onion_knight",
            animations = mapOf(
                CharacterAnimationState.ATTACK to onionKnightAttackSpec,
                CharacterAnimationState.SKILL to onionKnightSkillSpec
            )
        ),
        "warrior" to CharacterAnimationConfig(
            jobId = "warrior",
            animations = mapOf(
                CharacterAnimationState.ATTACK to warriorAttackSpec,
                CharacterAnimationState.SKILL to warriorSkillSpec
            )
        ),
        "white_mage" to CharacterAnimationConfig(
            jobId = "white_mage",
            animations = mapOf(
                CharacterAnimationState.ATTACK to whiteMageAttackSpec
            )
        ),
        "black_mage" to CharacterAnimationConfig(
            jobId = "black_mage",
            animations = mapOf(
                CharacterAnimationState.ATTACK to blackMageAttackSpec
            )
        )
    )

    fun resolveSpec(jobId: String, state: CharacterAnimationState?): SpriteAnimationSpec? {
        if (state == null) return null
        return configs[jobId]?.animations?.get(state)
    }
}

@Composable
fun rememberFrameAnimationPlayer(
    spec: SpriteAnimationSpec?,
    progressOverride: Float? = null,
    playbackSpeed: Float = 1f,
    onComplete: (() -> Unit)? = null
): Int {
    if (spec == null || spec.frames.isEmpty()) return 0

    if (progressOverride != null) {
        val clamped = progressOverride.coerceIn(0f, 1f)
        LaunchedEffect(spec.id, clamped >= 1f) {
            if (clamped >= 1f) {
                onComplete?.invoke()
                spec.onComplete?.invoke()
            }
        }
        return spec.resolveFrameIndex(clamped)
    }

    var localProgress by remember(spec.id) { mutableFloatStateOf(0f) }
    LaunchedEffect(spec.id, spec.loop, playbackSpeed) {
        val durationNs = (spec.totalDurationMs / playbackSpeed.coerceAtLeast(0.1f)).coerceAtLeast(16f) * 1_000_000f
        var startNs = 0L
        var completed = false
        while (true) {
            withFrameNanos { frameNs ->
                if (startNs == 0L) startNs = frameNs
                val elapsed = (frameNs - startNs).toFloat()
                val raw = elapsed / durationNs
                if (spec.loop) {
                    localProgress = raw % 1f
                } else {
                    localProgress = raw.coerceIn(0f, 1f)
                    if (localProgress >= 1f && !completed) {
                        completed = true
                        onComplete?.invoke()
                        spec.onComplete?.invoke()
                    }
                }
            }
            if (!spec.loop && localProgress >= 1f) break
        }
    }
    return spec.resolveFrameIndex(localProgress)
}

internal data class JobSpriteSheet(
    val idle: List<String>,
    val walkA: List<String>,
    val walkB: List<String>,
    val attack: List<String>,
    val cast: List<String>,
    val ko: List<String>
)

/**
 * Articulated High-Resolution 144x144 HD-2D Hero Sprite Rig:
 * - Two-pass EPX/Scale2x refined body sprite
 * - Dynamic animated flowing cape/scarf layer
 * - Articulated rotating weapon arm overlay swinging across real slash & cast arcs
 * - Additive-glow cast halo, motion afterimage trail, and white impact hit-flash
 */
private fun getHeroDrawableRes(jobId: String, pose: SpritePose): Int = when (jobId) {
    "onion_knight" -> when (pose) {
        SpritePose.IDLE_A, SpritePose.IDLE_B -> R.drawable.hero_onion_knight_idle
        SpritePose.WALK_1, SpritePose.WALK_2, SpritePose.WALK_3 -> R.drawable.hero_onion_knight_idle
        SpritePose.ATTACK_WINDUP -> R.drawable.hero_onion_knight_idle
        SpritePose.ATTACK_STRIKE -> R.drawable.hero_onion_knight_attack
        SpritePose.CAST_CHARGE -> R.drawable.hero_onion_knight_cast
        SpritePose.CAST_RELEASE -> R.drawable.hero_onion_knight_cast
        SpritePose.LIMIT_BREAK -> R.drawable.hero_onion_knight_attack
        SpritePose.GUARD_HURT -> R.drawable.hero_onion_knight_hurt
        SpritePose.VICTORY_A, SpritePose.VICTORY_B -> R.drawable.hero_onion_knight_victory
        SpritePose.DEFEATED -> R.drawable.hero_onion_knight_hurt
    }
    "warrior" -> when (pose) {
        SpritePose.IDLE_A, SpritePose.IDLE_B -> R.drawable.hero_warrior_idle
        SpritePose.WALK_1, SpritePose.WALK_2, SpritePose.WALK_3 -> R.drawable.hero_warrior_idle
        SpritePose.ATTACK_WINDUP -> R.drawable.hero_warrior_idle
        SpritePose.ATTACK_STRIKE -> R.drawable.hero_warrior_attack
        SpritePose.CAST_CHARGE -> R.drawable.hero_warrior_cast
        SpritePose.CAST_RELEASE -> R.drawable.hero_warrior_cast
        SpritePose.LIMIT_BREAK -> R.drawable.hero_warrior_attack
        SpritePose.GUARD_HURT -> R.drawable.hero_warrior_hurt
        SpritePose.VICTORY_A, SpritePose.VICTORY_B -> R.drawable.hero_warrior_victory
        SpritePose.DEFEATED -> R.drawable.hero_warrior_hurt
    }
    "white_mage" -> when (pose) {
        SpritePose.IDLE_A, SpritePose.IDLE_B -> R.drawable.hero_white_mage_idle
        SpritePose.WALK_1, SpritePose.WALK_2, SpritePose.WALK_3 -> R.drawable.hero_white_mage_idle
        SpritePose.ATTACK_WINDUP -> R.drawable.hero_white_mage_idle
        SpritePose.ATTACK_STRIKE -> R.drawable.hero_white_mage_attack
        SpritePose.CAST_CHARGE -> R.drawable.hero_white_mage_cast
        SpritePose.CAST_RELEASE -> R.drawable.hero_white_mage_cast
        SpritePose.LIMIT_BREAK -> R.drawable.hero_white_mage_cast
        SpritePose.GUARD_HURT -> R.drawable.hero_white_mage_hurt
        SpritePose.VICTORY_A, SpritePose.VICTORY_B -> R.drawable.hero_white_mage_victory
        SpritePose.DEFEATED -> R.drawable.hero_white_mage_hurt
    }
    "black_mage" -> when (pose) {
        SpritePose.IDLE_A, SpritePose.IDLE_B -> R.drawable.hero_black_mage_idle
        SpritePose.WALK_1, SpritePose.WALK_2, SpritePose.WALK_3 -> R.drawable.hero_black_mage_idle
        SpritePose.ATTACK_WINDUP -> R.drawable.hero_black_mage_idle
        SpritePose.ATTACK_STRIKE -> R.drawable.hero_black_mage_attack
        SpritePose.CAST_CHARGE -> R.drawable.hero_black_mage_cast
        SpritePose.CAST_RELEASE -> R.drawable.hero_black_mage_cast
        SpritePose.LIMIT_BREAK -> R.drawable.hero_black_mage_attack
        SpritePose.GUARD_HURT -> R.drawable.hero_black_mage_hurt
        SpritePose.VICTORY_A, SpritePose.VICTORY_B -> R.drawable.hero_black_mage_victory
        SpritePose.DEFEATED -> R.drawable.hero_black_mage_hurt
    }
    else -> R.drawable.hero_onion_knight_idle
}

/**
 * Modern 2.5D Anime-Illustrated Battle Sprite for Core Party Heroes.
 * Renders genuine 32-bit transparent PNG assets and frame-by-frame sequences with
 * true aspect-ratio preservation, organic idle breathing, soft ground drop shadow,
 * isolated hit-flash silhouette, and zero artificial body-tilt when multi-frame animation is active.
 */
@Composable
private fun IllustratedHeroSprite(
    jobId: String,
    resolvedPose: SpritePose,
    facingLeft: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
    drawShadow: Boolean = true,
    isHurt: Boolean = false,
    actionProgress: Float? = null,
    ambientTint: Color? = null,
    animationState: CharacterAnimationState? = null,
    playbackSpeed: Float = 1f,
    onAnimationComplete: (() -> Unit)? = null
) {
    val activeSpec = remember(jobId, animationState) {
        CharacterAnimationRegistry.resolveSpec(jobId, animationState)
    }

    val currentBitmap: ImageBitmap = if (activeSpec != null) {
        val uniqueResIds = remember(activeSpec.id) {
            activeSpec.frames.map { it.resId }.distinct()
        }
        val preloadedFrames = uniqueResIds.associateWith { resId ->
            ImageBitmap.imageResource(id = resId)
        }
        val frameIndex = rememberFrameAnimationPlayer(
            spec = activeSpec,
            progressOverride = if (activeSpec.loop) null else actionProgress,
            playbackSpeed = playbackSpeed,
            onComplete = onAnimationComplete
        )
        val resId = activeSpec.frames.getOrNull(frameIndex)?.resId ?: getHeroDrawableRes(jobId, resolvedPose)
        preloadedFrames[resId] ?: ImageBitmap.imageResource(id = resId)
    } else {
        val resId = getHeroDrawableRes(jobId, resolvedPose)
        ImageBitmap.imageResource(id = resId)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "${jobId}_motion")
    val breathProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "${jobId}_breath"
    )
    val saveLayerPaint = remember { Paint() }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val aspect = currentBitmap.width.toFloat() / currentBitmap.height.toFloat().coerceAtLeast(1f)
        val drawH = h
        val drawW = (h * aspect).coerceAtMost(w * 1.15f)
        val dstOffset = IntOffset(((w - drawW) * 0.5f).roundToInt(), 0)
        val dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1))

        // 1. Soft Elliptical Ground Drop Shadow
        if (drawShadow && resolvedPose != SpritePose.DEFEATED) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x88000000), Color(0x33000000), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.94f),
                    radius = w * 0.36f
                ),
                topLeft = Offset(w * 0.14f, h * 0.90f),
                size = Size(w * 0.72f, h * 0.08f)
            )
        }

        // 2. Additive Luminous Class-Specific Magic / Limit Break Aura
        if (resolvedPose == SpritePose.CAST_CHARGE || resolvedPose == SpritePose.CAST_RELEASE || resolvedPose == SpritePose.LIMIT_BREAK) {
            val auraColor = when {
                resolvedPose == SpritePose.LIMIT_BREAK -> Color(0x88FACC15)
                jobId == "warrior" -> Color(0x773B82F6)
                jobId == "white_mage" -> Color(0x7734D399)
                jobId == "black_mage" -> Color(0x77A855F7)
                else -> Color(0x663CE8FF)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.50f),
                    radius = maxOf(w, h) * 0.65f
                ),
                center = Offset(w * 0.5f, h * 0.50f),
                radius = maxOf(w, h) * 0.65f,
                blendMode = BlendMode.Plus
            )
        }

        val isFrameAnimated = activeSpec != null

        // 3. Subtle Organic Idle Breathing (disabled during frame-by-frame action playback)
        val breathScaleY = when {
            isFrameAnimated -> 1f
            resolvedPose == SpritePose.IDLE_A || resolvedPose == SpritePose.IDLE_B ->
                1f + sin(breathProgress * 2f * PI.toFloat()) * 0.024f
            resolvedPose == SpritePose.GUARD_HURT -> 0.94f
            resolvedPose == SpritePose.VICTORY_A || resolvedPose == SpritePose.VICTORY_B -> 1.03f
            else -> 1f
        }

        // Never tilt illustrated hero artwork artificially sideways.
        val bodyAngle = 0f

        withTransform({
            scale(
                scaleX = if (facingLeft) 1f else -1f,
                scaleY = breathScaleY,
                pivot = Offset(w * 0.5f, h * 0.94f)
            )
        }) {
            drawContext.canvas.withSaveLayer(Rect(0f, 0f, w, h), saveLayerPaint) {
                drawImage(
                    image = currentBitmap,
                    dstOffset = dstOffset,
                    dstSize = dstSize,
                    alpha = if (resolvedPose == SpritePose.DEFEATED) 0.35f else 1f,
                    colorFilter = if (ambientTint != null && ambientTint != Color.Transparent) {
                        ColorFilter.tint(ambientTint, BlendMode.Modulate)
                    } else null,
                    filterQuality = FilterQuality.High
                )

                // Isolated White Hit-Flash Silhouette on Impact (no rectangular alpha bleed)
                if (isHurt) {
                    drawImage(
                        image = currentBitmap,
                        dstOffset = dstOffset,
                        dstSize = dstSize,
                        alpha = 0.82f,
                        colorFilter = ColorFilter.tint(Color.White, BlendMode.SrcAtop),
                        filterQuality = FilterQuality.High
                    )
                }
            }
        }
    }
}

@Composable
fun PixelHeroSprite(
    jobId: String,
    frame: Int = 0,
    facingLeft: Boolean = true,
    size: Dp = 74.dp,
    modifier: Modifier = Modifier,
    pose: SpritePose? = null,
    drawShadow: Boolean = true,
    isHurt: Boolean = false,
    actionProgress: Float? = null,
    ambientTint: Color? = null,
    animationState: CharacterAnimationState? = null,
    playbackSpeed: Float = 1f,
    onAnimationComplete: (() -> Unit)? = null
) {
    val resolvedPose = pose ?: if (frame % 2 == 1) SpritePose.IDLE_B else SpritePose.IDLE_A

    // High-Resolution 2.5D Anime-Illustrated Heroes
    if (jobId in setOf("onion_knight", "warrior", "white_mage", "black_mage")) {
        IllustratedHeroSprite(
            jobId = jobId,
            resolvedPose = resolvedPose,
            facingLeft = facingLeft,
            size = size,
            modifier = modifier,
            drawShadow = drawShadow,
            isHurt = isHurt,
            actionProgress = actionProgress,
            ambientTint = ambientTint,
            animationState = animationState,
            playbackSpeed = playbackSpeed,
            onAnimationComplete = onAnimationComplete
        )
        return
    }

    val isHd48 = jobId in setOf("warrior", "white_mage", "black_mage")
    val cols = if (isHd48) 48 else 36
    val rows = if (isHd48) 48 else 36
    val emptyRow = remember(cols) { ".".repeat(cols) }

    val palette = remember(jobId, isHd48) {
        if (isHd48) PixelHeroDataHd2d.getHdPalette(jobId) else style4HeroPalette(jobId)
    }
    val sheet = remember(jobId, isHd48) {
        if (isHd48) {
            PixelHeroDataHd2d.getSheet(jobId)
        } else {
            when (jobId) {
                "onion_knight", "warrior" -> PixelHeroDataA.getSheet(jobId)
                "monk", "white_mage" -> PixelHeroDataB.getSheet(jobId)
                "black_mage", "dragoon" -> PixelHeroDataC.getSheet(jobId)
                "chronomancer", "runesmith" -> PixelHeroDataD.getSheet(jobId)
                else -> PixelHeroDataE.getSheet(jobId)
            }
        }
    }

    val cloakPulse = rememberInfiniteTransition(label = "cape_flutter")
    val flutter by cloakPulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "cape_wave"
    )

    val (grid, bobY) = when (resolvedPose) {
        SpritePose.IDLE_A -> sheet.idle to 0f
        SpritePose.IDLE_B -> sheet.idle to 0.40f
        SpritePose.WALK_1 -> sheet.walkA to 0f
        SpritePose.WALK_2 -> sheet.idle to -0.55f
        SpritePose.WALK_3 -> sheet.walkB to 0f
        SpritePose.ATTACK_WINDUP -> sheet.cast to -0.35f
        SpritePose.ATTACK_STRIKE -> sheet.attack to 0f
        SpritePose.CAST_CHARGE -> sheet.cast to -0.65f
        SpritePose.CAST_RELEASE -> sheet.attack to -0.25f
        SpritePose.GUARD_HURT -> (listOf(emptyRow, emptyRow) + sheet.idle.dropLast(2)) to 0.65f
        SpritePose.VICTORY_A -> sheet.cast to -1.15f
        SpritePose.VICTORY_B -> sheet.idle to 0f
        SpritePose.LIMIT_BREAK -> sheet.attack to -0.85f
        SpritePose.DEFEATED -> sheet.ko to 0f
    }

    val rimColor = when (resolvedPose) {
        SpritePose.LIMIT_BREAK -> Color(0xFFFACC15)
        SpritePose.CAST_CHARGE -> palette['M'] ?: Color(0xFF3CE8FF)
        else -> ambientTint
    }
    val cacheKey = "hero_hd_${jobId}_${resolvedPose.name}_${facingLeft}_${rimColor?.value ?: 0L}_$cols"
    val flashKey = "hero_flash_${jobId}_${resolvedPose.name}_${facingLeft}_$cols"

    val bitmap = remember(cacheKey) {
        compileCachedHd2dBitmap(
            cacheKey = cacheKey,
            grid = grid,
            palette = palette,
            cols = cols,
            rows = rows,
            flipHorizontal = facingLeft,
            rimGlowColor = rimColor,
            passes = 2
        )
    }

    val flashBitmap = remember(flashKey, isHurt) {
        if (!isHurt) null
        else compileCachedHd2dBitmap(
            cacheKey = flashKey,
            grid = grid,
            palette = palette,
            cols = cols,
            rows = rows,
            flipHorizontal = facingLeft,
            passes = 2,
            whiteFlash = true
        )
    }

    val capeColor = palette['C'] ?: Color(0xFFEF4444)
    val capeDark = palette['X'] ?: Color(0xFF7F1D1D)
    val magicAccent = palette['M'] ?: Color(0xFF3CE8FF)
    val weaponStyle = weaponStyleForJob(jobId)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // 1. Additive Cast / Limit Break Ground Aura
        if (resolvedPose == SpritePose.LIMIT_BREAK || resolvedPose == SpritePose.CAST_CHARGE || resolvedPose == SpritePose.CAST_RELEASE) {
            val auraCol = if (resolvedPose == SpritePose.LIMIT_BREAK) Color(0xAAFACC15) else magicAccent.copy(alpha = 0.65f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraCol, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.56f),
                    radius = maxOf(w, h) * 0.68f
                ),
                center = Offset(w * 0.5f, h * 0.56f),
                radius = maxOf(w, h) * 0.68f,
                blendMode = BlendMode.Plus
            )
        }

        // 2. Dynamic Flowing Cape / Scarf Behind Unit (when alive)
        if (resolvedPose != SpritePose.DEFEATED) {
            drawDynamicCapeLayer(
                facingLeft = facingLeft,
                pose = resolvedPose,
                flutter = flutter,
                capeColor = capeColor,
                capeDark = capeDark
            )
        }

        // 3. Motion Afterimage Ghost during Attack Strike or Limit Break dash
        if (resolvedPose == SpritePose.ATTACK_STRIKE || resolvedPose == SpritePose.LIMIT_BREAK) {
            val ghostShift = if (facingLeft) w * 0.14f else -w * 0.14f
            withTransform({ translate(left = ghostShift, top = -2f) }) {
                drawCrispSpriteBitmap(
                    bitmap = bitmap,
                    bobYFraction = bobY,
                    drawShadow = false,
                    tintAlpha = 0.34f
                )
            }
        }

        // 4. Main High-Res 144x144 Articulated Sprite Body (+ subtle squash/stretch breathing)
        val breathScaleY = when (resolvedPose) {
            SpritePose.IDLE_B -> 0.97f
            SpritePose.WALK_2, SpritePose.VICTORY_A -> 1.04f
            SpritePose.GUARD_HURT -> 0.93f
            else -> 1f
        }
        val bodyTilt = when (resolvedPose) {
            SpritePose.ATTACK_WINDUP -> if (facingLeft) 9f else -9f
            SpritePose.ATTACK_STRIKE, SpritePose.LIMIT_BREAK -> if (facingLeft) -11f else 11f
            SpritePose.GUARD_HURT -> if (facingLeft) 13f else -13f
            else -> 0f
        }
        withTransform({
            scale(scaleX = 1f, scaleY = breathScaleY, pivot = Offset(w * 0.5f, h * 0.90f))
            if (bodyTilt != 0f) rotate(degrees = bodyTilt, pivot = Offset(w * 0.5f, h * 0.72f))
        }) {
            drawCrispSpriteBitmap(
                bitmap = bitmap,
                bobYFraction = bobY,
                drawShadow = drawShadow && resolvedPose != SpritePose.DEFEATED
            )
            if (flashBitmap != null) {
                drawCrispSpriteBitmap(
                    bitmap = flashBitmap,
                    bobYFraction = bobY,
                    drawShadow = false,
                    tintAlpha = 0.85f
                )
            }
        }

        // 5. Articulated Swinging Weapon / Staff Layer
        if (resolvedPose != SpritePose.DEFEATED) {
            drawArticulatedWeapon(
                jobId = jobId,
                style = weaponStyle,
                pose = resolvedPose,
                facingLeft = facingLeft,
                actionProgress = actionProgress ?: 0f,
                glowColor = magicAccent
            )
        }
    }
}

/**
 * Hero Bust Portrait Medallion for the Ornate Obsidian-Glass Battle HUD.
 * Crops and frames the hero's head, shoulders, helm/hood, and luminous rim accent.
 */
@Composable
fun HeroPortraitAvatar(
    jobId: String,
    isActiveTurn: Boolean = false,
    isLowHp: Boolean = false,
    isDead: Boolean = false,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val illustratedPortraitRes = when (jobId) {
        "onion_knight" -> R.drawable.hero_onion_knight_portrait
        "warrior" -> R.drawable.hero_warrior_portrait
        "white_mage" -> R.drawable.hero_white_mage_portrait
        "black_mage" -> R.drawable.hero_black_mage_portrait
        else -> null
    }

    if (illustratedPortraitRes != null) {
        val borderCol = when {
            isDead -> Color(0xFF475569)
            isLowHp -> Color(0xFFEF4444)
            isActiveTurn -> Color(0xFFFACC15)
            else -> Color(0xAA94A3B8)
        }
        val auraTint = when (jobId) {
            "onion_knight" -> Color(0xFFB91C1C)
            "warrior" -> Color(0xFF1D4ED8)
            "white_mage" -> Color(0xFF047857)
            "black_mage" -> Color(0xFF6B21A8)
            else -> Color(0xFF1E293B)
        }
        val portraitBitmap = ImageBitmap.imageResource(id = illustratedPortraitRes)
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            auraTint.copy(alpha = 0.72f),
                            Color(0xFF070A1B)
                        )
                    )
                )
                .border(if (isActiveTurn) 2.dp else 1.dp, borderCol, RoundedCornerShape(8.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawImage(
                    image = portraitBitmap,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(this.size.width.roundToInt().coerceAtLeast(1), this.size.height.roundToInt().coerceAtLeast(1)),
                    alpha = if (isDead) 0.38f else 1f,
                    filterQuality = FilterQuality.High
                )
            }
        }
        return
    }

    val isHd48 = false
    val cols = if (isHd48) 48 else 36
    val rows = if (isHd48) 48 else 36
    val palette = remember(jobId, isHd48) {
        if (isHd48) PixelHeroDataHd2d.getHdPalette(jobId) else style4HeroPalette(jobId)
    }
    val sheet = remember(jobId, isHd48) {
        if (isHd48) {
            PixelHeroDataHd2d.getSheet(jobId)
        } else {
            when (jobId) {
                "onion_knight", "warrior" -> PixelHeroDataA.getSheet(jobId)
                "monk", "white_mage" -> PixelHeroDataB.getSheet(jobId)
                "black_mage", "dragoon" -> PixelHeroDataC.getSheet(jobId)
                "chronomancer", "runesmith" -> PixelHeroDataD.getSheet(jobId)
                else -> PixelHeroDataE.getSheet(jobId)
            }
        }
    }
    val rim = palette['M'] ?: Color(0xFF3CE8FF)
    val bitmap = remember(jobId, isHd48) {
        compileCachedHd2dBitmap(
            cacheKey = "portrait_${jobId}_$cols",
            grid = sheet.idle,
            palette = palette,
            cols = cols,
            rows = rows,
            flipHorizontal = false,
            rimGlowColor = rim,
            passes = 2
        )
    }

    val borderCol = when {
        isDead -> Color(0xFF475569)
        isLowHp -> Color(0xFFEF4444)
        isActiveTurn -> Color(0xFFFACC15)
        else -> Color(0xAA94A3B8)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        (palette['B'] ?: Color(0xFF1E3A8A)).copy(alpha = 0.72f),
                        Color(0xFF070A1B)
                    )
                )
            )
            .border(if (isActiveTurn) 1.5.dp else 1.dp, borderCol, RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Crop tightly onto head + shoulders (upper 60% of 144x144 sprite)
            val cropW = (bitmap.width * 0.62f).roundToInt()
            val cropH = (bitmap.height * 0.56f).roundToInt()
            val srcX = (bitmap.width * 0.14f).roundToInt()
            val srcY = (bitmap.height * 0.08f).roundToInt()
            drawImage(
                image = bitmap,
                srcOffset = IntOffset(srcX, srcY),
                srcSize = IntSize(cropW, cropH),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(this.size.width.roundToInt().coerceAtLeast(1), this.size.height.roundToInt().coerceAtLeast(1)),
                alpha = if (isDead) 0.38f else 1f,
                filterQuality = FilterQuality.None
            )
        }
    }
}

private fun DrawScope.drawDynamicCapeLayer(
    facingLeft: Boolean,
    pose: SpritePose,
    flutter: Float,
    capeColor: Color,
    capeDark: Color
) {
    val w = size.width
    val h = size.height
    val backDir = if (facingLeft) 1f else -1f
    val speedBoost = when (pose) {
        SpritePose.ATTACK_STRIKE, SpritePose.LIMIT_BREAK -> 1.55f
        SpritePose.WALK_1, SpritePose.WALK_2, SpritePose.WALK_3 -> 1.25f
        else -> 1f
    }
    val wave = sin(flutter * 2f * PI.toFloat()) * w * 0.045f * speedBoost
    val shoulderX = w * (if (facingLeft) 0.56f else 0.44f)
    val shoulderY = h * 0.42f
    val tailX = shoulderX + backDir * (w * 0.24f * speedBoost) + wave
    val hemY = h * 0.80f

    val capePath = Path().apply {
        moveTo(shoulderX, shoulderY)
        lineTo(tailX + backDir * w * 0.06f, shoulderY + h * 0.16f + wave * 0.4f)
        lineTo(tailX, hemY)
        lineTo(shoulderX - backDir * w * 0.04f, hemY - h * 0.04f)
        close()
    }
    drawPath(
        path = capePath,
        brush = Brush.verticalGradient(listOf(capeColor.copy(alpha = 0.90f), capeDark.copy(alpha = 0.95f)))
    )
    drawPath(
        path = capePath,
        color = Color(0xFF0A0514),
        style = Stroke(width = 1.6f)
    )
}

private fun DrawScope.drawArticulatedWeapon(
    jobId: String,
    style: WeaponStyle,
    pose: SpritePose,
    facingLeft: Boolean,
    actionProgress: Float,
    glowColor: Color
) {
    val w = size.width
    val h = size.height
    val dir = if (facingLeft) -1f else 1f
    val pivot = Offset(w * (if (facingLeft) 0.34f else 0.66f), h * 0.54f)

    val angleDeg = when (pose) {
        SpritePose.ATTACK_WINDUP -> dir * -118f
        SpritePose.ATTACK_STRIKE -> dir * (34f + actionProgress * 38f)
        SpritePose.LIMIT_BREAK -> dir * (22f + sin(actionProgress * 14f) * 45f)
        SpritePose.CAST_CHARGE -> dir * -95f
        SpritePose.CAST_RELEASE -> dir * -28f
        SpritePose.VICTORY_A -> dir * -108f
        SpritePose.VICTORY_B -> dir * -72f
        SpritePose.GUARD_HURT -> dir * -42f
        else -> dir * -58f
    }

    val isGlowing = pose in setOf(
        SpritePose.ATTACK_STRIKE, SpritePose.CAST_CHARGE,
        SpritePose.CAST_RELEASE, SpritePose.LIMIT_BREAK
    )

    rotate(degrees = angleDeg, pivot = pivot) {
        val len = when (style) {
            WeaponStyle.HEAVY -> w * 0.52f
            WeaponStyle.STAFF -> w * 0.48f
            WeaponStyle.DUAL -> w * 0.38f
            else -> w * 0.44f
        }
        val tip = Offset(pivot.x + dir * len, pivot.y - len * 0.45f)

        // Crisp dark outline + gleaming steel/staff shaft
        drawLine(Color(0xFF0A0614), pivot, tip, strokeWidth = if (style == WeaponStyle.HEAVY) 7.5f else 5.5f, cap = StrokeCap.Round)
        val bladeFill = when {
            isGlowing -> Color.White
            style == WeaponStyle.STAFF -> Color(0xFFD97706)
            jobId == "shadowblade" -> Color(0xFFC084FC)
            else -> Color(0xFFE2E8F0)
        }
        drawLine(bladeFill, pivot, tip, strokeWidth = if (style == WeaponStyle.HEAVY) 4.2f else 2.8f, cap = StrokeCap.Round)

        // Crossguard / Staff Crystal Tip
        if (style == WeaponStyle.STAFF) {
            drawCircle(glowColor, radius = 5.2f, center = tip)
            drawCircle(Color.White, radius = 2.4f, center = tip)
        } else {
            val guard = Offset(pivot.x + dir * len * 0.18f, pivot.y - len * 0.08f)
            drawLine(Color(0xFFFACC15), Offset(guard.x - 4f, guard.y - 4f), Offset(guard.x + 4f, guard.y + 4f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        }

        // Additive Motion Slash Trail when swinging!
        if (pose == SpritePose.ATTACK_STRIKE || pose == SpritePose.LIMIT_BREAK) {
            drawArc(
                color = glowColor.copy(alpha = 0.72f),
                startAngle = if (facingLeft) 160f else -40f,
                sweepAngle = if (facingLeft) 95f else 95f,
                useCenter = false,
                topLeft = Offset(pivot.x - len * 0.9f, pivot.y - len * 0.9f),
                size = Size(len * 1.8f, len * 1.8f),
                style = Stroke(width = 5f, cap = StrokeCap.Round),
                blendMode = BlendMode.Plus
            )
        }
    }
}

private fun weaponStyleForJob(jobId: String): WeaponStyle = when (jobId) {
    "warrior", "dragoon", "runesmith" -> WeaponStyle.HEAVY
    "monk", "shadowblade" -> WeaponStyle.DUAL
    "white_mage", "black_mage", "starweaver" -> WeaponStyle.STAFF
    else -> WeaponStyle.SWORD
}

private fun style4HeroPalette(jobId: String): Map<Char, Color> {
    val outline = Color(0xFF120A1E)
    val abyss = Color(0xFF05040B)
    val skinHi = Color(0xFFFFE8D2)
    val skin = Color(0xFFFFC494)
    val skinShadow = Color(0xFFD97E54)
    val white = Color(0xFFFFFFFF)
    val steelBright = Color(0xFFF1F5F9)
    val steelMid = Color(0xFF94A3B8)
    val steelDark = Color(0xFF475569)
    val bootDark = Color(0xFF4A2717)
    val bootLight = Color(0xFF854D2F)
    val beltDark = Color(0xFF2C1610)

    val specific = when (jobId) {
        "onion_knight" -> mapOf(
            'l' to Color(0xFFFDA4AF), 'H' to Color(0xFFEA580C), 'h' to Color(0xFF9A3412),
            'L' to Color(0xFFF87171), 'B' to Color(0xFFDC2626), 'b' to Color(0xFF991B1B), 'v' to Color(0xFF5C1111),
            'a' to Color(0xFFFEF08A), 'A' to Color(0xFFEAB308), 'd' to Color(0xFF92400E),
            'C' to Color(0xFFEF4444), 'c' to Color(0xFFB91C1C), 'X' to Color(0xFF7F1D1D),
            'M' to Color(0xFF38BDF8), 'E' to Color(0xFF1E3A8A)
        )
        "warrior" -> mapOf(
            'l' to Color(0xFFFEF08A), 'H' to Color(0xFFEAB308), 'h' to Color(0xFFA16207),
            'L' to Color(0xFF60A5FA), 'B' to Color(0xFF2563EB), 'b' to Color(0xFF1D4ED8), 'v' to Color(0xFF1E295B),
            'a' to Color(0xFFFEF08A), 'A' to Color(0xFFF59E0B), 'd' to Color(0xFF92400E),
            'C' to Color(0xFFEF4444), 'c' to Color(0xFFB91C1C), 'X' to Color(0xFF7F1D1D),
            'M' to Color(0xFF38BDF8), 'E' to Color(0xFF1E3A8A)
        )
        "monk" -> mapOf(
            'l' to Color(0xFFB45309), 'H' to Color(0xFF78350F), 'h' to Color(0xFF451A03),
            'L' to Color(0xFFFDBA74), 'B' to Color(0xFFEA580C), 'b' to Color(0xFFC2410C), 'v' to Color(0xFF7C2D12),
            'a' to Color(0xFFFDE047), 'A' to Color(0xFFD97706), 'd' to Color(0xFF78350F),
            'C' to Color(0xFFEF4444), 'c' to Color(0xFFDC2626), 'X' to Color(0xFF7F1D1D),
            'M' to Color(0xFF3CE8FF), 'E' to Color(0xFF29140E)
        )
        "white_mage" -> mapOf(
            'l' to Color(0xFFFEF08A), 'H' to Color(0xFFEAB308), 'h' to Color(0xFFA16207),
            'L' to Color(0xFFFFFFFF), 'B' to Color(0xFFF1F5F9), 'b' to Color(0xFFCBD5E1), 'v' to Color(0xFF94A3B8),
            'a' to Color(0xFFFDE047), 'A' to Color(0xFFD97706), 'd' to Color(0xFF78350F),
            'C' to Color(0xFFEF4444), 'c' to Color(0xFFDC2626), 'X' to Color(0xFF7F1D1D),
            'M' to Color(0xFF34D399), 'E' to Color(0xFF0F766E)
        )
        "black_mage" -> mapOf(
            'l' to Color(0xFFFEF9C3), 'H' to Color(0xFFFACC15), 'h' to Color(0xFFA16207),
            'L' to Color(0xFF60A5FA), 'B' to Color(0xFF2563EB), 'b' to Color(0xFF1D4ED8), 'v' to Color(0xFF172554),
            'a' to Color(0xFFFEF08A), 'A' to Color(0xFFEAB308), 'd' to Color(0xFF854D0E),
            'C' to Color(0xFF3B82F6), 'c' to Color(0xFF1E40AF), 'X' to Color(0xFF1E1B4B),
            'M' to Color(0xFF3CE8FF), 'E' to Color(0xFFFACC15)
        )
        "dragoon" -> mapOf(
            'l' to Color(0xFFBAE6FD), 'H' to Color(0xFF38BDF8), 'h' to Color(0xFF1E40AF),
            'L' to Color(0xFF60A5FA), 'B' to Color(0xFF1D4ED8), 'b' to Color(0xFF1E3A8A), 'v' to Color(0xFF0F172A),
            'a' to Color(0xFFE0F2FE), 'A' to Color(0xFF7DD3FC), 'd' to Color(0xFF0369A1),
            'C' to Color(0xFF3B82F6), 'c' to Color(0xFF1E3A8A), 'X' to Color(0xFF0F172A),
            'M' to Color(0xFF3CE8FF), 'E' to Color(0xFFFACC15)
        )
        "chronomancer" -> mapOf(
            'l' to Color(0xFFFFFFFF), 'H' to Color(0xFFDC2626), 'h' to Color(0xFF7F1D1D),
            'L' to Color(0xFFF87171), 'B' to Color(0xFFB91C1C), 'b' to Color(0xFF7F1D1D), 'v' to Color(0xFF450A0A),
            'a' to Color(0xFFFEF08A), 'A' to Color(0xFFFACC15), 'd' to Color(0xFF92400E),
            'C' to Color(0xFF9333EA), 'c' to Color(0xFF6B21A8), 'X' to Color(0xFF3B0764),
            'M' to Color(0xFF3CE8FF), 'E' to Color(0xFF1E293B)
        )
        "runesmith" -> mapOf(
            'l' to Color(0xFFE2E8F0), 'H' to Color(0xFF64748B), 'h' to Color(0xFF334155),
            'L' to Color(0xFFF59E0B), 'B' to Color(0xFFB45309), 'b' to Color(0xFF78350F), 'v' to Color(0xFF451A03),
            'a' to Color(0xFFA5F3FC), 'A' to Color(0xFF06B6D4), 'd' to Color(0xFF155E75),
            'C' to Color(0xFF94A3B8), 'c' to Color(0xFF475569), 'X' to Color(0xFF1E293B),
            'M' to Color(0xFF3CE8FF), 'E' to Color(0xFF0F172A)
        )
        "starweaver" -> mapOf(
            'l' to Color(0xFFA7F3D0), 'H' to Color(0xFF34D399), 'h' to Color(0xFF047857),
            'L' to Color(0xFFC084FC), 'B' to Color(0xFF7C3AED), 'b' to Color(0xFF5B21B6), 'v' to Color(0xFF2E1065),
            'a' to Color(0xFFFEF08A), 'A' to Color(0xFFFACC15), 'd' to Color(0xFF92400E),
            'C' to Color(0xFFF9A8D4), 'c' to Color(0xFFEC4899), 'X' to Color(0xFF831843),
            'M' to Color(0xFFF472B6), 'E' to Color(0xFF312E81)
        )
        else -> mapOf(
            'l' to Color(0xFF818CF8), 'H' to Color(0xFF3730A3), 'h' to Color(0xFF1E1B4B),
            'L' to Color(0xFF475569), 'B' to Color(0xFF1E293B), 'b' to Color(0xFF0F172A), 'v' to Color(0xFF060812),
            'a' to Color(0xFFE9D5FF), 'A' to Color(0xFFA855F7), 'd' to Color(0xFF581C87),
            'C' to Color(0xFFEF4444), 'c' to Color(0xFFB91C1C), 'X' to Color(0xFF7F1D1D),
            'M' to Color(0xFFE879F9), 'E' to Color(0xFFFACC15)
        )
    }

    return specific + mapOf(
        'O' to outline,
        'o' to outline,
        'K' to abyss,
        'q' to skinHi,
        'S' to skin,
        's' to skinShadow,
        'e' to Color(0xFF7A3824),
        'T' to Color(0xFFF8FAFC),
        'G' to white,
        'w' to steelBright,
        'W' to steelMid,
        'z' to steelDark,
        'P' to bootDark,
        'p' to bootLight,
        'Z' to beltDark
    )
}

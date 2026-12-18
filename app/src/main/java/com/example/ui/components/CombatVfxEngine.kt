package com.example.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ElementType
import com.example.model.WeaponStyle
import com.example.ui.theme.RoyalGold
import com.example.viewmodel.BattleActionEvent
import com.example.viewmodel.BattleActionKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val AGSL_ENERGY_RIPPLE_SRC = """
uniform float2 uCenter;
uniform float uRadius;
uniform float uProgress;
uniform float4 uColor;

half4 main(float2 fragCoord) {
    float d = distance(fragCoord, uCenter);
    float ringPos = uRadius * (0.18 + uProgress * 0.85);
    float bandWidth = max(12.0, uRadius * 0.20);
    float ring = exp(-pow((d - ringPos) / bandWidth, 2.0));
    float core = exp(-d / max(18.0, uRadius * 0.32)) * (1.0 - uProgress);
    float fade = clamp(1.0 - uProgress, 0.0, 1.0);
    float intensity = (ring * 0.85 + core * 0.70) * fade;
    return half4(uColor.rgb * intensity, intensity * uColor.a);
}
"""

/**
 * 2-Stage HD-2D Shader Magic & Weapon VFX Engine:
 * - Stage 1 (0.00..0.30): Rotating Caster Arcane Sigil + converging additive mana sparks
 * - Stage 2 (0.24..1.00):
 *     * AGSL RuntimeShader radial shockwave bloom on API 33+ (additive gradient fallback API 24-32)
 *     * Perspective-squashed Ground Scorch / Frost / Arcane Decal beneath targets
 *     * Tapered weapon slash ribbons, multi-branch lightning, crystalline ice spires, flame plumes
 *     * Eidolon Summon & Limit Break dramatic banners
 */
@Composable
fun BattleVfxOverlay(
    event: BattleActionEvent,
    progress: Float,
    animFrame: Int,
    modifier: Modifier = Modifier,
    targetPosition: Offset? = null
) {
    if (progress <= 0f || progress >= 1f || event.kind == BattleActionKind.NONE) return

    val runtimeShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(AGSL_ENERGY_RIPPLE_SRC) }.getOrNull()
        } else null
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val leftCenter = Offset(size.width * 0.26f, size.height * 0.56f)
            val rightCenter = Offset(size.width * 0.74f, size.height * 0.58f)

            val targetIsEnemies = event.kind in setOf(
                BattleActionKind.ATTACK,
                BattleActionKind.SKILL_OFFENSE,
                BattleActionKind.MAGIC_OFFENSE,
                BattleActionKind.SUMMON,
                BattleActionKind.LIMIT_BREAK
            )
            val focus = targetPosition ?: if (targetIsEnemies) leftCenter else rightCenter
            val origin = if (targetIsEnemies) rightCenter else leftCenter
            val elemColor = elementVfxColor(event.element)

            // Stage 1: Caster Arcane Sigil Charge on magic, heals, buffs, summons, limits
            val showsCasterSigil = event.kind in setOf(
                BattleActionKind.MAGIC_OFFENSE,
                BattleActionKind.SKILL_HEAL,
                BattleActionKind.SKILL_BUFF,
                BattleActionKind.SUMMON,
                BattleActionKind.LIMIT_BREAK,
                BattleActionKind.ENEMY_SPECIAL
            )
            if (showsCasterSigil && progress < 0.45f) {
                val sigilCenter = Offset(origin.x, origin.y + size.height * 0.08f)
                val sigilProg = (progress / 0.45f).coerceIn(0f, 1f)
                drawCasterArcaneSigil(
                    center = sigilCenter,
                    progress = sigilProg,
                    color = if (event.kind == BattleActionKind.LIMIT_BREAK) RoyalGold else elemColor
                )
            }

            // Stage 2: Impact Choreography (0.22..1.00 for spells/summons, immediate for melee)
            val stage2Prog = if (showsCasterSigil) {
                ((progress - 0.18f) / 0.82f).coerceIn(0f, 1f)
            } else {
                progress
            }

            if (stage2Prog > 0f) {
                // Perspective Ground Decal (scorch/frost/rune footprint under target)
                if (event.kind != BattleActionKind.DEFEND) {
                    drawGroundImpactDecal(
                        center = Offset(focus.x, focus.y + size.height * 0.11f),
                        progress = stage2Prog,
                        color = elemColor,
                        spread = if (event.targetAllEnemies || event.targetAllAllies) 1.35f else 1f
                    )
                }

                // AGSL Shader Shockwave Ripple on major impacts & spells
                val useShaderPulse = event.kind in setOf(
                    BattleActionKind.MAGIC_OFFENSE,
                    BattleActionKind.SUMMON,
                    BattleActionKind.LIMIT_BREAK,
                    BattleActionKind.BOSS_PHASE_SHIFT,
                    BattleActionKind.ENEMY_SPECIAL
                ) || event.isCritical || event.weaponStyle == WeaponStyle.HEAVY

                if (useShaderPulse) {
                    drawShockwaveShaderBloom(
                        runtimeShader = runtimeShader,
                        center = focus,
                        radius = size.minDimension * if (event.kind == BattleActionKind.SUMMON || event.kind == BattleActionKind.LIMIT_BREAK) 0.44f else 0.30f,
                        progress = stage2Prog,
                        color = if (event.kind == BattleActionKind.LIMIT_BREAK) RoyalGold else elemColor
                    )
                }

                when (event.kind) {
                    BattleActionKind.ATTACK -> {
                        drawWeaponStyleVfx(event.weaponStyle, origin, focus, stage2Prog, elemColor, isCrit = event.isCritical)
                    }
                    BattleActionKind.SKILL_OFFENSE -> {
                        drawWeaponStyleVfx(event.weaponStyle, origin, focus, stage2Prog, elemColor, isCrit = event.isCritical)
                        if (event.element != ElementType.NONE) {
                            drawElementMagicVfx(event.element, focus, stage2Prog * 0.92f, spreadScale = 0.88f)
                        }
                    }
                    BattleActionKind.MAGIC_OFFENSE, BattleActionKind.ENEMY_SPECIAL -> {
                        val magicTarget = if (event.kind == BattleActionKind.ENEMY_SPECIAL) rightCenter else leftCenter
                        drawElementMagicVfx(
                            if (event.element == ElementType.NONE) ElementType.DARK else event.element,
                            magicTarget,
                            stage2Prog,
                            spreadScale = if (event.targetAllEnemies || event.targetAllAllies) 1.36f else 1.04f
                        )
                    }
                    BattleActionKind.ENEMY_ATTACK -> {
                        drawWeaponStyleVfx(event.weaponStyle, leftCenter, rightCenter, stage2Prog, Color(0xFFF43F5E), isCrit = false)
                    }
                    BattleActionKind.SKILL_HEAL, BattleActionKind.ITEM -> {
                        drawHealingVfx(rightCenter, stage2Prog, allAllies = event.targetAllAllies)
                    }
                    BattleActionKind.SKILL_BUFF, BattleActionKind.DEFEND -> {
                        drawBuffShieldVfx(rightCenter, stage2Prog, elemColor)
                    }
                    BattleActionKind.LIMIT_BREAK -> {
                        drawLimitBreakVfx(focus, stage2Prog, elemColor)
                    }
                    BattleActionKind.SUMMON -> {
                        drawSummonFinishVfx(leftCenter, stage2Prog, elemColor)
                    }
                    BattleActionKind.BOSS_PHASE_SHIFT -> {
                        drawBossPhaseShockwave(leftCenter, stage2Prog)
                    }
                    BattleActionKind.NONE -> Unit
                }
            }
        }

        // Summon Eidolon Cinematic Entrance Sprite & Ornate Nameplate Banner
        if (event.kind == BattleActionKind.SUMMON && event.summonId != null) {
            val scale = when {
                progress < 0.25f -> 0.55f + (progress / 0.25f) * 0.55f
                progress < 0.80f -> 1.12f
                else -> 1.12f + ((progress - 0.80f) / 0.20f) * 0.26f
            }
            val alpha = when {
                progress < 0.14f -> progress / 0.14f
                progress > 0.82f -> (1f - progress) / 0.18f
                else -> 1f
            }.coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.alpha(alpha)
                ) {
                    SummonEidolonSprite(
                        summonId = event.summonId,
                        frame = animFrame,
                        size = 176.dp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xD8050816), RoundedCornerShape(4.dp))
                            .border(1.5.dp, elementVfxColor(event.element), RoundedCornerShape(4.dp))
                            .padding(horizontal = 16.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = event.actionLabel.uppercase(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                shadow = Shadow(Color.Black, Offset(2f, 2f), 0f)
                            ),
                            color = RoyalGold
                        )
                    }
                }
            }
        }

        // Limit Break Cut-in Banner
        if (event.kind == BattleActionKind.LIMIT_BREAK) {
            val slideIn = (1f - (progress * 3.6f).coerceAtMost(1f))
            val fadeOut = if (progress > 0.78f) ((1f - progress) / 0.22f).coerceIn(0f, 1f) else 1f
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 50.dp)
                    .graphicsLayer {
                        translationX = slideIn * 240f
                        alpha = fadeOut
                    }
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0x00070B1E), Color(0xEE1E1B4B), Color(0xEE78350F), Color(0x00070B1E))
                        )
                    )
                    .border(1.dp, RoyalGold, RoundedCornerShape(2.dp))
                    .padding(horizontal = 26.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "LIMIT BREAK · ${event.actionLabel.uppercase()}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(Color.Black, Offset(2f, 2f), 0f)
                    ),
                    color = RoyalGold
                )
            }
        }
    }
}

/**
 * Dramatic Crystal-Shatter Screen Entry Overlay triggered for the first ~620ms of each battle.
 */
@Composable
fun CrystalBattleTransitionOverlay(
    progress: Float,
    isBoss: Boolean,
    modifier: Modifier = Modifier
) {
    if (progress >= 1f) return
    Canvas(modifier = modifier) {
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val tint = if (isBoss) Color(0xFFE11D48) else Color(0xFF3CE8FF)
        if (progress < 0.28f) {
            drawRect(Color.White.copy(alpha = (1f - progress / 0.28f) * 0.75f))
        }
        val shards = 12
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        for (i in 0 until shards) {
            val angle = (i / shards.toFloat()) * 2f * PI.toFloat()
            val dist = progress * size.maxDimension * 0.72f
            val sx = cx + cos(angle) * dist
            val sy = cy + sin(angle) * dist
            val shardSize = size.minDimension * 0.16f * (1f - progress * 0.5f)
            val path = Path().apply {
                moveTo(sx, sy - shardSize)
                lineTo(sx + shardSize * 0.58f, sy)
                lineTo(sx, sy + shardSize)
                lineTo(sx - shardSize * 0.58f, sy)
                close()
            }
            drawPath(path, tint.copy(alpha = alpha * 0.65f), blendMode = BlendMode.Plus)
            drawPath(path, Color.White.copy(alpha = alpha * 0.85f), style = Stroke(width = 2.5f))
        }
    }
}

private fun DrawScope.drawCasterArcaneSigil(
    center: Offset,
    progress: Float,
    color: Color
) {
    val alpha = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
    val maxR = size.minDimension * 0.15f
    val r = maxR * (0.45f + progress * 0.55f)
    val sigilColor = if (color == Color.White) Color(0xFF3CE8FF) else color

    rotate(degrees = progress * 140f, pivot = center) {
        // Perspective-tilted arcane magic floor ring
        drawOval(
            color = sigilColor.copy(alpha = alpha * 0.85f),
            topLeft = Offset(center.x - r, center.y - r * 0.45f),
            size = Size(r * 2f, r * 0.90f),
            style = Stroke(width = 4f),
            blendMode = BlendMode.Plus
        )
        drawOval(
            color = Color.White.copy(alpha = alpha * 0.75f),
            topLeft = Offset(center.x - r * 0.68f, center.y - r * 0.30f),
            size = Size(r * 1.36f, r * 0.60f),
            style = Stroke(width = 2f),
            blendMode = BlendMode.Plus
        )
    }
    // Converging rising mana motes around caster
    for (i in 0..7) {
        val ang = (i / 8f) * 2f * PI.toFloat() + progress * 3f
        val dist = r * (1.1f - progress * 0.5f)
        val mx = center.x + cos(ang) * dist
        val my = center.y + sin(ang) * dist * 0.45f - progress * 44f
        drawCircle(
            color = sigilColor.copy(alpha = alpha),
            radius = 4.5f,
            center = Offset(mx, my),
            blendMode = BlendMode.Plus
        )
    }
}

private fun DrawScope.drawGroundImpactDecal(
    center: Offset,
    progress: Float,
    color: Color,
    spread: Float
) {
    val alpha = (1f - progress).coerceIn(0f, 1f) * 0.65f
    val rx = size.minDimension * 0.20f * spread * (0.5f + progress * 0.65f)
    val ry = rx * 0.42f
    val tint = if (color == Color.White) Color(0xFF94A3B8) else color

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(tint.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = rx
        ),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        blendMode = BlendMode.Plus
    )
    drawOval(
        color = Color.White.copy(alpha = alpha * 0.55f),
        topLeft = Offset(center.x - rx * 0.72f, center.y - ry * 0.72f),
        size = Size(rx * 1.44f, ry * 1.44f),
        style = Stroke(width = 2.5f),
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.drawShockwaveShaderBloom(
    runtimeShader: RuntimeShader?,
    center: Offset,
    radius: Float,
    progress: Float,
    color: Color
) {
    val tint = if (color == Color.White) Color(0xFF3CE8FF) else color
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runtimeShader != null) {
        applyAgslRippleUniforms(runtimeShader, center, radius, progress, tint)
        drawCircle(
            brush = ShaderBrush(runtimeShader),
            radius = radius * 1.15f,
            center = center,
            blendMode = BlendMode.Plus
        )
    } else {
        // Rich multi-ring additive bloom fallback for API 24-32
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val waveR = radius * (0.20f + progress * 0.85f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = alpha * 0.65f), tint.copy(alpha = alpha * 0.45f), Color.Transparent),
                center = center,
                radius = waveR
            ),
            radius = waveR,
            center = center,
            blendMode = BlendMode.Plus
        )
        drawCircle(
            color = tint.copy(alpha = alpha * 0.75f),
            radius = waveR,
            center = center,
            style = Stroke(width = 10f * alpha),
            blendMode = BlendMode.Plus
        )
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun applyAgslRippleUniforms(
    shader: RuntimeShader,
    center: Offset,
    radius: Float,
    progress: Float,
    color: Color
) {
    shader.setFloatUniform("uCenter", center.x, center.y)
    shader.setFloatUniform("uRadius", radius)
    shader.setFloatUniform("uProgress", progress.coerceIn(0f, 1f))
    shader.setFloatUniform("uColor", color.red, color.green, color.blue, 0.92f)
}

private fun DrawScope.drawWeaponStyleVfx(
    style: WeaponStyle,
    origin: Offset,
    target: Offset,
    progress: Float,
    accent: Color,
    isCrit: Boolean
) {
    val alpha = (1f - progress * 0.85f).coerceIn(0f, 1f)
    val radius = size.minDimension * 0.21f
    val bladeColor = if (accent == Color.White) Color(0xFF3CE8FF) else accent

    when (style) {
        WeaponStyle.SWORD -> {
            val sweep = (progress * 165f).coerceAtMost(148f)
            // Outer additive glow crescent + crisp white blade arc
            drawArc(
                color = bladeColor.copy(alpha = alpha),
                startAngle = -60f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(target.x - radius, target.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = if (isCrit) 20f else 14f, cap = StrokeCap.Round),
                blendMode = BlendMode.Plus
            )
            drawArc(
                color = Color.White.copy(alpha = alpha),
                startAngle = -48f,
                sweepAngle = sweep * 0.88f,
                useCenter = false,
                topLeft = Offset(target.x - radius * 0.92f, target.y - radius * 0.92f),
                size = Size(radius * 1.84f, radius * 1.84f),
                style = Stroke(width = 6f, cap = StrokeCap.Round),
                blendMode = BlendMode.Plus
            )
            drawImpactSparks(target, progress, Color(0xFFFEF08A), count = if (isCrit) 14 else 8)
        }
        WeaponStyle.HEAVY -> {
            val waveR = radius * (0.35f + progress * 1.45f)
            drawCircle(
                color = bladeColor.copy(alpha = alpha * 0.85f),
                radius = waveR,
                center = target,
                style = Stroke(width = 16f * (1f - progress * 0.6f)),
                blendMode = BlendMode.Plus
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFEF08A).copy(alpha = alpha), Color.Transparent),
                    center = target,
                    radius = waveR * 0.72f
                ),
                center = target,
                radius = waveR * 0.72f,
                blendMode = BlendMode.Plus
            )
            for (i in 0..7) {
                val ang = (i / 8f) * 2f * PI.toFloat()
                val len = radius * (0.4f + progress * 1.15f)
                drawLine(
                    color = Color.White.copy(alpha = alpha),
                    start = target,
                    end = Offset(target.x + cos(ang) * len, target.y + sin(ang) * len),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus
                )
            }
        }
        WeaponStyle.DUAL -> {
            val p1 = (progress * 1.65f).coerceIn(0f, 1f)
            val p2 = ((progress - 0.22f) * 1.65f).coerceIn(0f, 1f)
            if (p1 > 0f) {
                drawLine(
                    color = Color(0xFFE879F9).copy(alpha = alpha),
                    start = Offset(target.x - radius, target.y - radius),
                    end = Offset(target.x - radius + radius * 2f * p1, target.y - radius + radius * 2f * p1),
                    strokeWidth = 14f,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus
                )
            }
            if (p2 > 0f) {
                drawLine(
                    color = Color.White.copy(alpha = alpha),
                    start = Offset(target.x + radius, target.y - radius),
                    end = Offset(target.x + radius - radius * 2f * p2, target.y - radius + radius * 2f * p2),
                    strokeWidth = 12f,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Plus
                )
            }
            drawImpactSparks(target, progress, Color(0xFF3CE8FF), count = 12)
        }
        WeaponStyle.RANGED -> {
            val flight = (progress * 1.75f).coerceIn(0f, 1f)
            val px = origin.x + (target.x - origin.x) * flight
            val py = origin.y + (target.y - origin.y) * flight - sin(flight * PI.toFloat()) * 28f
            drawLine(
                color = bladeColor.copy(alpha = alpha),
                start = Offset(origin.x + (target.x - origin.x) * maxOf(0f, flight - 0.25f), py),
                end = Offset(px, py),
                strokeWidth = 10f,
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )
            drawCircle(Color.White.copy(alpha = alpha), radius = 11f, center = Offset(px, py), blendMode = BlendMode.Plus)
            if (progress > 0.42f) {
                drawImpactSparks(target, (progress - 0.42f) / 0.58f, bladeColor, count = 10)
            }
        }
        WeaponStyle.STAFF -> {
            drawCircle(
                color = Color(0xFF3CE8FF).copy(alpha = alpha),
                radius = radius * (0.4f + progress),
                center = target,
                style = Stroke(width = 7f),
                blendMode = BlendMode.Plus
            )
            drawImpactSparks(target, progress, Color.White, count = 8)
        }
    }
}

private fun DrawScope.drawElementMagicVfx(
    element: ElementType,
    center: Offset,
    progress: Float,
    spreadScale: Float
) {
    val alpha = (1f - progress * 0.84f).coerceIn(0f, 1f)
    val radius = size.minDimension * 0.25f * spreadScale

    when (element) {
        ElementType.FIRE -> {
            val fireR = radius * (0.35f + progress * 1.2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = alpha),
                        Color(0xFFFEF08A).copy(alpha = alpha * 0.92f),
                        Color(0xFFF97316).copy(alpha = alpha * 0.72f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = fireR
                ),
                center = center,
                radius = fireR,
                blendMode = BlendMode.Plus
            )
            for (i in 0..9) {
                val ang = (i / 10f) * 2f * PI.toFloat() + progress * 2.1f
                val dist = fireR * 0.76f
                val fx = center.x + cos(ang) * dist
                val fy = center.y + sin(ang) * dist - progress * 28f
                drawCircle(
                    Color(0xFFEF4444).copy(alpha = alpha * 0.88f),
                    radius = 16f * (1f - progress * 0.4f),
                    center = Offset(fx, fy),
                    blendMode = BlendMode.Plus
                )
            }
        }
        ElementType.ICE -> {
            val ringR = radius * (0.4f + progress)
            drawCircle(Color(0xFFBAE6FD).copy(alpha = alpha * 0.8f), radius = ringR, center = center, style = Stroke(width = 6f), blendMode = BlendMode.Plus)
            for (i in 0..6) {
                val ang = (i / 7f) * 2f * PI.toFloat()
                val dist = radius * 0.68f * progress
                val sx = center.x + cos(ang) * dist
                val sy = center.y + sin(ang) * dist
                val shardH = 42f * (1f - progress * 0.25f)
                val shard = Path().apply {
                    moveTo(sx, sy - shardH)
                    lineTo(sx + 14f, sy)
                    lineTo(sx, sy + shardH * 0.55f)
                    lineTo(sx - 14f, sy)
                    close()
                }
                drawPath(shard, Color(0xFF38BDF8).copy(alpha = alpha * 0.88f), blendMode = BlendMode.Plus)
                drawPath(shard, Color.White.copy(alpha = alpha), style = Stroke(width = 2.5f))
            }
        }
        ElementType.LIGHTNING -> {
            for (bolt in 0..3) {
                val startX = center.x + (bolt - 1.5f) * 42f
                var prev = Offset(startX, 0f)
                val segs = 7
                for (s in 1..segs) {
                    val t = s / segs.toFloat()
                    val jitter = if (s == segs) 0f else (if ((s + bolt) % 2 == 0) 26f else -26f)
                    val next = Offset(center.x + (startX - center.x) * (1f - t) + jitter, center.y * t + 20f * t)
                    drawLine(Color(0xFF38BDF8).copy(alpha = alpha * 0.78f), prev, next, strokeWidth = 15f, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                    drawLine(Color(0xFFFEF08A).copy(alpha = alpha), prev, next, strokeWidth = 5f, cap = StrokeCap.Round, blendMode = BlendMode.Plus)
                    prev = next
                }
            }
            drawCircle(Color(0xFFFEF08A).copy(alpha = alpha * 0.8f), radius = radius * 0.52f * (1f - progress * 0.4f), center = center, blendMode = BlendMode.Plus)
        }
        ElementType.WIND -> {
            for (ring in 0..2) {
                val r = radius * (0.4f + ring * 0.28f + progress * 0.35f)
                drawArc(
                    color = Color(0xFF4ADE80).copy(alpha = alpha),
                    startAngle = progress * 500f + ring * 110f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 9f, cap = StrokeCap.Round),
                    blendMode = BlendMode.Plus
                )
            }
            drawImpactSparks(center, progress, Color(0xFFA7F3D0), count = 12)
        }
        ElementType.EARTH -> {
            for (i in -2..2) {
                val rx = center.x + i * 30f
                val h = (68f - abs(i) * 12f) * sin(progress * PI.toFloat()).coerceAtLeast(0.15f)
                val rock = Path().apply {
                    moveTo(rx - 18f, center.y + 30f)
                    lineTo(rx - 4f, center.y + 30f - h)
                    lineTo(rx + 18f, center.y + 30f)
                    close()
                }
                drawPath(rock, Color(0xFFB45309).copy(alpha = alpha))
                drawPath(rock, Color(0xFFF59E0B).copy(alpha = alpha), style = Stroke(width = 3f))
            }
            drawImpactSparks(center, progress, Color(0xFFD97706), count = 12)
        }
        ElementType.HOLY -> {
            val beamW = radius * (1.05f - progress * 0.45f)
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color(0xFFFEF08A).copy(alpha = alpha), Color.White.copy(alpha = alpha), Color(0xFFFEF08A).copy(alpha = alpha), Color.Transparent),
                    startX = center.x - beamW,
                    endX = center.x + beamW
                ),
                topLeft = Offset(center.x - beamW, 0f),
                size = Size(beamW * 2f, center.y + 46f),
                blendMode = BlendMode.Plus
            )
            drawCircle(Color.White.copy(alpha = alpha), radius = radius * (0.3f + progress), center = center, style = Stroke(width = 7f), blendMode = BlendMode.Plus)
        }
        ElementType.DARK, ElementType.ASTRAL -> {
            val coreR = radius * (1.18f - progress * 0.7f).coerceAtLeast(0.2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF050214).copy(alpha = alpha), Color(0xFF9333EA).copy(alpha = alpha * 0.85f), Color.Transparent),
                    center = center,
                    radius = coreR * 1.45f
                ),
                center = center,
                radius = coreR * 1.45f
            )
            drawCircle(
                color = Color(0xFFE879F9).copy(alpha = alpha),
                radius = radius * (0.3f + progress * 1.15f),
                center = center,
                style = Stroke(width = 8f),
                blendMode = BlendMode.Plus
            )
        }
        ElementType.NONE -> drawImpactSparks(center, progress, Color.White, count = 10)
    }
}

private fun DrawScope.drawHealingVfx(center: Offset, progress: Float, allAllies: Boolean) {
    val alpha = (1f - progress * 0.8f).coerceIn(0f, 1f)
    val spread = if (allAllies) size.height * 0.34f else size.minDimension * 0.16f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xAA34D399).copy(alpha = alpha * 0.7f), Color.Transparent),
            center = center,
            radius = spread * 1.45f
        ),
        center = center,
        radius = spread * 1.45f,
        blendMode = BlendMode.Plus
    )
    for (i in 0..13) {
        val sx = center.x + ((i - 6.5f) * 18f)
        val sy = center.y + spread * 0.6f - progress * spread * 1.95f - (i % 3) * 16f
        drawCircle(Color(0xFF34D399).copy(alpha = alpha), radius = 6f, center = Offset(sx, sy), blendMode = BlendMode.Plus)
        drawCircle(Color.White.copy(alpha = alpha), radius = 2.5f, center = Offset(sx, sy), blendMode = BlendMode.Plus)
    }
}

private fun DrawScope.drawBuffShieldVfx(center: Offset, progress: Float, accent: Color) {
    val alpha = (1f - progress * 0.85f).coerceIn(0f, 1f)
    val r = size.minDimension * (0.14f + progress * 0.13f)
    drawCircle(color = accent.copy(alpha = alpha), radius = r, center = center, style = Stroke(width = 7f), blendMode = BlendMode.Plus)
    drawCircle(color = Color.White.copy(alpha = alpha * 0.8f), radius = r * 0.75f, center = center, style = Stroke(width = 3f), blendMode = BlendMode.Plus)
}

private fun DrawScope.drawLimitBreakVfx(center: Offset, progress: Float, accent: Color) {
    val alpha = (1f - progress * 0.75f).coerceIn(0f, 1f)
    val r = size.minDimension * (0.20f + progress * 0.34f)
    for (i in 0..17) {
        val ang = (i / 18f) * 2f * PI.toFloat() + progress * 2.5f
        drawLine(
            color = if (i % 2 == 0) RoyalGold.copy(alpha = alpha) else accent.copy(alpha = alpha),
            start = Offset(center.x + cos(ang) * r * 0.3f, center.y + sin(ang) * r * 0.3f),
            end = Offset(center.x + cos(ang) * r * 1.95f, center.y + sin(ang) * r * 1.95f),
            strokeWidth = 7f,
            cap = StrokeCap.Round,
            blendMode = BlendMode.Plus
        )
    }
    drawElementMagicVfx(ElementType.HOLY, center, progress, spreadScale = 1.2f)
    drawWeaponStyleVfx(WeaponStyle.DUAL, center, center, progress, RoyalGold, isCrit = true)
}

private fun DrawScope.drawSummonFinishVfx(center: Offset, progress: Float, accent: Color) {
    val alpha = (1f - (progress - 0.35f).coerceAtLeast(0f) / 0.65f).coerceIn(0f, 1f)
    val ringR = size.minDimension * (0.18f + progress * 0.28f)
    drawCircle(color = accent.copy(alpha = alpha * 0.88f), radius = ringR, center = center, style = Stroke(width = 7f), blendMode = BlendMode.Plus)
    drawCircle(color = RoyalGold.copy(alpha = alpha * 0.78f), radius = ringR * 0.72f, center = center, style = Stroke(width = 3.5f), blendMode = BlendMode.Plus)
    if (progress > 0.30f) {
        val blastProg = ((progress - 0.30f) / 0.70f).coerceIn(0f, 1f)
        drawElementMagicVfx(
            when (accent) {
                Color(0xFFF97316) -> ElementType.FIRE
                Color(0xFF38BDF8) -> ElementType.ICE
                else -> ElementType.ASTRAL
            },
            center,
            blastProg,
            spreadScale = 1.55f
        )
    }
}

private fun DrawScope.drawBossPhaseShockwave(center: Offset, progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val r = size.maxDimension * progress * 0.88f
    drawCircle(
        color = Color(0xFFF43F5E).copy(alpha = alpha),
        radius = r,
        center = center,
        style = Stroke(width = 20f * alpha),
        blendMode = BlendMode.Plus
    )
    drawCircle(
        color = Color(0xFFFACC15).copy(alpha = alpha * 0.78f),
        radius = r * 0.65f,
        center = center,
        style = Stroke(width = 9f * alpha),
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.drawImpactSparks(center: Offset, progress: Float, color: Color, count: Int) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val maxDist = size.minDimension * 0.24f * progress
    for (i in 0 until count) {
        val ang = (i / count.toFloat()) * 2f * PI.toFloat() + 0.3f
        val sx = center.x + cos(ang) * maxDist
        val sy = center.y + sin(ang) * maxDist
        drawCircle(color.copy(alpha = alpha), radius = 4.5f, center = Offset(sx, sy), blendMode = BlendMode.Plus)
    }
}

fun elementVfxColor(element: ElementType): Color = when (element) {
    ElementType.FIRE -> Color(0xFFF97316)
    ElementType.ICE -> Color(0xFF38BDF8)
    ElementType.LIGHTNING -> Color(0xFFFACC15)
    ElementType.WIND -> Color(0xFF4ADE80)
    ElementType.EARTH -> Color(0xFFD97706)
    ElementType.HOLY -> Color(0xFFFEF08A)
    ElementType.DARK -> Color(0xFF9333EA)
    ElementType.ASTRAL -> Color(0xFFE879F9)
    ElementType.NONE -> Color.White
}

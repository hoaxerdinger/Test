package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.GameCatalog
import com.example.model.ElementType
import com.example.model.HeroSave
import com.example.model.ItemCategory
import com.example.model.SkillDefinition
import com.example.model.SummonDefinition
import com.example.model.WeaponStyle
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.BattleActionKind
import com.example.viewmodel.BattleEnemy
import com.example.viewmodel.BattleOutcome
import com.example.viewmodel.BattleState
import com.example.viewmodel.BattleUnit
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class BattleMenuPage {
    MAIN,
    SKILLS,
    MAGIC,
    ITEMS,
    SUMMON
}

private val ObsidianTop = Color(0xD80E1632)
private val ObsidianBottom = Color(0xEB050816)
private val AntiqueGold = Color(0xFFE6BE53)
private val AntiqueGoldDim = Color(0x88D4AF37)

@Composable
fun BattleScreen(
    hero: HeroSave,
    battle: BattleState,
    onSelectEnemy: (Int) -> Unit,
    onSelectAlly: (Int) -> Unit,
    onMenuPausedChanged: (Boolean) -> Unit,
    onAttack: () -> Unit,
    onDefend: () -> Unit,
    onUseSkill: (SkillDefinition) -> Unit,
    onSummon: (SummonDefinition) -> Unit,
    onLimitBreak: () -> Unit,
    onUseItem: (String) -> Unit,
    onFlee: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuPage by remember { mutableStateOf(BattleMenuPage.MAIN) }
    var highlightedCmd by remember { mutableStateOf(0) }

    // Wait-Mode: Pause ATB whenever the player is browsing a sub-menu
    LaunchedEffect(menuPage) {
        onMenuPausedChanged(menuPage != BattleMenuPage.MAIN)
    }

    LaunchedEffect(battle.activeHeroIndex) {
        if (battle.activeHeroIndex < 0) {
            menuPage = BattleMenuPage.MAIN
        }
    }

    if (menuPage != BattleMenuPage.MAIN) {
        BackHandler { menuPage = BattleMenuPage.MAIN }
    }

    val pulse = rememberInfiniteTransition(label = "battle_anim")
    val animTick by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "battle_frame"
    )
    val frame = animTick.toInt() % 2

    // Crystal-Shatter battle intro transition
    val entryProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entryProgress.animateTo(1f, animationSpec = tween(620, easing = FastOutSlowInEasing))
    }

    // Multi-keyframe Action Director choreography controller with Impact Hitstop
    val actionProgress = remember { Animatable(1f) }
    var hitstopActive by remember { mutableStateOf(false) }
    LaunchedEffect(battle.lastAction?.id) {
        val ev = battle.lastAction
        if (ev != null) {
            val totalMs = when (ev.kind) {
                BattleActionKind.SUMMON -> 1360
                BattleActionKind.LIMIT_BREAK -> 1260
                BattleActionKind.ATTACK -> 1150
                BattleActionKind.BOSS_PHASE_SHIFT -> 1060
                BattleActionKind.MAGIC_OFFENSE, BattleActionKind.ENEMY_SPECIAL -> 880
                else -> 760
            }
            val needsHitstop = ev.isCritical ||
                ev.weaponStyle == WeaponStyle.HEAVY ||
                ev.kind == BattleActionKind.LIMIT_BREAK ||
                ev.kind == BattleActionKind.SUMMON

            actionProgress.snapTo(0f)
            if (needsHitstop) {
                val impactStop = if (ev.kind == BattleActionKind.ATTACK) 0.54f else 0.42f
                actionProgress.animateTo(impactStop, animationSpec = tween((totalMs * (impactStop - 0.04f)).toInt(), easing = LinearEasing))
                hitstopActive = true
                delay(70L)
                hitstopActive = false
                actionProgress.animateTo(1f, animationSpec = tween((totalMs * (1f - impactStop - 0.04f)).toInt(), easing = LinearEasing))
            } else {
                actionProgress.animateTo(1f, animationSpec = tween(totalMs, easing = LinearEasing))
            }
        }
    }

    val actProg = actionProgress.value
    val activeAction = battle.lastAction
    val isActing = activeAction != null && actProg < 1f
    val isBasicAttack = activeAction?.kind == BattleActionKind.ATTACK

    // Action Director Camera Dolly Zoom, Pan & Impact Recoil Shake
    val targetZoom = when {
        !isActing -> 1f
        activeAction?.kind == BattleActionKind.SUMMON -> 1.15f
        activeAction?.kind == BattleActionKind.LIMIT_BREAK -> 1.14f
        activeAction?.kind == BattleActionKind.BOSS_PHASE_SHIFT -> 1.12f
        activeAction?.isCritical == true -> 1.09f
        else -> 1.04f
    }
    val targetPan = when {
        !isActing -> 0f
        activeAction?.kind in setOf(BattleActionKind.ATTACK, BattleActionKind.SKILL_OFFENSE, BattleActionKind.MAGIC_OFFENSE) -> -34f
        activeAction?.kind == BattleActionKind.ENEMY_ATTACK || activeAction?.kind == BattleActionKind.ENEMY_SPECIAL -> 30f
        else -> 0f
    }
    val camZoom by animateFloatAsState(targetZoom, tween(210), label = "cam_zoom")
    val camPan by animateFloatAsState(targetPan, tween(210), label = "cam_pan")

    val shouldShake = isActing && (
        hitstopActive ||
            (isBasicAttack && actProg in 0.50f..0.68f) ||
            (actProg in 0.28f..0.76f && (
                activeAction?.isCritical == true ||
                    activeAction?.weaponStyle == WeaponStyle.HEAVY ||
                    activeAction?.kind == BattleActionKind.LIMIT_BREAK ||
                    activeAction?.kind == BattleActionKind.SUMMON ||
                    activeAction?.kind == BattleActionKind.BOSS_PHASE_SHIFT ||
                    activeAction?.kind == BattleActionKind.ENEMY_SPECIAL
                ))
        )
    val shakeAmpX = if (isBasicAttack && activeAction?.isCritical != true) 7f else 11f
    val shakeAmpY = if (isBasicAttack && activeAction?.isCritical != true) 4f else 6f
    val shakeX = if (shouldShake) sin(actProg * 62f) * shakeAmpX else 0f
    val shakeY = if (shouldShake) sin(actProg * 46f + 1.1f) * shakeAmpY else 0f

    val isCinemaSequence = isActing && (
        activeAction?.kind == BattleActionKind.SUMMON ||
            activeAction?.kind == BattleActionKind.LIMIT_BREAK ||
            activeAction?.kind == BattleActionKind.BOSS_PHASE_SHIFT
        )
    val letterboxHeight by animateDpAsState(
        targetValue = if (isCinemaSequence) 26.dp else 0.dp,
        animationSpec = tween(220),
        label = "cinema_letterbox"
    )
    val cinematicDim = if (isCinemaSequence) {
        0.58f * sin(actProg * PI.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val activeElement = if (isActing && activeAction != null) activeAction.element else ElementType.NONE
    val elementWashAlpha = if (isActing && activeElement != ElementType.NONE) {
        sin(actProg * PI.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val dynamicSpriteRimTint = when {
        elementWashAlpha > 0.22f -> elementVfxColor(activeElement)
        battle.isBossBattle && battle.bossPhase >= 2 -> Color(0xFFFB7185)
        else -> null
    }

    val activeHero = battle.party.getOrNull(battle.activeHeroIndex)?.takeIf { it.hp > 0 }

    var arenaCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val enemySlotCenters = remember { mutableStateMapOf<String, Offset>() }
    val heroSlotCenters = remember { mutableStateMapOf<String, Offset>() }
    val targetEnemyObj = activeAction?.targetEnemyIndex?.let { battle.enemies.getOrNull(it) }
        ?: battle.enemies.getOrNull(battle.selectedEnemyIndex)
    val targetEnemyCenter = targetEnemyObj?.let { enemySlotCenters[it.instanceId] }
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040612))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // TOP ~56% — Painted 2.5D HD-2D Diorama Battlefield + Action Director Camera Rig
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBoundsCompat()
                .onGloballyPositioned { arenaCoords = it }
                .graphicsLayer {
                    scaleX = camZoom
                    scaleY = camZoom
                    translationX = shakeX
                    translationY = shakeY
                }
        ) {
            BattleArenaBackground(
                weather = battle.weather,
                animFrame = frame,
                biome = battle.biome,
                bossPhase = battle.bossPhase,
                isBoss = battle.isBossBattle,
                cameraPanX = camPan,
                cinematicDimAlpha = cinematicDim,
                activeElementWash = activeElement,
                elementWashAlpha = elementWashAlpha,
                modifier = Modifier.fillMaxSize()
            )
            WeatherOverlay(weather = battle.weather, modifier = Modifier.fillMaxSize())

            // Top Action Log Banner + Biome/Boss Phase Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(ObsidianTop, RoundedCornerShape(5.dp))
                        .border(1.dp, AntiqueGoldDim, RoundedCornerShape(5.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = battle.logs.lastOrNull() ?: "Battle Start!",
                        style = MaterialTheme.typography.bodySmall.copy(
                            shadow = Shadow(Color.Black, Offset(1f, 1f), 0f)
                        ),
                        color = TextIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .background(
                            if (battle.bossPhase >= 2) Color(0xCC500724) else ObsidianTop,
                            RoundedCornerShape(5.dp)
                        )
                        .border(
                            1.dp,
                            if (battle.bossPhase >= 2) Color(0xFFF43F5E) else AntiqueGold,
                            RoundedCornerShape(5.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = when {
                            battle.isBossBattle && battle.bossPhase >= 2 -> "BOSS PHASE II"
                            battle.isBossBattle -> "BOSS · ${battle.biome.label}"
                            else -> "${battle.biome.label} · ${battle.weather.displayName}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (battle.bossPhase >= 2) Color(0xFFFDA4AF) else AntiqueGold
                    )
                }
            }

            // Battlefield Units: Enemies (Left) & 4-Hero Party (Right)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 10.dp, end = 10.dp, top = 44.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Enemies with Floating Target Plates
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.Start
                ) {
                    battle.enemies.forEachIndexed { idx, enemy ->
                        val isTarget = idx == battle.selectedEnemyIndex && enemy.hp > 0
                        val popup = battle.popups.lastOrNull { it.targetId == enemy.instanceId }
                        val hurtWindow = if (isBasicAttack) 0.48f..0.76f else 0.30f..0.78f
                        val isHurt = isActing &&
                            activeAction?.kind in setOf(
                                BattleActionKind.ATTACK, BattleActionKind.SKILL_OFFENSE,
                                BattleActionKind.MAGIC_OFFENSE, BattleActionKind.LIMIT_BREAK, BattleActionKind.SUMMON
                            ) &&
                            (activeAction?.targetAllEnemies == true || activeAction?.targetEnemyIndex == idx) &&
                            actProg in hurtWindow
                        val isAttacking = isActing &&
                            (activeAction?.kind == BattleActionKind.ENEMY_ATTACK || activeAction?.kind == BattleActionKind.ENEMY_SPECIAL) &&
                            activeAction.actorUid == enemy.instanceId

                        // Spring-like directional hit recoil + attack surge
                        val hitRecoilX = if (isHurt) (-10f + sin(actProg * 52f) * 7f).dp else 0.dp
                        val attackLungeX = if (isAttacking) (38f * sin(actProg * PI.toFloat())).dp else 0.dp
                        val staggerX = if (idx % 2 == 1) 26.dp else 4.dp

                        Box(
                            modifier = Modifier
                                .padding(start = staggerX)
                                .onGloballyPositioned { coords ->
                                    val ac = arenaCoords
                                    if (ac != null && ac.isAttached && coords.isAttached) {
                                        enemySlotCenters[enemy.instanceId] = ac.localPositionOf(
                                            coords,
                                            Offset(coords.size.width * 0.5f, coords.size.height * 0.56f)
                                        )
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = hitRecoilX + attackLungeX)
                                    .minimumInteractiveComponentSize()
                                    .clickable(enabled = enemy.hp > 0) { onSelectEnemy(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val showPopupNow = popup != null && (!isActing || !isBasicAttack || actProg >= 0.50f)
                                    if (showPopupNow && popup != null) {
                                        OutlinedPixelPopup(
                                            text = popup.text,
                                            callout = popup.callout,
                                            color = if (popup.isCrit) RoyalGold else Color.White,
                                            riseProgress = if (isActing && isBasicAttack) {
                                                ((actProg - 0.50f) / 0.50f).coerceIn(0f, 1f)
                                            } else if (isActing) actProg else 1f
                                        )
                                    }
                                    if (enemy.hp > 0) {
                                        EnemyOverheadHud(enemy = enemy, isSelected = isTarget)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isTarget) {
                                            val bob = if (frame == 1) 4.dp else 0.dp
                                            PixelPointerCursor(size = 18.dp, modifier = Modifier.offset(x = bob))
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        if (enemy.hp > 0) {
                                            PixelEnemySprite(
                                                enemyId = enemy.template.id,
                                                colorHex = enemy.template.spriteColorHex,
                                                frame = frame,
                                                phase = enemy.phase,
                                                isHurt = isHurt,
                                                isAttacking = isAttacking,
                                                actionProgress = if (isAttacking) actProg else 0f,
                                                ambientTint = dynamicSpriteRimTint,
                                                size = if (enemy.template.isBoss) 122.dp else 82.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // RIGHT: Staggered 4-Hero Party with Coordinate-Aware Arena Dash & Multi-Frame Animation
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.End
                ) {
                    battle.party.forEachIndexed { idx, unit ->
                        val isActiveTurn = idx == battle.activeHeroIndex && unit.hp > 0 && battle.outcome == BattleOutcome.ONGOING
                        val isActorAnimating = isActing && activeAction?.actorUid == unit.uid
                        val isHurt = isActing &&
                            (activeAction?.kind == BattleActionKind.ENEMY_ATTACK || activeAction?.kind == BattleActionKind.ENEMY_SPECIAL) &&
                            (activeAction.targetAllAllies || activeAction.targetHeroIndex == idx) &&
                            actProg in 0.30f..0.78f
                        val popup = battle.popups.lastOrNull { it.targetId == unit.uid }

                        val diagonalStep = ((battle.party.size - 1 - idx) * 10).dp
                        val activeStepForward = if (isActiveTurn) (-18).dp else 0.dp

                        val isMeleeDash = isActorAnimating &&
                            activeAction?.kind in setOf(BattleActionKind.ATTACK, BattleActionKind.SKILL_OFFENSE) &&
                            activeAction?.weaponStyle != WeaponStyle.RANGED &&
                            activeAction?.weaponStyle != WeaponStyle.STAFF

                        val lungeCurve = if (isActorAnimating && activeAction?.kind != BattleActionKind.DEFEND) {
                            if (activeAction?.kind == BattleActionKind.ATTACK) {
                                when {
                                    actProg < 0.24f -> 0f
                                    actProg < 0.42f -> FastOutSlowInEasing.transform(((actProg - 0.24f) / 0.18f).coerceIn(0f, 1f))
                                    actProg < 0.74f -> 1f
                                    actProg < 0.92f -> 1f - FastOutSlowInEasing.transform(((actProg - 0.74f) / 0.18f).coerceIn(0f, 1f))
                                    else -> 0f
                                }
                            } else {
                                when {
                                    actProg < 0.24f -> actProg / 0.24f
                                    actProg < 0.72f -> 1f
                                    else -> (1f - (actProg - 0.72f) / 0.28f).coerceAtLeast(0f)
                                }
                            }
                        } else 0f

                        val heroOrigin = heroSlotCenters[unit.uid]
                        val stopStandOffPx = with(density) { (if (targetEnemyObj?.template?.isBoss == true) 74.dp else 54.dp).toPx() }
                        val activeStepPx = with(density) { activeStepForward.toPx() }
                        val actionOffsetPx = if (isActorAnimating && activeAction?.kind != BattleActionKind.DEFEND) {
                            if (isMeleeDash && heroOrigin != null && targetEnemyCenter != null) {
                                val targetX = (targetEnemyCenter.x + stopStandOffPx - heroOrigin.x - activeStepPx).coerceAtMost(0f)
                                val targetY = targetEnemyCenter.y - heroOrigin.y
                                IntOffset((targetX * lungeCurve).roundToInt(), (targetY * lungeCurve).roundToInt())
                            } else {
                                val fallbackPx = with(density) { (if (isMeleeDash) -140.dp else -32.dp).toPx() }
                                IntOffset((fallbackPx * lungeCurve).roundToInt(), 0)
                            }
                        } else if (isHurt) {
                            val recoilPx = with(density) { (8f + sin(actProg * 48f) * 6f).dp.toPx() }
                            IntOffset(recoilPx.roundToInt(), 0)
                        } else {
                            IntOffset.Zero
                        }

                        val heroPose = resolveHeroBattlePose(
                            hp = unit.hp,
                            maxHp = unit.maxHp,
                            defending = unit.defending,
                            isHurt = isHurt,
                            isVictory = battle.outcome == BattleOutcome.VICTORY,
                            isActorAnimating = isActorAnimating,
                            actionKind = activeAction?.kind ?: BattleActionKind.NONE,
                            actProg = actProg,
                            idleTick = animTick.toInt()
                        )
                        val heroAnimState = when {
                            unit.hp <= 0 -> CharacterAnimationState.DEFEAT
                            battle.outcome == BattleOutcome.VICTORY -> CharacterAnimationState.VICTORY
                            isActorAnimating -> when (activeAction?.kind) {
                                BattleActionKind.ATTACK -> CharacterAnimationState.ATTACK
                                BattleActionKind.SKILL_OFFENSE -> CharacterAnimationState.SKILL
                                BattleActionKind.MAGIC_OFFENSE,
                                BattleActionKind.SKILL_HEAL,
                                BattleActionKind.SKILL_BUFF,
                                BattleActionKind.ITEM,
                                BattleActionKind.SUMMON,
                                BattleActionKind.LIMIT_BREAK -> CharacterAnimationState.CAST
                                BattleActionKind.DEFEND -> CharacterAnimationState.DEFEND
                                else -> null
                            }
                            isHurt -> CharacterAnimationState.DAMAGE
                            unit.defending -> CharacterAnimationState.DEFEND
                            else -> null
                        }

                        Box(
                            modifier = Modifier
                                .padding(end = diagonalStep)
                                .zIndex(if (isActorAnimating) 10f else 0f)
                                .onGloballyPositioned { coords ->
                                    val ac = arenaCoords
                                    if (ac != null && ac.isAttached && coords.isAttached) {
                                        heroSlotCenters[unit.uid] = ac.localPositionOf(
                                            coords,
                                            Offset(coords.size.width * 0.5f, coords.size.height * 0.5f)
                                        )
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = activeStepPx.roundToInt() + actionOffsetPx.x,
                                            y = actionOffsetPx.y
                                        )
                                    }
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectAlly(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (popup != null) {
                                        OutlinedPixelPopup(
                                            text = popup.text,
                                            callout = popup.callout,
                                            color = if (popup.isHeal) Color(0xFF4ADE80) else Color(0xFFFCA5A5),
                                            riseProgress = if (isActing) actProg else 1f
                                        )
                                    }
                                    PixelHeroSprite(
                                        jobId = unit.jobId,
                                        frame = frame,
                                        facingLeft = true,
                                        size = if (unit.isPlayerHero) 84.dp else 72.dp,
                                        pose = heroPose,
                                        isHurt = isHurt,
                                        actionProgress = if (isActorAnimating) actProg else null,
                                        ambientTint = dynamicSpriteRimTint,
                                        animationState = heroAnimState
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2-Stage Shader Magic, Weapon Ribbon & Summon VFX Layer
            if (isActing && activeAction != null) {
                val showAttackVfx = activeAction.kind != BattleActionKind.ATTACK || actProg in 0.45f..0.79f
                val vfxProgress = if (activeAction.kind == BattleActionKind.ATTACK) {
                    ((actProg - 0.45f) / 0.34f).coerceIn(0f, 1f)
                } else {
                    ((actProg - 0.12f) / 0.80f).coerceIn(0f, 1f)
                }
                if (showAttackVfx) {
                    BattleVfxOverlay(
                        event = activeAction,
                        progress = vfxProgress,
                        animFrame = frame,
                        targetPosition = if (activeAction.kind in setOf(
                                BattleActionKind.ATTACK, BattleActionKind.SKILL_OFFENSE,
                                BattleActionKind.MAGIC_OFFENSE, BattleActionKind.LIMIT_BREAK
                            )
                        ) targetEnemyCenter else null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Sliding 16:9 Cinema Letterbox Bars for Summons, Limit Breaks & Phase II
            if (letterboxHeight > 0.dp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(letterboxHeight)
                        .background(Color.Black)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(letterboxHeight)
                        .background(Color.Black)
                )
            }

            // Crystal-Shatter Screen Entry Overlay
            CrystalBattleTransitionOverlay(
                progress = entryProgress.value,
                isBoss = battle.isBossBattle,
                modifier = Modifier.fillMaxSize()
            )
        }

        // BOTTOM ~42% — Ornate Obsidian-Glass HUD with Hero Portraits & 7-Command Deck
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF040715), Color(0xFF02040D))
                    )
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            if (battle.outcome != BattleOutcome.ONGOING) {
                BattleOutcomeWindow(battle = battle, onClose = onClose)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    // 4-Hero Obsidian-Glass Party Cards with Hero Bust Portraits
                    OrnateObsidianWindow(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            battle.party.forEachIndexed { idx, unit ->
                                PartyAtbStatusRow(
                                    unit = unit,
                                    isActiveTurn = idx == battle.activeHeroIndex && unit.hp > 0,
                                    isAllySelected = idx == battle.selectedAllyIndex,
                                    onClick = { onSelectAlly(idx) }
                                )
                            }
                        }
                    }

                    // Active Hero 7-Command Deck or Sub-Menu Drawer
                    OrnateObsidianWindow(modifier = Modifier.fillMaxWidth()) {
                        when {
                            activeHero == null -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isActing) "${activeAction?.actorName ?: "Battle"} · ${activeAction?.actionLabel ?: "..."}"
                                        else "Charging ATB gauges — tap enemies to focus target...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrystalCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "ATB ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AntiqueGold
                                    )
                                }
                            }
                            menuPage == BattleMenuPage.MAIN -> {
                                BattleMainCommandDeck(
                                    activeHero = activeHero,
                                    summonUsed = battle.summonUsedThisBattle,
                                    highlightedCmd = highlightedCmd,
                                    onHighlight = { highlightedCmd = it },
                                    onAttack = onAttack,
                                    onOpenSkills = { menuPage = BattleMenuPage.SKILLS },
                                    onOpenMagic = { menuPage = BattleMenuPage.MAGIC },
                                    onOpenItems = { menuPage = BattleMenuPage.ITEMS },
                                    onDefend = onDefend,
                                    onOpenSummon = { menuPage = BattleMenuPage.SUMMON },
                                    onLimitBreak = onLimitBreak,
                                    onFlee = onFlee
                                )
                            }
                            menuPage == BattleMenuPage.SKILLS -> {
                                val skills = remember(activeHero.jobId, hero.equippedSkillIds) {
                                    GameCatalog.skillsForJob(activeHero.jobId, hero, activeHero.isPlayerHero)
                                        .filter { !it.isMagic }
                                }
                                BattleSkillListDrawer(
                                    title = "${activeHero.name} · SKILLS (WAIT MODE)",
                                    skills = skills,
                                    currentMp = activeHero.mp,
                                    emptyMsg = "No martial Skills unlocked for this Job.",
                                    onSelect = {
                                        menuPage = BattleMenuPage.MAIN
                                        onUseSkill(it)
                                    },
                                    onBack = { menuPage = BattleMenuPage.MAIN }
                                )
                            }
                            menuPage == BattleMenuPage.MAGIC -> {
                                val spells = remember(activeHero.jobId, hero.equippedSkillIds) {
                                    GameCatalog.skillsForJob(activeHero.jobId, hero, activeHero.isPlayerHero)
                                        .filter { it.isMagic }
                                }
                                BattleSkillListDrawer(
                                    title = "${activeHero.name} · MAGIC (WAIT MODE)",
                                    skills = spells,
                                    currentMp = activeHero.mp,
                                    emptyMsg = "This Job uses martial Skills instead of Magic.",
                                    onSelect = {
                                        menuPage = BattleMenuPage.MAIN
                                        onUseSkill(it)
                                    },
                                    onBack = { menuPage = BattleMenuPage.MAIN }
                                )
                            }
                            menuPage == BattleMenuPage.SUMMON -> {
                                BattleSummonDrawer(
                                    currentMp = activeHero.mp,
                                    summonUsed = battle.summonUsedThisBattle,
                                    onSelect = {
                                        menuPage = BattleMenuPage.MAIN
                                        onSummon(it)
                                    },
                                    onBack = { menuPage = BattleMenuPage.MAIN }
                                )
                            }
                            menuPage == BattleMenuPage.ITEMS -> {
                                BattleItemsDrawer(
                                    hero = hero,
                                    onSelect = {
                                        menuPage = BattleMenuPage.MAIN
                                        onUseItem(it)
                                    },
                                    onBack = { menuPage = BattleMenuPage.MAIN }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.clipToBoundsCompat(): Modifier = this.graphicsLayer { clip = true }

@Composable
private fun EnemyOverheadHud(enemy: BattleEnemy, isSelected: Boolean) {
    val hpFrac = (enemy.hp.toFloat() / enemy.maxHp.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
    val weakCol = Color(enemy.template.weakness.colorHex)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(ObsidianTop, RoundedCornerShape(5.dp))
            .border(1.dp, if (isSelected) AntiqueGold else Color(0x6664748B), RoundedCornerShape(5.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = if (enemy.phase >= 2) "${enemy.template.name} II" else enemy.template.name,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = if (enemy.phase >= 2) Color(0xFFFDA4AF) else if (isSelected) AntiqueGold else TextIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (enemy.template.weakness != ElementType.NONE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(weakCol)
                    )
                    Text(
                        text = enemy.template.weakness.displayName.take(3),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = weakCol
                    )
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(84.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(2.5.dp))
                .background(Color(0xFF0F172A))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(hpFrac)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            if (hpFrac < 0.35f) listOf(Color(0xFFDC2626), Color(0xFFF87171))
                            else listOf(Color(0xFF059669), Color(0xFF34D399))
                        ),
                        RoundedCornerShape(2.5.dp)
                    )
            )
        }
        if (enemy.statuses.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                enemy.statuses.take(3).forEach { st ->
                    Text(
                        text = st.kind.shortTag,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = Color(st.kind.colorHex)
                    )
                }
            }
        }
    }
}

@Composable
private fun PartyAtbStatusRow(
    unit: BattleUnit,
    isActiveTurn: Boolean,
    isAllySelected: Boolean,
    onClick: () -> Unit
) {
    val hpColor = when {
        unit.hp <= 0 -> CrimsonDamage
        unit.hp < unit.maxHp * 0.28f -> AntiqueGold
        else -> TextIvory
    }
    val hpFrac = (unit.hp.toFloat() / unit.maxHp.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
    val atbReady = unit.atbProgress >= 1f && unit.hp > 0
    val limitReady = unit.limitGauge >= 1f && unit.hp > 0
    val jobTitle = GameCatalog.jobsById[unit.jobId]?.name ?: unit.jobId

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(
                when {
                    isActiveTurn -> Color(0x38EAB308)
                    isAllySelected -> Color(0x2838BDF8)
                    else -> Color(0x24020617)
                }
            )
            .border(
                width = if (isActiveTurn) 1.dp else 0.5.dp,
                color = if (isActiveTurn) AntiqueGold else Color(0x3364748B),
                shape = RoundedCornerShape(5.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Hero Bust Portrait Medallion
        HeroPortraitAvatar(
            jobId = unit.jobId,
            isActiveTurn = isActiveTurn,
            isLowHp = unit.hp in 1 until (unit.maxHp * 0.28f).toInt(),
            isDead = unit.hp <= 0,
            size = 34.dp
        )

        // Name + Job + Active Statuses
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = unit.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isActiveTurn) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = if (isActiveTurn) AntiqueGold else TextIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = jobTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = CrystalCyan.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (unit.statuses.isNotEmpty()) {
                Text(
                    text = unit.statuses.take(3).joinToString(" · ") { it.kind.shortTag },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = if (unit.statuses.first().kind.isBuff) EmeraldHp else CrimsonDamage,
                    maxLines = 1
                )
            }
        }

        // HP & MP Readout + Bar
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.width(74.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${unit.hp}/${unit.maxHp}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                    color = hpColor
                )
                Text(
                    text = "${unit.mp}M",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                    color = Color(0xFF93C5FD)
                )
            }
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF0F172A))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(hpFrac)
                        .fillMaxHeight()
                        .background(
                            if (hpFrac < 0.28f) CrimsonDamage else EmeraldHp,
                            RoundedCornerShape(2.dp)
                        )
                )
            }
        }

        // ATB & Limit Break Gauges
        Column(
            modifier = Modifier.width(50.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(Color(0xFF0F172A))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(unit.atbProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(if (atbReady) AntiqueGold else CrystalCyan, RoundedCornerShape(2.5.dp))
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF0F172A))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(unit.limitGauge.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(if (limitReady) Color(0xFFFDE047) else Color(0xFFE879F9), RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
private fun BattleMainCommandDeck(
    activeHero: BattleUnit,
    summonUsed: Boolean,
    highlightedCmd: Int,
    onHighlight: (Int) -> Unit,
    onAttack: () -> Unit,
    onOpenSkills: () -> Unit,
    onOpenMagic: () -> Unit,
    onOpenItems: () -> Unit,
    onDefend: () -> Unit,
    onOpenSummon: () -> Unit,
    onLimitBreak: () -> Unit,
    onFlee: () -> Unit
) {
    val limitReady = activeHero.limitGauge >= 1f
    val limitDef = GameCatalog.limitBreaksByJob[activeHero.jobId]

    Column(
        modifier = Modifier.padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${activeHero.name.uppercase()} READY",
                style = MaterialTheme.typography.labelSmall,
                color = AntiqueGold
            )
            Text(
                text = "WAIT MODE · ATB PAUSED",
                style = MaterialTheme.typography.labelSmall,
                color = CrystalCyan
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ObsidianCommandButton(
                label = "Attack",
                icon = Icons.Filled.SportsKabaddi,
                selected = highlightedCmd == 0,
                onClick = { onHighlight(0); onAttack() },
                modifier = Modifier.weight(1f),
                testTag = "battle_attack_btn"
            )
            ObsidianCommandButton(
                label = "Skills",
                icon = Icons.Filled.Bolt,
                selected = highlightedCmd == 1,
                onClick = { onHighlight(1); onOpenSkills() },
                modifier = Modifier.weight(1f),
                testTag = "battle_skills_btn"
            )
            ObsidianCommandButton(
                label = "Magic",
                icon = Icons.Filled.AutoAwesome,
                selected = highlightedCmd == 2,
                onClick = { onHighlight(2); onOpenMagic() },
                modifier = Modifier.weight(1f),
                testTag = "battle_magic_btn"
            )
            ObsidianCommandButton(
                label = "Items",
                icon = Icons.Filled.MedicalServices,
                selected = highlightedCmd == 3,
                onClick = { onHighlight(3); onOpenItems() },
                modifier = Modifier.weight(1f),
                testTag = "battle_item_btn"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ObsidianCommandButton(
                label = "Defend",
                icon = Icons.Filled.Shield,
                selected = highlightedCmd == 4,
                onClick = { onHighlight(4); onDefend() },
                modifier = Modifier.weight(0.95f),
                testTag = "battle_defend_btn"
            )
            ObsidianCommandButton(
                label = if (summonUsed) "Summon ✓" else "Summon",
                icon = Icons.Filled.Whatshot,
                selected = highlightedCmd == 5,
                enabled = !summonUsed,
                accentColor = CrystalCyan,
                onClick = { onHighlight(5); onOpenSummon() },
                modifier = Modifier.weight(1.05f),
                testTag = "battle_summon_btn"
            )
            ObsidianCommandButton(
                label = if (limitReady) limitDef?.name?.split(" ")?.firstOrNull() ?: "LIMIT!" else "Limit ${(activeHero.limitGauge * 100).toInt()}%",
                icon = Icons.Filled.FlashOn,
                selected = limitReady || highlightedCmd == 6,
                enabled = limitReady,
                accentColor = if (limitReady) AntiqueGold else Color(0xFF94A3B8),
                onClick = { onHighlight(6); onLimitBreak() },
                modifier = Modifier.weight(1.2f),
                testTag = "battle_limit_btn"
            )
            ObsidianCommandButton(
                label = "Flee",
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                selected = highlightedCmd == 7,
                onClick = { onHighlight(7); onFlee() },
                modifier = Modifier.weight(0.8f),
                testTag = "battle_flee_btn"
            )
        }
    }
}

@Composable
private fun BattleSkillListDrawer(
    title: String,
    skills: List<SkillDefinition>,
    currentMp: Int,
    emptyMsg: String,
    onSelect: (SkillDefinition) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
            Text("MP: $currentMp", style = MaterialTheme.typography.labelSmall, color = CrystalCyan)
        }
        if (skills.isEmpty()) {
            Text(emptyMsg, style = MaterialTheme.typography.bodySmall, color = Color(0xFFBFDBFE))
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 112.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(skills) { skill ->
                    val canCast = currentMp >= skill.mpCost
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (canCast) Color(0x660F172A) else Color(0x28020617))
                            .border(0.75.dp, if (canCast) Color(skill.element.colorHex).copy(alpha = 0.55f) else Color(0x3364748B), RoundedCornerShape(4.dp))
                            .clickable(enabled = canCast) { onSelect(skill) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(skill.name, style = MaterialTheme.typography.titleSmall, color = if (canCast) TextIvory else Color(0xFF64748B))
                                if (skill.element != ElementType.NONE) {
                                    Text(
                                        skill.element.displayName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = Color(skill.element.colorHex)
                                    )
                                }
                            }
                            Text(skill.description, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("${skill.mpCost} MP", style = MaterialTheme.typography.labelMedium, color = if (canCast) AntiqueGold else CrimsonDamage)
                    }
                }
            }
        }
        ObsidianCommandButton(label = "Back", icon = null, selected = false, onClick = onBack, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun BattleSummonDrawer(
    currentMp: Int,
    summonUsed: Boolean,
    onSelect: (SummonDefinition) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("SUMMON EIDOLON (WAIT MODE)", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
            Text("MP: $currentMp", style = MaterialTheme.typography.labelSmall, color = CrystalCyan)
        }
        LazyColumn(
            modifier = Modifier.heightIn(max = 116.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(GameCatalog.summons) { summon ->
                val canCast = !summonUsed && currentMp >= summon.mpCost
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (canCast) Color(0x661E1B4B) else Color(0x28020617))
                        .border(1.dp, Color(summon.element.colorHex).copy(alpha = if (canCast) 0.85f else 0.25f), RoundedCornerShape(4.dp))
                        .clickable(enabled = canCast) { onSelect(summon) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${summon.name} · ${summon.title}", style = MaterialTheme.typography.titleSmall, color = if (canCast) Color(summon.element.colorHex) else Color(0xFF64748B))
                        Text(summon.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE0E7FF), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("${summon.mpCost} MP", style = MaterialTheme.typography.labelMedium, color = if (canCast) AntiqueGold else CrimsonDamage)
                }
            }
        }
        ObsidianCommandButton(label = "Back", icon = null, selected = false, onClick = onBack, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun BattleItemsDrawer(
    hero: HeroSave,
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {
    val consumables = hero.inventory.entries.mapNotNull { (id, qty) ->
        val item = GameCatalog.itemsById[id]
        if (item != null && item.category == ItemCategory.CONSUMABLE && qty > 0L) item to qty else null
    }
    Column(
        modifier = Modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("ITEMS (WAIT MODE)", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
        if (consumables.isEmpty()) {
            Text("No healing items in bag.", style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 112.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(consumables) { (item, qty) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0x660F172A))
                            .border(0.75.dp, Color(0x4464748B), RoundedCornerShape(4.dp))
                            .clickable { onSelect(item.id) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextIvory)
                            Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("x$qty", style = MaterialTheme.typography.labelMedium, color = AntiqueGold)
                    }
                }
            }
        }
        ObsidianCommandButton(label = "Back", icon = null, selected = false, onClick = onBack, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun BattleOutcomeWindow(battle: BattleState, onClose: () -> Unit) {
    OrnateObsidianWindow(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = when (battle.outcome) {
                    BattleOutcome.VICTORY -> "VICTORY!  +${battle.rewardXp} XP  ·  +${battle.rewardGil} GIL"
                    BattleOutcome.DEFEAT -> "PARTY FALLEN — Retreating safely to Ur..."
                    BattleOutcome.FLED -> "ESCAPED safely back to the overworld."
                    BattleOutcome.ONGOING -> ""
                },
                style = MaterialTheme.typography.titleSmall,
                color = if (battle.outcome == BattleOutcome.VICTORY) AntiqueGold else TextIvory
            )
            if (battle.leveledUpTo != null) {
                Text(
                    text = "LEVEL UP! Lv.${battle.leveledUpTo} (+3 Stat Pts, +2 Skill Pts)",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldHp
                )
            }
            if (battle.droppedItems.isNotEmpty()) {
                val dropNames = battle.droppedItems.mapNotNull { GameCatalog.itemsById[it]?.name }
                Text(
                    text = "Loot: ${dropNames.joinToString()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrystalCyan
                )
            }
            RetroButton(
                text = "Continue",
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
                containerColor = ObsidianTop,
                borderColor = AntiqueGold,
                testTagValue = "battle_continue_button"
            )
        }
    }
}

private fun resolveHeroBattlePose(
    hp: Int,
    maxHp: Int,
    defending: Boolean,
    isHurt: Boolean,
    isVictory: Boolean,
    isActorAnimating: Boolean,
    actionKind: BattleActionKind,
    actProg: Float,
    idleTick: Int
): SpritePose {
    if (hp <= 0) return SpritePose.DEFEATED
    if (isVictory) return if (idleTick % 2 == 0) SpritePose.VICTORY_A else SpritePose.VICTORY_B
    if (isHurt) return SpritePose.GUARD_HURT
    if (isActorAnimating) {
        return when (actionKind) {
            BattleActionKind.ATTACK, BattleActionKind.SKILL_OFFENSE -> when {
                actProg < 0.20f -> if (idleTick % 2 == 0) SpritePose.WALK_1 else SpritePose.WALK_3
                actProg < 0.42f -> SpritePose.ATTACK_WINDUP
                actProg < 0.74f -> SpritePose.ATTACK_STRIKE
                else -> SpritePose.WALK_2
            }
            BattleActionKind.MAGIC_OFFENSE, BattleActionKind.SKILL_HEAL, BattleActionKind.SKILL_BUFF, BattleActionKind.ITEM, BattleActionKind.SUMMON -> when {
                actProg < 0.20f -> SpritePose.WALK_1
                actProg < 0.48f -> SpritePose.CAST_CHARGE
                actProg < 0.78f -> SpritePose.CAST_RELEASE
                else -> SpritePose.WALK_2
            }
            BattleActionKind.LIMIT_BREAK -> SpritePose.LIMIT_BREAK
            BattleActionKind.DEFEND -> SpritePose.GUARD_HURT
            else -> SpritePose.IDLE_A
        }
    }
    if (defending || hp < maxHp * 0.25f) return SpritePose.GUARD_HURT
    return if (idleTick % 2 == 0) SpritePose.IDLE_A else SpritePose.IDLE_B
}

@Composable
private fun OutlinedPixelPopup(
    text: String,
    callout: String?,
    color: Color,
    riseProgress: Float
) {
    val yOffset = (-16f * riseProgress).dp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.offset(y = yOffset)
    ) {
        if (!callout.isNullOrBlank()) {
            Text(
                text = callout,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(Color.Black, Offset(1f, 1f), 0f)
                ),
                color = if (callout == "WEAK!" || callout == "CRIT!") AntiqueGold else CrystalCyan
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                shadow = Shadow(Color(0xFF06060D), Offset(2f, 2f), 0f)
            ),
            color = color
        )
    }
}

/**
 * Ornate Dark Translucent Obsidian-Glass JRPG Window with Brushed Antique Gold Bevel & Corner Filigree.
 */
@Composable
private fun OrnateObsidianWindow(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianTop, ObsidianBottom)
                )
            )
            .border(1.5.dp, AntiqueGold, RoundedCornerShape(6.dp))
            .padding(2.dp)
            .border(0.75.dp, Color(0x663CE8FF), RoundedCornerShape(4.dp))
            .drawBehind {
                // Corner antique-gold diamond filigree rivets
                val d = 5.5f
                val inset = 5f
                val corners = listOf(
                    Offset(inset, inset),
                    Offset(size.width - inset, inset),
                    Offset(inset, size.height - inset),
                    Offset(size.width - inset, size.height - inset)
                )
                corners.forEach { c ->
                    val diamond = Path().apply {
                        moveTo(c.x, c.y - d)
                        lineTo(c.x + d, c.y)
                        lineTo(c.x, c.y + d)
                        lineTo(c.x - d, c.y)
                        close()
                    }
                    drawPath(diamond, AntiqueGold)
                }
            },
        content = content
    )
}

@Composable
private fun ObsidianCommandButton(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = TextIvory,
    testTag: String = ""
) {
    val mod = if (testTag.isNotBlank()) modifier.testTag(testTag) else modifier
    val labelCol = when {
        !enabled -> Color(0xFF64748B)
        selected -> AntiqueGold
        else -> accentColor
    }
    Box(
        modifier = mod
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(
                when {
                    !enabled -> Color(0x20020617)
                    selected -> Color(0x44EAB308)
                    else -> Color(0x660F172A)
                }
            )
            .border(
                width = if (selected && enabled) 1.25.dp else 0.75.dp,
                color = if (selected && enabled) AntiqueGold else Color(0x5564748B),
                shape = RoundedCornerShape(5.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (selected && enabled) {
                PixelPointerCursor(size = 11.dp)
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = labelCol,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    shadow = Shadow(Color.Black, Offset(1f, 1f), 0f)
                ),
                color = labelCol,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

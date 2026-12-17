package com.example.viewmodel

import com.example.data.GameCatalog
import com.example.model.BattleBiome
import com.example.model.ElementType
import com.example.model.EnemyTemplate
import com.example.model.HeroSave
import com.example.model.SkillDefinition
import com.example.model.SkillTarget
import com.example.model.StatusKind
import com.example.model.SummonDefinition
import com.example.model.WeaponStyle
import com.example.model.WeatherType
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

data class ActiveStatus(
    val kind: StatusKind,
    val turnsRemaining: Int
)

data class BattleUnit(
    val uid: String,
    val name: String,
    val jobId: String,
    val isPlayerHero: Boolean,
    val hp: Int,
    val maxHp: Int,
    val mp: Int,
    val maxMp: Int,
    val atk: Int,
    val def: Int,
    val mag: Int,
    val spd: Int,
    val critChance: Float,
    val weaponStyle: WeaponStyle = WeaponStyle.SWORD,
    val defending: Boolean = false,
    val atbProgress: Float = 0f,
    val limitGauge: Float = 0f,
    val statuses: List<ActiveStatus> = emptyList()
) {
    fun hasStatus(kind: StatusKind): Boolean = statuses.any { it.kind == kind && it.turnsRemaining > 0 }

    fun withStatus(kind: StatusKind, turns: Int): BattleUnit {
        val filtered = statuses.filterNot { it.kind == kind }
        return copy(statuses = filtered + ActiveStatus(kind, turns))
    }

    fun withoutDebuffs(): BattleUnit =
        copy(statuses = statuses.filter { it.kind.isBuff })
}

data class BattleEnemy(
    val instanceId: String,
    val template: EnemyTemplate,
    val hp: Int,
    val maxHp: Int,
    val atbProgress: Float = 0f,
    val phase: Int = 1,
    val statuses: List<ActiveStatus> = emptyList()
) {
    fun hasStatus(kind: StatusKind): Boolean = statuses.any { it.kind == kind && it.turnsRemaining > 0 }

    fun withStatus(kind: StatusKind, turns: Int): BattleEnemy {
        val filtered = statuses.filterNot { it.kind == kind }
        return copy(statuses = filtered + ActiveStatus(kind, turns))
    }
}

data class BattlePopup(
    val id: Long,
    val targetId: String,
    val text: String,
    val isHeal: Boolean = false,
    val isCrit: Boolean = false,
    val callout: String? = null
)

enum class BattleActionKind {
    NONE,
    ATTACK,
    SKILL_OFFENSE,
    MAGIC_OFFENSE,
    SKILL_HEAL,
    SKILL_BUFF,
    DEFEND,
    ITEM,
    SUMMON,
    LIMIT_BREAK,
    ENEMY_ATTACK,
    ENEMY_SPECIAL,
    BOSS_PHASE_SHIFT
}

data class BattleActionEvent(
    val id: Long,
    val actorUid: String,
    val actorName: String = "",
    val actionLabel: String = "",
    val kind: BattleActionKind,
    val element: ElementType = ElementType.NONE,
    val weaponStyle: WeaponStyle = WeaponStyle.SWORD,
    val summonId: String? = null,
    val limitJobId: String? = null,
    val isCritical: Boolean = false,
    val weaknessTag: String? = null,
    val statusApplied: StatusKind? = null,
    val targetEnemyIndex: Int? = null,
    val targetHeroIndex: Int? = null,
    val targetAllEnemies: Boolean = false,
    val targetAllAllies: Boolean = false
)

data class BattleState(
    val party: List<BattleUnit>,
    val enemies: List<BattleEnemy>,
    val readyHeroQueue: List<Int> = emptyList(),
    val activeHeroIndex: Int = -1,
    val selectedEnemyIndex: Int = 0,
    val selectedAllyIndex: Int = 0,
    val weather: WeatherType = WeatherType.CLEAR,
    val biome: BattleBiome = BattleBiome.MEADOW_RUINS,
    val isBossBattle: Boolean = false,
    val bossChapter: Int? = null,
    val bossPhase: Int = 1,
    val pendingBossPhaseShift: Boolean = false,
    val summonUsedThisBattle: Boolean = false,
    val logs: List<String> = listOf("Enemies appeared!"),
    val popups: List<BattlePopup> = emptyList(),
    val lastAction: BattleActionEvent? = null,
    val outcome: BattleOutcome = BattleOutcome.ONGOING,
    val rewardXp: Int = 0,
    val rewardGil: Int = 0,
    val droppedItems: List<String> = emptyList(),
    val leveledUpTo: Int? = null
)

enum class BattleOutcome {
    ONGOING,
    VICTORY,
    DEFEAT,
    FLED
}

object BattleEngine {

    fun createEncounter(
        hero: HeroSave,
        enemies: List<EnemyTemplate>,
        weather: WeatherType,
        isBoss: Boolean,
        bossChapter: Int? = null,
        biome: BattleBiome = BattleBiome.MEADOW_RUINS
    ): BattleState {
        val stats = GameCatalog.computeStats(hero)
        val playerJob = GameCatalog.jobsById[hero.jobId]
        val playerWeaponStyle = GameCatalog.itemsById[hero.equippedWeaponId]?.weaponStyle
            ?: playerJob?.weaponStyle
            ?: WeaponStyle.SWORD

        val playerUnit = BattleUnit(
            uid = "hero",
            name = hero.heroName,
            jobId = hero.jobId,
            isPlayerHero = true,
            hp = hero.currentHp.toInt().coerceIn(1, stats.maxHp),
            maxHp = stats.maxHp,
            mp = hero.currentMp.toInt().coerceIn(0, stats.maxMp),
            maxMp = stats.maxMp,
            atk = stats.atk,
            def = stats.def,
            mag = stats.mag,
            spd = stats.spd,
            critChance = stats.critChance,
            weaponStyle = playerWeaponStyle,
            atbProgress = 0.78f,
            limitGauge = 0.25f
        )

        val units = if (hero.soloPartyMode) {
            listOf(playerUnit)
        } else {
            val lv = hero.level.toInt()
            listOf(
                playerUnit,
                BattleUnit(
                    uid = "ally_vael", name = "Vael", jobId = "warrior", isPlayerHero = false,
                    hp = 115 + lv * 22, maxHp = 115 + lv * 22,
                    mp = 28 + lv * 3, maxMp = 28 + lv * 3,
                    atk = 19 + lv * 4, def = 15 + lv * 3, mag = 9 + lv, spd = 13 + lv,
                    critChance = 0.12f, weaponStyle = WeaponStyle.HEAVY,
                    atbProgress = 0.56f, limitGauge = 0.20f
                ),
                BattleUnit(
                    uid = "ally_lyra", name = "Lyra", jobId = "white_mage", isPlayerHero = false,
                    hp = 92 + lv * 17, maxHp = 92 + lv * 17,
                    mp = 62 + lv * 6, maxMp = 62 + lv * 6,
                    atk = 10 + lv * 2, def = 12 + lv * 2, mag = 22 + lv * 4, spd = 14 + lv,
                    critChance = 0.08f, weaponStyle = WeaponStyle.STAFF,
                    atbProgress = 0.44f, limitGauge = 0.20f
                ),
                BattleUnit(
                    uid = "ally_kael", name = "Kael", jobId = "black_mage", isPlayerHero = false,
                    hp = 88 + lv * 16, maxHp = 88 + lv * 16,
                    mp = 68 + lv * 6, maxMp = 68 + lv * 6,
                    atk = 10 + lv * 2, def = 11 + lv * 2, mag = 25 + lv * 5, spd = 15 + lv,
                    critChance = 0.10f, weaponStyle = WeaponStyle.STAFF,
                    atbProgress = 0.62f, limitGauge = 0.20f
                )
            )
        }

        val spawned = enemies.mapIndexed { idx, tpl ->
            BattleEnemy(
                instanceId = "${tpl.id}_$idx",
                template = tpl,
                hp = tpl.maxHp,
                maxHp = tpl.maxHp,
                atbProgress = 0.22f + idx * 0.12f
            )
        }

        return BattleState(
            party = units,
            enemies = spawned,
            readyHeroQueue = emptyList(),
            activeHeroIndex = -1,
            weather = weather,
            biome = biome,
            isBossBattle = isBoss,
            bossChapter = bossChapter,
            bossPhase = 1,
            logs = listOf(
                if (isBoss) "BOSS ENCOUNTER: ${enemies.first().name} challenges the party!"
                else "Wild ${enemies.joinToString { it.name }} blocked the path!"
            )
        )
    }

    fun weatherMultiplier(element: ElementType, weather: WeatherType, weatherBonusRank: Int): Float {
        if (element == ElementType.NONE) {
            return if (weather == WeatherType.SANDSTORM) 1.2f else 1f
        }
        val bonusBoost = 1f + weatherBonusRank * 0.12f
        return when {
            weather.boostedElement == element -> 1.28f * bonusBoost
            weather == WeatherType.RAIN && element == ElementType.ICE -> 1.20f * bonusBoost
            weather == WeatherType.STARFALL && element == ElementType.HOLY -> 1.25f * bonusBoost
            weather.weakenedElement == element -> 0.80f
            else -> 1f
        }
    }

    private fun elementalInfo(element: ElementType, enemy: EnemyTemplate): Pair<Float, String?> {
        if (element == ElementType.NONE) return 1f to null
        if (element in enemy.immunities) return 0f to "IMMUNE"
        if (element == enemy.weakness) return 1.65f to "WEAK!"
        if (element in enemy.resistances) return 0.55f to "RESIST"
        return 1f to null
    }

    /**
     * Advances ATB gauges when no player hero is awaiting input (Wait Mode).
     * Handles per-turn DoT/HoT status ticks and triggers enemy turns when enemy ATB reaches 1f.
     */
    fun tickAtb(state: BattleState, hero: HeroSave, deltaSec: Float): BattleState {
        if (state.outcome != BattleOutcome.ONGOING) return state
        if (state.activeHeroIndex >= 0 || state.readyHeroQueue.isNotEmpty()) return state

        var party = state.party
        var enemies = state.enemies
        val logs = state.logs.toMutableList()
        val popups = mutableListOf<BattlePopup>()
        val newReady = mutableListOf<Int>()

        // 1. Advance party ATB
        party = party.mapIndexed { idx, unit ->
            if (unit.hp <= 0) return@mapIndexed unit.copy(atbProgress = 0f)
            if (unit.hasStatus(StatusKind.FROZEN) || unit.hasStatus(StatusKind.STUN)) {
                // Incapacitated units charge slowly and automatically lose turn upon reaching threshold
                val fill = unit.atbProgress + deltaSec * 0.45f
                if (fill >= 1f) {
                    val statusName = if (unit.hasStatus(StatusKind.FROZEN)) "FROZEN" else "STUNNED"
                    logs += "${unit.name} is $statusName and cannot move!"
                    popups += BattlePopup(System.nanoTime() + idx, unit.uid, statusName)
                    tickUnitStatuses(unit.copy(atbProgress = 0f), popups, logs, hero)
                } else {
                    unit.copy(atbProgress = fill)
                }
            } else {
                val hasteFactor = if (unit.hasStatus(StatusKind.HASTE)) 1.48f else 1f
                val rate = (0.36f + unit.spd * 0.013f) * hasteFactor
                val nextAtb = (unit.atbProgress + deltaSec * rate).coerceAtMost(1f)
                if (nextAtb >= 1f) {
                    val ticked = tickUnitStatuses(unit.copy(atbProgress = 1f, defending = false), popups, logs, hero)
                    if (ticked.hp > 0) newReady += idx
                    ticked
                } else {
                    unit.copy(atbProgress = nextAtb)
                }
            }
        }

        if (party.all { it.hp <= 0 }) {
            return state.copy(
                party = party,
                outcome = BattleOutcome.DEFEAT,
                logs = logs.takeLast(6),
                popups = popups
            )
        }

        if (newReady.isNotEmpty()) {
            return state.copy(
                party = party,
                enemies = enemies,
                readyHeroQueue = newReady,
                activeHeroIndex = newReady.first(),
                logs = logs.takeLast(6),
                popups = if (popups.isEmpty()) state.popups else popups
            )
        }

        // 2. Advance enemy ATB if no hero became ready this tick
        var actingEnemyIdx: Int? = null
        enemies = enemies.mapIndexed { idx, enemy ->
            if (enemy.hp <= 0) return@mapIndexed enemy.copy(atbProgress = 0f)
            val phaseMult = if (enemy.phase >= 2) 1.32f else 1f
            val freezeSlow = if (enemy.hasStatus(StatusKind.FROZEN) || enemy.hasStatus(StatusKind.STUN)) 0.65f else 1f
            val rate = (0.24f + enemy.template.agi * 0.010f) * phaseMult * freezeSlow
            val nextAtb = (enemy.atbProgress + deltaSec * rate).coerceAtMost(1f)
            if (nextAtb >= 1f && actingEnemyIdx == null) {
                actingEnemyIdx = idx
                enemy.copy(atbProgress = 0f)
            } else {
                enemy.copy(atbProgress = nextAtb)
            }
        }

        val working = state.copy(
            party = party,
            enemies = enemies,
            logs = logs.takeLast(6),
            popups = if (popups.isEmpty()) state.popups else popups
        )

        val enemyIdx = actingEnemyIdx
        return if (enemyIdx != null) {
            executeSingleEnemyTurn(working, enemyIdx)
        } else {
            working
        }
    }

    private fun tickUnitStatuses(
        unit: BattleUnit,
        popups: MutableList<BattlePopup>,
        logs: MutableList<String>,
        hero: HeroSave
    ): BattleUnit {
        var hp = unit.hp
        var mp = unit.mp
        val regenBonus = (if (unit.isPlayerHero && hero.jobId == "starweaver") 3 else 0)
        if (regenBonus > 0) {
            mp = (mp + regenBonus).coerceAtMost(unit.maxMp)
        }
        if (unit.hasStatus(StatusKind.REGEN) && hp > 0) {
            val heal = max(10, (unit.maxHp * 0.12f).toInt())
            hp = (hp + heal).coerceAtMost(unit.maxHp)
            popups += BattlePopup(System.nanoTime() + 200, unit.uid, "+$heal", isHeal = true, callout = "REGEN")
        }
        if ((unit.hasStatus(StatusKind.POISON) || unit.hasStatus(StatusKind.BURN)) && hp > 0) {
            val dmg = max(6, (unit.maxHp * 0.07f).toInt())
            hp = max(1, hp - dmg) // DoT leaves 1 HP or chip on heroes unless hit
            val tag = if (unit.hasStatus(StatusKind.BURN)) "BURN" else "POISON"
            popups += BattlePopup(System.nanoTime() + 300, unit.uid, "-$dmg", callout = tag)
            logs += "${unit.name} takes $dmg $tag damage."
        }
        val decremented = unit.statuses.mapNotNull { st ->
            if (st.turnsRemaining <= 1) null else st.copy(turnsRemaining = st.turnsRemaining - 1)
        }
        return unit.copy(hp = hp, mp = mp, statuses = decremented)
    }

    private fun executeSingleEnemyTurn(state: BattleState, enemyIdx: Int): BattleState {
        val enemy = state.enemies.getOrNull(enemyIdx) ?: return state
        if (enemy.hp <= 0) return state

        var party = state.party
        val logs = state.logs.toMutableList()
        val popups = mutableListOf<BattlePopup>()

        // Tick DoTs on the enemy before acting
        var currentHp = enemy.hp
        if (enemy.hasStatus(StatusKind.BURN) || enemy.hasStatus(StatusKind.POISON)) {
            val dotDmg = max(10, (enemy.maxHp * 0.05f).toInt())
            currentHp = max(0, currentHp - dotDmg)
            val label = if (enemy.hasStatus(StatusKind.BURN)) "BURN" else "POISON"
            popups += BattlePopup(System.nanoTime() + 410, enemy.instanceId, "-$dotDmg", callout = label)
            logs += "${enemy.template.name} suffers $dotDmg $label damage!"
        }

        val decrementedStatuses = enemy.statuses.mapNotNull { st ->
            if (st.turnsRemaining <= 1) null else st.copy(turnsRemaining = st.turnsRemaining - 1)
        }

        if (currentHp <= 0) {
            val updatedEnemies = state.enemies.mapIndexed { i, e ->
                if (i == enemyIdx) e.copy(hp = 0, statuses = decrementedStatuses) else e
            }
            val nextState = state.copy(enemies = updatedEnemies, logs = logs.takeLast(6), popups = popups)
            return if (updatedEnemies.all { it.hp <= 0 }) finalizeVictory(nextState) else checkBossPhaseTransition(nextState)
        }

        if (enemy.hasStatus(StatusKind.STUN) || enemy.hasStatus(StatusKind.FROZEN)) {
            val stunLabel = if (enemy.hasStatus(StatusKind.FROZEN)) "FROZEN" else "STUNNED"
            val updatedEnemies = state.enemies.mapIndexed { i, e ->
                if (i == enemyIdx) e.copy(hp = currentHp, statuses = decrementedStatuses) else e
            }
            logs += "${enemy.template.name} is $stunLabel and skips its turn!"
            popups += BattlePopup(System.nanoTime() + 420, enemy.instanceId, stunLabel)
            return state.copy(enemies = updatedEnemies, logs = logs.takeLast(6), popups = popups)
        }

        val aliveAllies = party.withIndex().filter { it.value.hp > 0 }
        if (aliveAllies.isEmpty()) {
            return state.copy(outcome = BattleOutcome.DEFEAT)
        }

        val blindMiss = enemy.hasStatus(StatusKind.BLIND) && Random.nextFloat() < 0.42f
        if (blindMiss) {
            val updatedEnemies = state.enemies.mapIndexed { i, e ->
                if (i == enemyIdx) e.copy(hp = currentHp, statuses = decrementedStatuses) else e
            }
            logs += "${enemy.template.name} swings blindly and misses!"
            popups += BattlePopup(System.nanoTime() + 430, aliveAllies.first().value.uid, "MISS!")
            return state.copy(
                enemies = updatedEnemies,
                logs = logs.takeLast(6),
                popups = popups,
                lastAction = BattleActionEvent(
                    id = System.nanoTime(),
                    actorUid = enemy.instanceId,
                    actorName = if (enemy.phase >= 2) enemy.template.phase2Name ?: enemy.template.name else enemy.template.name,
                    actionLabel = "Missed Strike",
                    kind = BattleActionKind.ENEMY_ATTACK,
                    weaponStyle = enemy.template.weaponStyle,
                    targetHeroIndex = aliveAllies.first().index
                )
            )
        }

        val enemyElement = enemyElementFor(enemy.template)
        val usePhase2Special = (enemy.phase >= 2 && Random.nextFloat() < 0.58f) ||
            (enemy.template.isBoss && Random.nextFloat() < 0.35f) ||
            (!enemy.template.isBoss && Random.nextFloat() < 0.25f)

        val event: BattleActionEvent
        if (usePhase2Special && enemy.template.isBoss) {
            val specialName = if (enemy.phase >= 2) {
                enemy.template.phase2SkillName ?: "Crystal Cataclysm"
            } else {
                "${enemyElement.displayName} Tempest"
            }
            val atkMult = if (enemy.phase >= 2) 1.32f else 1.05f
            party = party.mapIndexed { idx, ally ->
                if (ally.hp <= 0) ally
                else {
                    val guardMult = when {
                        ally.hasStatus(StatusKind.SHIELD) -> 0.45f
                        ally.defending -> 0.50f
                        ally.hasStatus(StatusKind.PROTECT) -> 0.72f
                        else -> 1f
                    }
                    val raw = max(8, (enemy.template.atk * atkMult - ally.def * 0.45f).toInt())
                    val dmg = max(5, (raw * guardMult).toInt())
                    val limitGain = (dmg.toFloat() / ally.maxHp.toFloat() * 0.55f).coerceIn(0.08f, 0.30f)
                    popups += BattlePopup(System.nanoTime() + idx + 50, ally.uid, "-$dmg")
                    ally.copy(
                        hp = max(0, ally.hp - dmg),
                        limitGauge = (ally.limitGauge + limitGain).coerceAtMost(1f)
                    )
                }
            }
            val bossTitle = if (enemy.phase >= 2) enemy.template.phase2Name ?: enemy.template.name else enemy.template.name
            logs += "$bossTitle unleashes $specialName across the party!"
            event = BattleActionEvent(
                id = System.nanoTime(),
                actorUid = enemy.instanceId,
                actorName = bossTitle,
                actionLabel = specialName,
                kind = BattleActionKind.ENEMY_SPECIAL,
                element = enemyElement,
                weaponStyle = enemy.template.weaponStyle,
                targetAllAllies = true
            )
        } else {
            val chosen = aliveAllies.random()
            val target = chosen.value
            val guardMult = when {
                target.hasStatus(StatusKind.SHIELD) -> 0.42f
                target.defending -> 0.48f
                target.hasStatus(StatusKind.PROTECT) -> 0.72f
                else -> 1f
            }
            val atkBonus = if (enemy.phase >= 2) 1.38f else 1.22f
            val raw = max(6, (enemy.template.atk * atkBonus - target.def * 0.55f).toInt())
            val dmg = max(4, (raw * guardMult).toInt())
            val limitGain = (dmg.toFloat() / target.maxHp.toFloat() * 0.65f).coerceIn(0.10f, 0.35f)
            popups += BattlePopup(System.nanoTime() + chosen.index + 50, target.uid, "-$dmg")
            val enemyLabel = if (enemy.phase >= 2) enemy.template.phase2Name ?: enemy.template.name else enemy.template.name
            logs += "$enemyLabel strikes ${target.name} for $dmg!"
            party = party.mapIndexed { idx, u ->
                if (idx == chosen.index) {
                    u.copy(
                        hp = max(0, u.hp - dmg),
                        limitGauge = (u.limitGauge + limitGain).coerceAtMost(1f)
                    )
                } else u
            }
            event = BattleActionEvent(
                id = System.nanoTime(),
                actorUid = enemy.instanceId,
                actorName = enemyLabel,
                actionLabel = if (usePhase2Special) "${enemyElement.displayName} Strike" else "Strike",
                kind = if (usePhase2Special) BattleActionKind.ENEMY_SPECIAL else BattleActionKind.ENEMY_ATTACK,
                element = if (usePhase2Special) enemyElement else ElementType.NONE,
                weaponStyle = enemy.template.weaponStyle,
                targetHeroIndex = chosen.index
            )
        }

        val updatedEnemies = state.enemies.mapIndexed { i, e ->
            if (i == enemyIdx) e.copy(hp = currentHp, statuses = decrementedStatuses) else e
        }
        val outcome = if (party.all { it.hp <= 0 }) BattleOutcome.DEFEAT else BattleOutcome.ONGOING
        return state.copy(
            party = party,
            enemies = updatedEnemies,
            logs = logs.takeLast(6),
            popups = popups,
            lastAction = event,
            outcome = outcome
        )
    }

    /**
     * Triggers Phase 2 transformation when a boss falls below 50% HP.
     */
    fun triggerBossPhaseShift(state: BattleState): BattleState {
        val bossIdx = state.enemies.indexOfFirst { it.template.isBoss && it.hp > 0 && it.phase == 1 && it.hp <= it.maxHp / 2 }
        if (bossIdx < 0) return state.copy(pendingBossPhaseShift = false)
        val boss = state.enemies[bossIdx]
        val phase2Title = boss.template.phase2Name ?: "${boss.template.name} [Unleashed]"
        val updatedEnemies = state.enemies.mapIndexed { idx, e ->
            if (idx == bossIdx) e.copy(phase = 2, atbProgress = 0.72f) else e
        }
        return state.copy(
            enemies = updatedEnemies,
            bossPhase = 2,
            pendingBossPhaseShift = false,
            logs = (state.logs + "PHASE 2: $phase2Title awakens with furious power!").takeLast(6),
            popups = listOf(BattlePopup(System.nanoTime(), boss.instanceId, "PHASE II!", isCrit = true)),
            lastAction = BattleActionEvent(
                id = System.nanoTime(),
                actorUid = boss.instanceId,
                actorName = phase2Title,
                actionLabel = "Phase II Awakening",
                kind = BattleActionKind.BOSS_PHASE_SHIFT,
                element = enemyElementFor(boss.template),
                targetEnemyIndex = bossIdx
            )
        )
    }

    private fun enemyElementFor(template: EnemyTemplate): ElementType = when {
        template.id.contains("djinn_gales") || template.id.contains("harpy") -> ElementType.WIND
        template.id.contains("djinn_embers") -> ElementType.FIRE
        template.id.contains("kraken") || template.id.contains("wraith") -> ElementType.ICE
        template.id.contains("colossus") || template.id.contains("golem") -> ElementType.EARTH
        template.id.contains("xande") -> ElementType.DARK
        else -> ElementType.NONE
    }

    private fun checkBossPhaseTransition(state: BattleState): BattleState {
        val shouldTrigger = state.enemies.any {
            it.template.isBoss && it.hp > 0 && it.phase == 1 && it.hp <= it.maxHp / 2
        }
        return if (shouldTrigger) state.copy(pendingBossPhaseShift = true) else state
    }

    // --- PLAYER COMMANDS FOR READY HERO ---

    fun applyHeroBasicAttack(state: BattleState, hero: HeroSave): BattleState {
        val actorIdx = state.activeHeroIndex
        val actor = state.party.getOrNull(actorIdx) ?: return state
        val targetIdx = firstAliveEnemyIndex(state.enemies, state.selectedEnemyIndex)
        val enemy = state.enemies.getOrNull(targetIdx) ?: return state

        val infusedElement = if (actor.isPlayerHero) {
            GameCatalog.itemsById[hero.equippedWeaponId]?.let {
                val raw = hero.gearElements[it.id] ?: "NONE"
                ElementType.entries.firstOrNull { e -> e.name == raw } ?: ElementType.NONE
            } ?: ElementType.NONE
        } else ElementType.NONE

        val attuneRank = (hero.skillRanks["p_stormcaller"] ?: 0L).toInt()
        val wMult = weatherMultiplier(infusedElement, state.weather, attuneRank)
        val (weakMult, weakTag) = elementalInfo(infusedElement, enemy.template)
        val atkBuffMult = if (actor.hasStatus(StatusKind.ATK_UP)) 1.28f else 1f
        val defDownMult = if (enemy.hasStatus(StatusKind.DEF_DOWN)) 1.28f else 1f
        val isCrit = Random.nextFloat() < actor.critChance
        val critMult = if (isCrit) 1.65f else 1f

        val base = max(10, (actor.atk * 1.48f - enemy.template.def * 0.55f).toInt())
        val dmg = if (weakMult == 0f) 0 else max(8, (base * wMult * weakMult * atkBuffMult * defDownMult * critMult).toInt())

        val newEnemies = state.enemies.mapIndexed { i, e ->
            if (i == targetIdx) e.copy(hp = max(0, e.hp - dmg)) else e
        }
        val limitGain = 0.14f + (if (isCrit) 0.12f else 0f) + (if (weakMult > 1f) 0.10f else 0f)
        val newParty = consumeHeroTurn(state.party, actorIdx, limitGain = limitGain)

        val tag = buildString {
            append("${actor.name} strikes ${enemy.template.name} for $dmg!")
            if (isCrit) append(" CRIT!")
            if (weakTag != null) append(" $weakTag")
        }
        val popup = BattlePopup(
            id = System.nanoTime(),
            targetId = enemy.instanceId,
            text = if (dmg == 0) "0" else if (isCrit) "$dmg!" else "$dmg",
            isCrit = isCrit || weakMult > 1f,
            callout = if (isCrit) "CRIT!" else weakTag
        )
        val actionEv = BattleActionEvent(
            id = System.nanoTime(),
            actorUid = actor.uid,
            actorName = actor.name,
            actionLabel = "Attack",
            kind = BattleActionKind.ATTACK,
            element = infusedElement,
            weaponStyle = actor.weaponStyle,
            isCritical = isCrit,
            weaknessTag = weakTag,
            targetEnemyIndex = targetIdx
        )
        return finalizeHeroAction(
            state.copy(
                party = newParty,
                enemies = newEnemies,
                logs = (state.logs + tag).takeLast(6),
                popups = listOf(popup),
                lastAction = actionEv
            )
        )
    }

    fun applyHeroDefend(state: BattleState): BattleState {
        val actorIdx = state.activeHeroIndex
        val actor = state.party.getOrNull(actorIdx) ?: return state
        val mpGain = max(5, actor.maxMp / 7)
        val updatedParty = consumeHeroTurn(state.party, actorIdx, limitGain = 0.12f).mapIndexed { idx, u ->
            if (idx == actorIdx) u.copy(defending = true, mp = (u.mp + mpGain).coerceAtMost(u.maxMp)) else u
        }
        return finalizeHeroAction(
            state.copy(
                party = updatedParty,
                logs = (state.logs + "${actor.name} guards (+$mpGain MP).").takeLast(6),
                popups = listOf(BattlePopup(System.nanoTime(), actor.uid, "+$mpGain MP", isHeal = true, callout = "GUARD")),
                lastAction = BattleActionEvent(
                    id = System.nanoTime(),
                    actorUid = actor.uid,
                    actorName = actor.name,
                    actionLabel = "Defend",
                    kind = BattleActionKind.DEFEND,
                    targetHeroIndex = actorIdx
                )
            )
        )
    }

    fun applyHeroSkill(state: BattleState, hero: HeroSave, skill: SkillDefinition): BattleState {
        val actorIdx = state.activeHeroIndex
        val actor = state.party.getOrNull(actorIdx) ?: return state
        val rank = if (actor.isPlayerHero) (hero.skillRanks[skill.id] ?: 1L).toInt().coerceIn(1, 3) else 2
        val mpReduction = if (actor.isPlayerHero && (hero.skillRanks["p_mana_well"] ?: 0L) > 0) 0.85f else 1f
        val actualCost = max(1, (skill.mpCost * mpReduction).toInt())
        if (actor.mp < actualCost) {
            return state.copy(logs = (state.logs + "Not enough MP for ${skill.name}!").takeLast(6))
        }

        var party = consumeHeroTurn(state.party, actorIdx, mpCost = actualCost, limitGain = 0.18f)
        var enemies = state.enemies
        val popups = mutableListOf<BattlePopup>()
        val rankMult = 1f + (rank - 1) * 0.22f
        val attuneRank = (hero.skillRanks["p_stormcaller"] ?: 0L).toInt()
        val wMult = weatherMultiplier(skill.element, state.weather, attuneRank)
        var primaryTargetIdx: Int? = null
        var primaryHeroTarget: Int? = null
        var firstWeakTag: String? = null
        var anyCrit = false
        val logText: String

        if (skill.isHealing) {
            val healBase = ((actor.mag * 1.65f + 24f) * skill.powerMultiplier * rankMult * wMult).toInt()
            val clericBonus = if (actor.jobId == "white_mage") 1.25f else 1f
            val finalHeal = max(22, (healBase * clericBonus).toInt())
            party = when (skill.target) {
                SkillTarget.SELF -> party.mapIndexed { idx, u ->
                    if (idx == actorIdx && u.hp > 0) {
                        primaryHeroTarget = idx
                        popups += BattlePopup(System.nanoTime() + idx, u.uid, "+$finalHeal", isHeal = true)
                        u.copy(hp = (u.hp + finalHeal).coerceAtMost(u.maxHp))
                    } else u
                }
                SkillTarget.ALL_ALLIES -> party.mapIndexed { idx, u ->
                    if (u.hp > 0) {
                        popups += BattlePopup(System.nanoTime() + idx, u.uid, "+$finalHeal", isHeal = true)
                        var updated = u.copy(hp = (u.hp + finalHeal).coerceAtMost(u.maxHp))
                        if (skill.inflictsStatus == StatusKind.REGEN) {
                            updated = updated.withStatus(StatusKind.REGEN, 3)
                        }
                        updated
                    } else u
                }
                else -> {
                    val chosenIdx = state.selectedAllyIndex.takeIf { party.getOrNull(it)?.hp ?: 0 > 0 }
                        ?: party.withIndex().filter { it.value.hp > 0 }.minByOrNull { it.value.hp }?.index
                        ?: actorIdx
                    primaryHeroTarget = chosenIdx
                    party.mapIndexed { idx, u ->
                        if (idx == chosenIdx) {
                            popups += BattlePopup(System.nanoTime() + idx, u.uid, "+$finalHeal", isHeal = true)
                            u.copy(hp = (u.hp + finalHeal).coerceAtMost(u.maxHp))
                        } else u
                    }
                }
            }
            logText = "${actor.name} casts ${skill.name}! Restored $finalHeal HP."
        } else if (skill.appliesBuff != null || (skill.inflictsStatus != null && skill.inflictsStatus.isBuff)) {
            val statusKind = skill.inflictsStatus ?: when (skill.appliesBuff) {
                "HASTE" -> StatusKind.HASTE
                "SHIELD" -> StatusKind.SHIELD
                "REGEN" -> StatusKind.REGEN
                "ATK_UP" -> StatusKind.ATK_UP
                else -> StatusKind.PROTECT
            }
            party = when (skill.target) {
                SkillTarget.ALL_ALLIES -> party.mapIndexed { idx, u ->
                    if (u.hp > 0) {
                        popups += BattlePopup(System.nanoTime() + idx, u.uid, statusKind.shortTag, isHeal = true, callout = statusKind.label)
                        u.withStatus(statusKind, 3)
                    } else u
                }
                else -> party.mapIndexed { idx, u ->
                    if (idx == actorIdx) {
                        primaryHeroTarget = idx
                        popups += BattlePopup(System.nanoTime() + idx, u.uid, statusKind.shortTag, isHeal = true, callout = statusKind.label)
                        u.withStatus(statusKind, 3).copy(defending = statusKind == StatusKind.SHIELD)
                    } else u
                }
            }
            logText = "${actor.name} invokes ${skill.name} (${statusKind.label})!"
        } else {
            val usesMagic = skill.isMagic || (skill.element != ElementType.NONE && actor.mag > actor.atk)
            val offensiveStat = when {
                actor.jobId == "runesmith" -> (actor.atk + actor.mag) * 0.68f
                usesMagic -> actor.mag * 1.68f
                else -> actor.atk * 1.58f
            }
            val targets = if (skill.target == SkillTarget.ALL_ENEMIES) {
                enemies.indices.filter { enemies[it].hp > 0 }
            } else {
                listOf(firstAliveEnemyIndex(enemies, state.selectedEnemyIndex))
            }
            primaryTargetIdx = targets.firstOrNull()
            var totalDealt = 0
            val atkBuffMult = if (actor.hasStatus(StatusKind.ATK_UP)) 1.28f else 1f

            enemies = enemies.mapIndexed { idx, e ->
                if (idx in targets && e.hp > 0) {
                    val (weakMult, weakTag) = elementalInfo(skill.element, e.template)
                    if (firstWeakTag == null && weakTag != null) firstWeakTag = weakTag
                    val pierce = if (actor.jobId == "dragoon" || skill.element == ElementType.ASTRAL) 0.55f else 1f
                    val defDownMult = if (e.hasStatus(StatusKind.DEF_DOWN)) 1.25f else 1f
                    val isCrit = Random.nextFloat() < (actor.critChance + 0.06f)
                    if (isCrit) anyCrit = true
                    val critMult = if (isCrit) 1.45f else 1f
                    val raw = max(14, (offensiveStat * skill.powerMultiplier * rankMult - e.template.def * 0.42f * pierce).toInt())
                    val dmg = if (weakMult == 0f) 0 else max(10, (raw * wMult * weakMult * atkBuffMult * defDownMult * critMult).toInt())
                    totalDealt += dmg

                    var updatedEnemy = e.copy(hp = max(0, e.hp - dmg))
                    var statusAppliedTag: String? = null
                    val shockChance = if (state.weather == WeatherType.THUNDERSTORM && skill.element == ElementType.LIGHTNING) 0.40f else 0f
                    if (skill.inflictsStatus != null && !skill.inflictsStatus.isBuff && weakMult > 0f && Random.nextFloat() <= skill.statusChance) {
                        updatedEnemy = updatedEnemy.withStatus(skill.inflictsStatus, 2)
                        statusAppliedTag = skill.inflictsStatus.shortTag
                    } else if (shockChance > 0f && Random.nextFloat() < shockChance) {
                        updatedEnemy = updatedEnemy.withStatus(StatusKind.STUN, 1)
                        statusAppliedTag = "STUN"
                    }

                    popups += BattlePopup(
                        id = System.nanoTime() + idx,
                        targetId = e.instanceId,
                        text = if (dmg == 0) "0" else if (isCrit) "$dmg!" else "$dmg",
                        isCrit = isCrit || weakMult > 1f,
                        callout = weakTag ?: statusAppliedTag ?: if (isCrit) "CRIT!" else null
                    )
                    updatedEnemy
                } else e
            }
            logText = "${actor.name} uses ${skill.name} for $totalDealt total dmg!"
        }

        val kind = when {
            skill.isHealing -> BattleActionKind.SKILL_HEAL
            skill.appliesBuff != null || (skill.inflictsStatus?.isBuff == true) -> BattleActionKind.SKILL_BUFF
            skill.isMagic -> BattleActionKind.MAGIC_OFFENSE
            else -> BattleActionKind.SKILL_OFFENSE
        }

        val actionEv = BattleActionEvent(
            id = System.nanoTime(),
            actorUid = actor.uid,
            actorName = actor.name,
            actionLabel = skill.name,
            kind = kind,
            element = skill.element,
            weaponStyle = skill.weaponStyle ?: actor.weaponStyle,
            isCritical = anyCrit,
            weaknessTag = firstWeakTag,
            statusApplied = skill.inflictsStatus,
            targetEnemyIndex = if (kind == BattleActionKind.SKILL_OFFENSE || kind == BattleActionKind.MAGIC_OFFENSE) primaryTargetIdx else null,
            targetHeroIndex = primaryHeroTarget,
            targetAllEnemies = skill.target == SkillTarget.ALL_ENEMIES,
            targetAllAllies = skill.target == SkillTarget.ALL_ALLIES
        )
        return finalizeHeroAction(
            state.copy(
                party = party,
                enemies = enemies,
                logs = (state.logs + logText).takeLast(6),
                popups = popups,
                lastAction = actionEv
            )
        )
    }

    fun applyHeroSummon(state: BattleState, summon: SummonDefinition): BattleState {
        if (state.summonUsedThisBattle) {
            return state.copy(logs = (state.logs + "Summon already invoked in this battle!").takeLast(6))
        }
        val actorIdx = state.activeHeroIndex
        val actor = state.party.getOrNull(actorIdx) ?: return state
        if (actor.mp < summon.mpCost) {
            return state.copy(logs = (state.logs + "Need ${summon.mpCost} MP to summon ${summon.name}!").takeLast(6))
        }

        var party = consumeHeroTurn(state.party, actorIdx, mpCost = summon.mpCost, limitGain = 0.25f)
        val popups = mutableListOf<BattlePopup>()
        var totalDmg = 0
        var anyWeak = false

        val enemies = state.enemies.mapIndexed { idx, e ->
            if (e.hp <= 0) e
            else {
                val (weakMult, weakTag) = elementalInfo(summon.element, e.template)
                if (weakMult > 1f) anyWeak = true
                val defBypass = if (summon.element == ElementType.ASTRAL) 0.25f else 0.45f
                val statBase = max(actor.mag, actor.atk) * 1.95f + 40f
                val raw = max(35, (statBase * summon.powerMultiplier - e.template.def * defBypass).toInt())
                val dmg = if (weakMult == 0f) 0 else max(30, (raw * weakMult).toInt())
                totalDmg += dmg
                val updated = if (summon.statusInflicted != null && weakMult > 0f) {
                    e.withStatus(summon.statusInflicted, 2)
                } else e
                popups += BattlePopup(
                    id = System.nanoTime() + idx,
                    targetId = e.instanceId,
                    text = "$dmg!",
                    isCrit = true,
                    callout = weakTag ?: summon.statusInflicted?.shortTag
                )
                updated.copy(hp = max(0, updated.hp - dmg))
            }
        }

        // Summoning also inspires allies slightly
        party = party.map { u -> if (u.hp > 0) u.copy(limitGauge = (u.limitGauge + 0.12f).coerceAtMost(1f)) else u }

        val actionEv = BattleActionEvent(
            id = System.nanoTime(),
            actorUid = actor.uid,
            actorName = actor.name,
            actionLabel = "${summon.name}: ${summon.title}",
            kind = BattleActionKind.SUMMON,
            element = summon.element,
            summonId = summon.id,
            isCritical = true,
            weaknessTag = if (anyWeak) "WEAK!" else null,
            statusApplied = summon.statusInflicted,
            targetAllEnemies = true
        )
        return finalizeHeroAction(
            state.copy(
                party = party,
                enemies = enemies,
                summonUsedThisBattle = true,
                logs = (state.logs + "${actor.name} summoned ${summon.name}! Dealt $totalDmg total damage!").takeLast(6),
                popups = popups,
                lastAction = actionEv
            )
        )
    }

    fun applyHeroLimitBreak(state: BattleState): BattleState {
        val actorIdx = state.activeHeroIndex
        val actor = state.party.getOrNull(actorIdx) ?: return state
        if (actor.limitGauge < 1f) return state

        val limitDef = GameCatalog.limitBreaksByJob[actor.jobId]
            ?: GameCatalog.limitBreaksByJob.getValue("onion_knight")

        var party = consumeHeroTurn(state.party, actorIdx, limitGain = 0f).mapIndexed { idx, u ->
            if (idx == actorIdx) u.copy(limitGauge = 0f) else u
        }
        val popups = mutableListOf<BattlePopup>()
        var enemies = state.enemies

        if (limitDef.isHealing) {
            party = party.mapIndexed { idx, u ->
                val reviveBase = if (u.hp <= 0) (u.maxHp * 0.45f).toInt() else u.hp
                val heal = max(40, (u.maxHp * 0.65f).toInt())
                val healed = (reviveBase + heal).coerceAtMost(u.maxHp)
                popups += BattlePopup(System.nanoTime() + idx, u.uid, "+$heal", isHeal = true, callout = "LIMIT!")
                var nextUnit = u.withoutDebuffs().copy(hp = healed)
                if (limitDef.statusApplied != null && limitDef.statusApplied.isBuff) {
                    nextUnit = nextUnit.withStatus(limitDef.statusApplied, 3)
                }
                nextUnit
            }
        } else if (limitDef.statusApplied != null && limitDef.statusApplied.isBuff) {
            party = party.map { u -> if (u.hp > 0) u.withStatus(limitDef.statusApplied, 3) else u }
        }

        val targets = if (limitDef.target == SkillTarget.ALL_ENEMIES) {
            enemies.indices.filter { enemies[it].hp > 0 }
        } else {
            listOf(firstAliveEnemyIndex(enemies, state.selectedEnemyIndex))
        }

        var totalDmg = 0
        if (!limitDef.isHealing && limitDef.powerMultiplier > 0f) {
            val basePower = max(actor.atk, actor.mag) * 1.95f
            enemies = enemies.mapIndexed { idx, e ->
                if (idx in targets && e.hp > 0) {
                    val (weakMult, weakTag) = elementalInfo(limitDef.element, e.template)
                    val mult = if (weakMult == 0f) 0.5f else weakMult
                    val dmg = max(45, ((basePower * limitDef.powerMultiplier - e.template.def * 0.25f) * mult).toInt())
                    totalDmg += dmg
                    var updated = e.copy(hp = max(0, e.hp - dmg))
                    if (limitDef.statusApplied != null && !limitDef.statusApplied.isBuff) {
                        updated = updated.withStatus(limitDef.statusApplied, 2)
                    }
                    popups += BattlePopup(
                        id = System.nanoTime() + 50 + idx,
                        targetId = e.instanceId,
                        text = "$dmg!",
                        isCrit = true,
                        callout = weakTag ?: "LIMIT!"
                    )
                    updated
                } else e
            }
        }

        val summary = buildString {
            append("LIMIT BREAK: ${actor.name} unleashes ${limitDef.name}!")
            if (totalDmg > 0) append(" ($totalDmg dmg)")
        }

        val actionEv = BattleActionEvent(
            id = System.nanoTime(),
            actorUid = actor.uid,
            actorName = actor.name,
            actionLabel = limitDef.name,
            kind = BattleActionKind.LIMIT_BREAK,
            element = limitDef.element,
            weaponStyle = actor.weaponStyle,
            limitJobId = actor.jobId,
            isCritical = true,
            statusApplied = limitDef.statusApplied,
            targetEnemyIndex = if (limitDef.target != SkillTarget.ALL_ENEMIES && !limitDef.isHealing) targets.firstOrNull() else null,
            targetAllEnemies = limitDef.target == SkillTarget.ALL_ENEMIES,
            targetAllAllies = limitDef.isHealing
        )

        return finalizeHeroAction(
            state.copy(
                party = party,
                enemies = enemies,
                logs = (state.logs + summary).takeLast(6),
                popups = popups,
                lastAction = actionEv
            )
        )
    }

    fun applyHeroItem(state: BattleState, itemId: String): BattleState {
        val item = GameCatalog.itemsById[itemId] ?: return state
        val actorIdx = state.activeHeroIndex
        val actor = state.party.getOrNull(actorIdx) ?: return state
        val targetIdx = if (item.revive) {
            state.party.indexOfFirst { it.hp <= 0 }.takeIf { it >= 0 } ?: actorIdx
        } else {
            state.selectedAllyIndex.takeIf { state.party.getOrNull(it)?.hp ?: 0 > 0 }
                ?: state.party.withIndex().filter { it.value.hp > 0 }.minByOrNull { it.value.hp }?.index
                ?: actorIdx
        }

        val party = consumeHeroTurn(state.party, actorIdx, limitGain = 0.08f).mapIndexed { idx, u ->
            if (idx == targetIdx) {
                val baseHp = if (u.hp <= 0 && item.revive) (u.maxHp * 0.6f).toInt() else u.hp
                val cleaned = if (item.cleanse) u.withoutDebuffs() else u
                cleaned.copy(
                    hp = (baseHp + item.hpRestore).coerceAtMost(u.maxHp),
                    mp = (cleaned.mp + item.mpRestore).coerceAtMost(u.maxMp)
                )
            } else u
        }

        val targetUnit = party[targetIdx]
        val popupText = when {
            item.cleanse && item.hpRestore == 0 -> "CURED"
            item.hpRestore > 0 -> "+${item.hpRestore}"
            else -> "+${item.mpRestore} MP"
        }

        return finalizeHeroAction(
            state.copy(
                party = party,
                logs = (state.logs + "${actor.name} used ${item.name} on ${targetUnit.name}!").takeLast(6),
                popups = listOf(BattlePopup(System.nanoTime(), targetUnit.uid, popupText, isHeal = true, callout = item.name)),
                lastAction = BattleActionEvent(
                    id = System.nanoTime(),
                    actorUid = actor.uid,
                    actorName = actor.name,
                    actionLabel = item.name,
                    kind = BattleActionKind.ITEM,
                    targetHeroIndex = targetIdx
                )
            )
        )
    }

    fun attemptFlee(state: BattleState): BattleState {
        if (state.isBossBattle) {
            return state.copy(logs = (state.logs + "Cannot flee from a Crystal Boss!").takeLast(6))
        }
        return if (Random.nextFloat() < 0.78f) {
            state.copy(outcome = BattleOutcome.FLED, logs = (state.logs + "Escaped safely!").takeLast(6))
        } else {
            val actorIdx = state.activeHeroIndex
            val nextParty = if (actorIdx >= 0) consumeHeroTurn(state.party, actorIdx) else state.party
            val nextQueue = state.readyHeroQueue.drop(1)
            state.copy(
                party = nextParty,
                readyHeroQueue = nextQueue,
                activeHeroIndex = nextQueue.firstOrNull() ?: -1,
                logs = (state.logs + "Escape blocked!").takeLast(6)
            )
        }
    }

    private fun consumeHeroTurn(
        party: List<BattleUnit>,
        actorIdx: Int,
        mpCost: Int = 0,
        limitGain: Float = 0f
    ): List<BattleUnit> {
        return party.mapIndexed { idx, u ->
            if (idx == actorIdx) {
                u.copy(
                    mp = max(0, u.mp - mpCost),
                    atbProgress = 0f,
                    limitGauge = (u.limitGauge + limitGain).coerceAtMost(1f)
                )
            } else u
        }
    }

    private fun finalizeHeroAction(state: BattleState): BattleState {
        if (state.enemies.all { it.hp <= 0 }) {
            return finalizeVictory(state)
        }
        val remainingQueue = state.readyHeroQueue.drop(1).filter { idx ->
            (state.party.getOrNull(idx)?.hp ?: 0) > 0
        }
        val nextHero = remainingQueue.firstOrNull() ?: -1
        val nextSelectedEnemy = firstAliveEnemyIndex(state.enemies, state.selectedEnemyIndex)
        return checkBossPhaseTransition(
            state.copy(
                readyHeroQueue = remainingQueue,
                activeHeroIndex = nextHero,
                selectedEnemyIndex = nextSelectedEnemy
            )
        )
    }

    private fun finalizeVictory(state: BattleState): BattleState {
        val xp = state.enemies.sumOf { it.template.xpReward }
        val gil = state.enemies.sumOf { it.template.gilReward }
        val drops = state.enemies.mapNotNull { e ->
            if (e.template.dropItemIds.isNotEmpty() && (e.template.isBoss || Random.nextFloat() < 0.72f)) {
                e.template.dropItemIds.random()
            } else null
        }
        return state.copy(
            outcome = BattleOutcome.VICTORY,
            readyHeroQueue = emptyList(),
            activeHeroIndex = -1,
            pendingBossPhaseShift = false,
            rewardXp = xp,
            rewardGil = gil,
            droppedItems = drops,
            logs = (state.logs + "Victory! Gained $xp XP & $gil Gil!").takeLast(6)
        )
    }

    private fun firstAliveEnemyIndex(enemies: List<BattleEnemy>, preferred: Int): Int {
        if (enemies.getOrNull(preferred)?.hp ?: 0 > 0) return preferred
        return enemies.indexOfFirst { it.hp > 0 }.coerceAtLeast(0)
    }
}

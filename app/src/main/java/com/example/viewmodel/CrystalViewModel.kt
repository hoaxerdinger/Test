package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ChiptuneAudioEngine
import com.example.audio.ChiptuneTrack
import com.example.audio.SfxType
import com.example.data.CrystalRepository
import com.example.data.GameCatalog
import com.example.data.LocalGuestStore
import com.example.model.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab {
    WORLD,
    HERO,
    FORGE,
    QUESTS,
    COOP
}

class CrystalViewModel(
    private val repository: CrystalRepository?,
    private val guestStore: LocalGuestStore?,
    private val currentUserId: String,
    val isGuestMode: Boolean,
    val audio: ChiptuneAudioEngine
) : ViewModel() {

    private var saveInitializedAttempted = false

    val heroState: StateFlow<UiState<HeroSave>> = (
        if (isGuestMode && guestStore != null) {
            guestStore.heroFlow.map<HeroSave, UiState<HeroSave>> { UiState.Success(it) }
        } else if (repository != null) {
            repository.observeHeroSave(currentUserId)
                .map<HeroSave?, UiState<HeroSave>> { save ->
                    if (save == null) {
                        if (!saveInitializedAttempted) {
                            saveInitializedAttempted = true
                            viewModelScope.launch { repository.createInitialHeroSave("Luneth") }
                        }
                        UiState.Loading
                    } else {
                        UiState.Success(save)
                    }
                }
        } else {
            flowOf(UiState.Error("Save storage unavailable."))
        }
        )
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w("CrystalVM", "Error observing hero save", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load hero save"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val myPartiesState: StateFlow<UiState<List<PartyRoom>>> = (
        if (isGuestMode || repository == null) {
            flowOf<UiState<List<PartyRoom>>>(UiState.Success(emptyList()))
        } else {
            repository.observeMyParties(currentUserId)
                .map<List<PartyRoom>, UiState<List<PartyRoom>>> { UiState.Success(it) }
        }
        )
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w("CrystalVM", "Error observing parties", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load co-op parties"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _activeRoomCode = MutableStateFlow<String?>(null)
    val activeRoomCode: StateFlow<String?> = _activeRoomCode.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activePartyRoom: StateFlow<PartyRoom?> = _activeRoomCode
        .flatMapLatest { code ->
            if (code == null || isGuestMode || repository == null) flowOf(null)
            else repository.observePartyRoom(code).catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _selectedTab = MutableStateFlow(MainTab.WORLD)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _battleState = MutableStateFlow<BattleState?>(null)
    val battleState: StateFlow<BattleState?> = _battleState.asStateFlow()

    private val _storyChapterModal = MutableStateFlow<StoryChapter?>(null)
    val storyChapterModal: StateFlow<StoryChapter?> = _storyChapterModal.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isMuted = MutableStateFlow(audio.isMuted)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private var stepsSinceEncounter = 0
    private var battleMenuPaused = false
    private var choreographyLockUntilMs = 0L
    private var atbTickerJob: kotlinx.coroutines.Job? = null

    init {
        // Organic dynamic weather cycle every 45 seconds while exploring
        viewModelScope.launch {
            while (true) {
                delay(45_000L)
                val hero = (heroState.value as? UiState.Success)?.data ?: continue
                if (_battleState.value == null) {
                    val nextWeather = WeatherType.entries.random()
                    if (nextWeather.name != hero.weather) {
                        persistHero(hero.copy(weather = nextWeather.name))
                        _statusBanner.value = "Weather shifted to ${nextWeather.displayName}!"
                    }
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        audio.playSfx(SfxType.CURSOR)
        _selectedTab.value = tab
        if (_battleState.value == null) {
            audio.playTrack(ChiptuneTrack.OVERWORLD)
        }
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        audio.setMuted(next)
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun dismissStoryModal() {
        _storyChapterModal.value = null
    }

    fun openStoryChapter(chapterNum: Int) {
        _storyChapterModal.value = GameCatalog.chapters.firstOrNull { it.chapter == chapterNum }
    }

    private fun currentHero(): HeroSave? = (heroState.value as? UiState.Success)?.data

    private fun persistHero(updated: HeroSave) {
        if (isGuestMode && guestStore != null) {
            guestStore.save(updated)
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            val res = repo.saveHeroProgress(updated)
            res.onFailure { _statusBanner.value = it.localizedMessage ?: "Cloud save error" }
        }
    }

    // --- OVERWORLD MOVEMENT & EXPLORATION ---

    fun moveHero(dx: Int, dy: Int) {
        val hero = currentHero() ?: return
        if (_battleState.value != null) return
        val nx = (hero.mapX.toInt() + dx).coerceIn(0, GameCatalog.MAP_WIDTH - 1)
        val ny = (hero.mapY.toInt() + dy).coerceIn(0, GameCatalog.MAP_HEIGHT - 1)
        if (!GameCatalog.isWalkable(nx, ny)) {
            _statusBanner.value = "Impassable terrain ahead!"
            return
        }
        audio.playSfx(SfxType.CURSOR)
        val tile = GameCatalog.tileAt(nx, ny)
        val updated = hero.copy(mapX = nx.toLong(), mapY = ny.toLong())
        persistHero(updated)

        val poi = GameCatalog.poiAt(nx, ny)
        if (poi != null) {
            _statusBanner.value = "Arrived at ${poi.name} — tap Interact!"
            stepsSinceEncounter = 0
            return
        }

        stepsSinceEncounter++
        if (tile != TileType.TOWN && stepsSinceEncounter >= 4 && Random.nextFloat() < 0.35f) {
            stepsSinceEncounter = 0
            val count = if (updated.soloPartyMode) 1 else Random.nextInt(1, 3)
            val foes = List(count) { GameCatalog.randomEnemyForTile(tile, updated.level.toInt()) }
            startBattle(updated, foes, isBoss = false)
        }
    }

    fun triggerPatrolBattle() {
        val hero = currentHero() ?: return
        val tile = GameCatalog.tileAt(hero.mapX.toInt(), hero.mapY.toInt())
        val count = if (hero.soloPartyMode) 1 else 2
        val foes = List(count) { GameCatalog.randomEnemyForTile(tile, hero.level.toInt()) }
        startBattle(hero, foes, isBoss = false)
    }

    fun interactCurrentTile() {
        val hero = currentHero() ?: return
        val poi = GameCatalog.poiAt(hero.mapX.toInt(), hero.mapY.toInt())
        if (poi == null) {
            triggerPatrolBattle()
            return
        }
        when {
            poi.bossId != null -> {
                if (hero.storyChapter.toInt() < poi.chapterRequired) {
                    _statusBanner.value = "Clear Chapter ${poi.chapterRequired - 1} first to unlock ${poi.name}!"
                    return
                }
                val boss = GameCatalog.enemiesById[poi.bossId] ?: return
                startBattle(hero, listOf(boss), isBoss = true, bossChapter = poi.chapterRequired)
            }
            poi.isInn -> restAtInn()
            poi.isForge -> selectTab(MainTab.FORGE)
        }
    }

    fun restAtInn() {
        val hero = currentHero() ?: return
        val stats = GameCatalog.computeStats(hero)
        audio.playSfx(SfxType.HEAL)
        persistHero(hero.copy(currentHp = stats.maxHp.toLong(), currentMp = stats.maxMp.toLong()))
        _statusBanner.value = "Rested at the Crystal Inn — HP & MP fully restored!"
    }

    fun cycleWeatherManually() {
        val hero = currentHero() ?: return
        val entries = WeatherType.entries
        val next = entries[(entries.indexOf(WeatherType.fromKey(hero.weather)) + 1) % entries.size]
        audio.playSfx(SfxType.MAGIC)
        persistHero(hero.copy(weather = next.name))
        _statusBanner.value = "Weather Altar invoked: ${next.displayName}"
    }

    fun toggleSoloPartyMode() {
        val hero = currentHero() ?: return
        val next = !hero.soloPartyMode
        audio.playSfx(SfxType.CURSOR)
        persistHero(hero.copy(soloPartyMode = next))
        _statusBanner.value = if (next) "Switched to Lone Hero (Solo Mode)" else "Switched to 4-Hero Companion Party"
    }

    // --- WAIT-MODE ATB TURN-BASED COMBAT ---

    private fun resolveBattleBiome(tile: TileType, enemies: List<EnemyTemplate>): BattleBiome {
        val bossId = enemies.firstOrNull { it.isBoss }?.id ?: ""
        return when {
            bossId.contains("djinn_gales") || tile == TileType.SHRINE -> BattleBiome.CRYSTAL_SHRINE
            bossId.contains("djinn_embers") || tile == TileType.SAND -> BattleBiome.VOLCANO_CAVERN
            bossId.contains("kraken") || bossId.contains("frost") || tile == TileType.SNOW -> BattleBiome.FROST_CITADEL
            bossId.contains("colossus") || bossId.contains("xande") || tile == TileType.DUNGEON -> BattleBiome.ASTRAL_VOID
            else -> BattleBiome.MEADOW_RUINS
        }
    }

    fun startShowcaseBattle() {
        val hero = currentHero() ?: return
        val boss = GameCatalog.enemiesById["djinn_gales"] ?: GameCatalog.enemies.first()
        val escort = GameCatalog.enemiesById["sky_harpy"] ?: GameCatalog.enemies.first()
        val boostedHero = hero.copy(
            soloPartyMode = false,
            currentMp = max(hero.currentMp, 60L)
        )
        val initial = BattleEngine.createEncounter(
            hero = boostedHero,
            enemies = listOf(boss, escort),
            weather = WeatherType.fromKey(hero.weather),
            isBoss = true,
            bossChapter = null,
            biome = BattleBiome.CRYSTAL_SHRINE
        )
        val readyParty = initial.party.mapIndexed { idx, unit ->
            if (idx == 0) unit.copy(atbProgress = 1f, limitGauge = 1f, mp = max(unit.mp, 60))
            else unit.copy(mp = max(unit.mp, 45))
        }
        battleMenuPaused = false
        choreographyLockUntilMs = System.currentTimeMillis() + 650L
        _battleState.value = initial.copy(
            party = readyParty,
            readyHeroQueue = listOf(0),
            activeHeroIndex = 0,
            logs = listOf("HD-2D SHOWCASE: Try Magic, Summon, Limit Break, or Attack!")
        )
        audio.playTrack(ChiptuneTrack.BOSS)
        startAtbTicker()
    }

    private fun startBattle(
        hero: HeroSave,
        enemies: List<EnemyTemplate>,
        isBoss: Boolean,
        bossChapter: Int? = null
    ) {
        val weather = WeatherType.fromKey(hero.weather)
        val tile = GameCatalog.tileAt(hero.mapX.toInt(), hero.mapY.toInt())
        val biome = resolveBattleBiome(tile, enemies)
        battleMenuPaused = false
        choreographyLockUntilMs = System.currentTimeMillis() + 650L
        _battleState.value = BattleEngine.createEncounter(hero, enemies, weather, isBoss, bossChapter, biome)
        audio.playTrack(if (isBoss) ChiptuneTrack.BOSS else ChiptuneTrack.BATTLE)
        startAtbTicker()
    }

    private fun startAtbTicker() {
        atbTickerJob?.cancel()
        atbTickerJob = viewModelScope.launch {
            while (true) {
                delay(50L)
                val state = _battleState.value ?: break
                if (state.outcome != BattleOutcome.ONGOING) break
                val now = System.currentTimeMillis()
                if (now < choreographyLockUntilMs) continue

                if (state.pendingBossPhaseShift) {
                    val shifted = BattleEngine.triggerBossPhaseShift(state)
                    _battleState.value = shifted
                    audio.playSfx(SfxType.BOSS_ROAR)
                    audio.playTrack(ChiptuneTrack.BOSS_PHASE2)
                    choreographyLockUntilMs = now + 1150L
                    continue
                }

                // Wait Mode: Pause ATB while waiting on player input or inside sub-menus
                if (battleMenuPaused || state.activeHeroIndex >= 0 || state.readyHeroQueue.isNotEmpty()) {
                    continue
                }

                val hero = currentHero() ?: continue
                val prevActionId = state.lastAction?.id
                val next = BattleEngine.tickAtb(state, hero, 0.05f)
                val newEvent = next.lastAction
                if (newEvent != null && newEvent.id != prevActionId) {
                    playEventAudio(newEvent)
                    choreographyLockUntilMs = now + 820L
                }
                if (next.outcome != BattleOutcome.ONGOING) {
                    handleBattleTransition(next, hero)
                } else {
                    _battleState.value = next
                }
            }
        }
    }

    fun setBattleMenuPaused(paused: Boolean) {
        battleMenuPaused = paused
    }

    fun selectBattleEnemy(index: Int) {
        val current = _battleState.value ?: return
        if (current.enemies.getOrNull(index)?.hp ?: 0 > 0) {
            audio.playSfx(SfxType.CURSOR)
            _battleState.value = current.copy(selectedEnemyIndex = index)
        }
    }

    fun selectBattleAlly(index: Int) {
        val current = _battleState.value ?: return
        if (current.party.getOrNull(index) != null) {
            audio.playSfx(SfxType.CURSOR)
            _battleState.value = current.copy(selectedAllyIndex = index)
        }
    }

    fun battleAttack() {
        val hero = currentHero() ?: return
        val current = _battleState.value ?: return
        if (current.outcome != BattleOutcome.ONGOING || current.activeHeroIndex < 0) return
        val next = BattleEngine.applyHeroBasicAttack(current, hero)
        next.lastAction?.let { playEventAudio(it) }
        choreographyLockUntilMs = System.currentTimeMillis() + 1200L
        handleBattleTransition(next, hero)
    }

    fun battleDefend() {
        val hero = currentHero() ?: return
        val current = _battleState.value ?: return
        if (current.outcome != BattleOutcome.ONGOING || current.activeHeroIndex < 0) return
        val next = BattleEngine.applyHeroDefend(current)
        next.lastAction?.let { playEventAudio(it) }
        choreographyLockUntilMs = System.currentTimeMillis() + 620L
        handleBattleTransition(next, hero)
    }

    fun battleUseSkill(skill: SkillDefinition) {
        val hero = currentHero() ?: return
        val current = _battleState.value ?: return
        if (current.outcome != BattleOutcome.ONGOING || current.activeHeroIndex < 0) return
        val next = BattleEngine.applyHeroSkill(current, hero, skill)
        if (next.lastAction?.id != current.lastAction?.id) {
            next.lastAction?.let { playEventAudio(it) }
            choreographyLockUntilMs = System.currentTimeMillis() + 920L
        }
        handleBattleTransition(next, hero)
    }

    fun battleSummon(summon: SummonDefinition) {
        val hero = currentHero() ?: return
        val current = _battleState.value ?: return
        if (current.outcome != BattleOutcome.ONGOING || current.activeHeroIndex < 0) return
        val next = BattleEngine.applyHeroSummon(current, summon)
        if (next.lastAction?.id != current.lastAction?.id) {
            next.lastAction?.let { playEventAudio(it) }
            choreographyLockUntilMs = System.currentTimeMillis() + 1450L
        }
        handleBattleTransition(next, hero)
    }

    fun battleLimitBreak() {
        val hero = currentHero() ?: return
        val current = _battleState.value ?: return
        if (current.outcome != BattleOutcome.ONGOING || current.activeHeroIndex < 0) return
        val next = BattleEngine.applyHeroLimitBreak(current)
        if (next.lastAction?.id != current.lastAction?.id) {
            next.lastAction?.let { playEventAudio(it) }
            choreographyLockUntilMs = System.currentTimeMillis() + 1350L
        }
        handleBattleTransition(next, hero)
    }

    fun battleUseItem(itemId: String) {
        val hero = currentHero() ?: return
        val current = _battleState.value ?: return
        if (current.outcome != BattleOutcome.ONGOING || current.activeHeroIndex < 0) return
        val count = hero.inventory[itemId] ?: 0L
        if (count <= 0L) return
        val updatedInv = hero.inventory.toMutableMap().apply {
            if (count <= 1L) remove(itemId) else put(itemId, count - 1L)
        }
        val updatedHero = hero.copy(inventory = updatedInv)
        persistHero(updatedHero)
        val next = BattleEngine.applyHeroItem(current, itemId)
        next.lastAction?.let { playEventAudio(it) }
        choreographyLockUntilMs = System.currentTimeMillis() + 720L
        handleBattleTransition(next, updatedHero)
    }

    fun battleFlee() {
        val current = _battleState.value ?: return
        if (current.outcome != BattleOutcome.ONGOING) return
        audio.playSfx(SfxType.CURSOR)
        val next = BattleEngine.attemptFlee(current)
        _battleState.value = next
        if (next.outcome == BattleOutcome.FLED) {
            atbTickerJob?.cancel()
            audio.playTrack(ChiptuneTrack.OVERWORLD)
        }
    }

    private fun playEventAudio(event: BattleActionEvent) {
        when (event.kind) {
            BattleActionKind.ATTACK -> audio.playWeaponSfx(event.weaponStyle, event.isCritical)
            BattleActionKind.SKILL_OFFENSE -> {
                if (event.element != ElementType.NONE) {
                    audio.playWeaponSfx(event.weaponStyle, event.isCritical)
                    audio.playElementSfx(event.element)
                } else {
                    audio.playWeaponSfx(event.weaponStyle, event.isCritical)
                }
            }
            BattleActionKind.MAGIC_OFFENSE -> audio.playElementSfx(event.element)
            BattleActionKind.SKILL_HEAL, BattleActionKind.ITEM -> audio.playSfx(SfxType.HEAL)
            BattleActionKind.SKILL_BUFF -> audio.playSfx(SfxType.BUFF)
            BattleActionKind.DEFEND -> audio.playSfx(SfxType.CURSOR)
            BattleActionKind.SUMMON -> {
                audio.playSfx(SfxType.SUMMON_ROAR)
                audio.playElementSfx(event.element)
            }
            BattleActionKind.LIMIT_BREAK -> {
                audio.playSfx(SfxType.LIMIT_BREAK)
                if (event.element != ElementType.NONE) audio.playElementSfx(event.element)
            }
            BattleActionKind.ENEMY_ATTACK -> audio.playWeaponSfx(event.weaponStyle, false)
            BattleActionKind.ENEMY_SPECIAL -> {
                if (event.element != ElementType.NONE) audio.playElementSfx(event.element)
                else audio.playSfx(SfxType.HEAVY_SLAM)
            }
            BattleActionKind.BOSS_PHASE_SHIFT -> audio.playSfx(SfxType.BOSS_ROAR)
            BattleActionKind.NONE -> Unit
        }
    }

    private fun handleBattleTransition(next: BattleState, hero: HeroSave) {
        if (next.outcome == BattleOutcome.VICTORY) {
            atbTickerJob?.cancel()
            audio.playTrack(ChiptuneTrack.VICTORY)
            val heroUnit = next.party.first()
            val applied = applyVictoryRewards(
                hero = hero.copy(
                    currentHp = heroUnit.hp.toLong().coerceAtLeast(1L),
                    currentMp = heroUnit.mp.toLong().coerceAtLeast(0L)
                ),
                xpGain = next.rewardXp.toLong(),
                gilGain = next.rewardGil.toLong(),
                drops = next.droppedItems,
                enemiesDefeated = next.enemies.size,
                bossChapterCleared = next.bossChapter
            )
            persistHero(applied.first)
            _battleState.value = next.copy(leveledUpTo = applied.second)
        } else if (next.outcome == BattleOutcome.DEFEAT) {
            atbTickerJob?.cancel()
            val stats = GameCatalog.computeStats(hero)
            persistHero(
                hero.copy(
                    currentHp = (stats.maxHp / 2).toLong().coerceAtLeast(20L),
                    currentMp = (stats.maxMp / 2).toLong().coerceAtLeast(10L),
                    mapX = 5L,
                    mapY = 9L
                )
            )
            _battleState.value = next
        } else {
            _battleState.value = next
        }
    }

    fun closeBattleScreen() {
        atbTickerJob?.cancel()
        battleMenuPaused = false
        _battleState.value = null
        audio.playTrack(ChiptuneTrack.OVERWORLD)
    }

    private fun applyVictoryRewards(
        hero: HeroSave,
        xpGain: Long,
        gilGain: Long,
        drops: List<String>,
        enemiesDefeated: Int,
        bossChapterCleared: Int?
    ): Pair<HeroSave, Int?> {
        var lv = hero.level.toInt()
        var xp = hero.xp + xpGain
        var statPts = hero.statPoints
        var skillPts = hero.skillPoints
        var leveledTo: Int? = null

        while (xp >= GameCatalog.xpForNextLevel(lv) && lv < 99) {
            xp -= GameCatalog.xpForNextLevel(lv)
            lv++
            statPts += 3L
            skillPts += 2L
            leveledTo = lv
        }
        if (leveledTo != null) audio.playSfx(SfxType.LEVEL_UP)

        val inv = hero.inventory.toMutableMap()
        drops.forEach { itemId -> inv[itemId] = (inv[itemId] ?: 0L) + 1L }

        val jobLv = (hero.jobLevels[hero.jobId] ?: 1L) + if (Random.nextFloat() < 0.45f) 1L else 0L
        val nextJobLevels = hero.jobLevels.toMutableMap().apply {
            put(hero.jobId, jobLv.coerceAtMost(10L))
        }

        // Advance Story Chapter & unlock new jobs if a Crystal Boss fell
        var nextChapter = hero.storyChapter
        var unlockedJobs = hero.unlockedJobs
        if (bossChapterCleared != null && bossChapterCleared >= hero.storyChapter.toInt() && hero.storyChapter < 5L) {
            nextChapter = (bossChapterCleared + 1).toLong().coerceAtMost(5L)
            val newChapterDef = GameCatalog.chapters.firstOrNull { it.chapter == nextChapter.toInt() }
            if (newChapterDef != null) {
                unlockedJobs = (unlockedJobs + newChapterDef.unlockedJobIds).distinct()
                _storyChapterModal.value = newChapterDef
            }
        }

        // Update quest progress
        val progress = hero.questProgress.toMutableMap()
        for (qId in hero.activeQuests) {
            val q = GameCatalog.questsById[qId] ?: continue
            when (q.type) {
                QuestType.SLAY_MONSTERS -> progress[qId] = (progress[qId] ?: 0L) + enemiesDefeated.toLong()
                QuestType.REACH_LEVEL -> progress[qId] = lv.toLong()
                QuestType.CLEAR_CHAPTER -> if (bossChapterCleared != null && bossChapterCleared.toString() == q.targetId) {
                    progress[qId] = 1L
                }
                QuestType.CRAFT_GEAR -> Unit
            }
        }

        val stats = GameCatalog.computeStats(hero.copy(level = lv.toLong(), jobLevels = nextJobLevels))
        val updated = hero.copy(
            level = lv.toLong(),
            xp = xp,
            gil = hero.gil + gilGain,
            statPoints = statPts,
            skillPoints = skillPts,
            currentHp = if (leveledTo != null) stats.maxHp.toLong() else hero.currentHp,
            currentMp = if (leveledTo != null) stats.maxMp.toLong() else hero.currentMp,
            inventory = inv,
            jobLevels = nextJobLevels,
            storyChapter = nextChapter,
            unlockedJobs = unlockedJobs,
            questProgress = progress
        )
        return updated to leveledTo
    }

    // --- STAT & SKILL POINT ALLOCATION + JOBS ---

    fun allocateStatPoint(statKey: String) {
        val hero = currentHero() ?: return
        if (hero.statPoints <= 0L) return
        audio.playSfx(SfxType.CURSOR)
        val next = when (statKey) {
            "STR" -> hero.copy(strStat = hero.strStat + 1L, statPoints = hero.statPoints - 1L)
            "AGI" -> hero.copy(agiStat = hero.agiStat + 1L, statPoints = hero.statPoints - 1L)
            "VIT" -> hero.copy(vitStat = hero.vitStat + 1L, statPoints = hero.statPoints - 1L)
            "INT" -> hero.copy(intStat = hero.intStat + 1L, statPoints = hero.statPoints - 1L)
            "SPR" -> hero.copy(sprStat = hero.sprStat + 1L, statPoints = hero.statPoints - 1L)
            else -> return
        }
        val stats = GameCatalog.computeStats(next)
        persistHero(
            next.copy(
                currentHp = next.currentHp.coerceAtMost(stats.maxHp.toLong()),
                currentMp = next.currentMp.coerceAtMost(stats.maxMp.toLong())
            )
        )
    }

    fun switchJob(jobId: String) {
        val hero = currentHero() ?: return
        if (jobId !in hero.unlockedJobs) {
            val req = GameCatalog.jobsById[jobId]?.unlockChapter ?: 2
            _statusBanner.value = "Clear Story Chapter ${req - 1} to unlock this Job!"
            return
        }
        audio.playSfx(SfxType.MAGIC)
        val job = GameCatalog.jobsById[jobId] ?: return
        val nextRanks = hero.skillRanks.toMutableMap()
        job.signatureSkillIds.firstOrNull()?.let { firstSkill ->
            if ((nextRanks[firstSkill] ?: 0L) == 0L) nextRanks[firstSkill] = 1L
        }
        val nextJobLevels = hero.jobLevels.toMutableMap().apply { putIfAbsent(jobId, 1L) }
        val updatedEquip = (job.signatureSkillIds.filter { (nextRanks[it] ?: 0L) > 0L } + hero.equippedSkillIds).distinct().take(6)
        val nextHero = hero.copy(
            jobId = jobId,
            jobLevels = nextJobLevels,
            skillRanks = nextRanks,
            equippedSkillIds = updatedEquip
        )
        val stats = GameCatalog.computeStats(nextHero)
        persistHero(
            nextHero.copy(
                currentHp = nextHero.currentHp.coerceAtMost(stats.maxHp.toLong()),
                currentMp = nextHero.currentMp.coerceAtMost(stats.maxMp.toLong())
            )
        )
        _statusBanner.value = "Job changed to ${job.name}!"
    }

    fun upgradeOrUnlockSkill(skillId: String) {
        val hero = currentHero() ?: return
        val skill = GameCatalog.skillsById[skillId] ?: return
        val currentRank = (hero.skillRanks[skillId] ?: 0L).toInt()
        if (currentRank >= skill.maxRank) return
        if (hero.skillPoints <= 0L) {
            _statusBanner.value = "Earn Skill Points from Leveling Up or Quests!"
            return
        }
        audio.playSfx(SfxType.LEVEL_UP)
        val nextRanks = hero.skillRanks.toMutableMap().apply { put(skillId, (currentRank + 1).toLong()) }
        val nextEquipped = if (skillId !in hero.equippedSkillIds && hero.equippedSkillIds.size < 6) {
            hero.equippedSkillIds + skillId
        } else hero.equippedSkillIds
        persistHero(hero.copy(skillPoints = hero.skillPoints - 1L, skillRanks = nextRanks, equippedSkillIds = nextEquipped))
        _statusBanner.value = "${skill.name} raised to Rank ${currentRank + 1}!"
    }

    fun toggleEquipSkill(skillId: String) {
        val hero = currentHero() ?: return
        if ((hero.skillRanks[skillId] ?: 0L) <= 0L) return
        val current = hero.equippedSkillIds
        val next = if (skillId in current) {
            current.filter { it != skillId }
        } else {
            if (current.size >= 6) {
                _statusBanner.value = "Max 6 skills equipped — unequip one first."
                return
            }
            current + skillId
        }
        audio.playSfx(SfxType.CURSOR)
        persistHero(hero.copy(equippedSkillIds = next))
    }

    fun updateHeroName(newName: String) {
        val hero = currentHero() ?: return
        val clean = newName.trim().take(24)
        if (clean.isEmpty()) return
        persistHero(hero.copy(heroName = clean))
        _statusBanner.value = "Hero renamed to $clean"
    }

    // --- INVENTORY & CRAFTING FORGE ---

    fun equipItem(itemId: String) {
        val hero = currentHero() ?: return
        val item = GameCatalog.itemsById[itemId] ?: return
        if ((hero.inventory[itemId] ?: 0L) <= 0L) return
        audio.playSfx(SfxType.CURSOR)
        val next = when (item.category) {
            ItemCategory.WEAPON -> hero.copy(equippedWeaponId = itemId)
            ItemCategory.ARMOR -> hero.copy(equippedArmorId = itemId)
            ItemCategory.ACCESSORY -> hero.copy(equippedAccessoryId = itemId)
            else -> return
        }
        persistHero(next)
        _statusBanner.value = "Equipped ${item.name}"
    }

    fun useConsumableOutOfBattle(itemId: String) {
        val hero = currentHero() ?: return
        val item = GameCatalog.itemsById[itemId] ?: return
        if (item.category != ItemCategory.CONSUMABLE) return
        val qty = hero.inventory[itemId] ?: 0L
        if (qty <= 0L) return
        val stats = GameCatalog.computeStats(hero)
        audio.playSfx(SfxType.HEAL)
        val inv = hero.inventory.toMutableMap().apply {
            if (qty <= 1L) remove(itemId) else put(itemId, qty - 1L)
        }
        persistHero(
            hero.copy(
                inventory = inv,
                currentHp = (hero.currentHp + item.hpRestore).coerceAtMost(stats.maxHp.toLong()),
                currentMp = (hero.currentMp + item.mpRestore).coerceAtMost(stats.maxMp.toLong())
            )
        )
        _statusBanner.value = "Used ${item.name}!"
    }

    fun buyShopItem(itemId: String) {
        val hero = currentHero() ?: return
        val item = GameCatalog.itemsById[itemId] ?: return
        if (hero.gil < item.buyPrice) {
            _statusBanner.value = "Need ${item.buyPrice} Gil!"
            return
        }
        audio.playSfx(SfxType.CURSOR)
        val inv = hero.inventory.toMutableMap().apply {
            put(itemId, (get(itemId) ?: 0L) + 1L)
        }
        persistHero(hero.copy(gil = hero.gil - item.buyPrice, inventory = inv))
        _statusBanner.value = "Purchased ${item.name}!"
    }

    fun craftRecipe(recipe: CraftingRecipe) {
        val hero = currentHero() ?: return
        if (hero.storyChapter.toInt() < recipe.requiredChapter) {
            _statusBanner.value = "Unlocks in Story Chapter ${recipe.requiredChapter}."
            return
        }
        if (hero.gil < recipe.gilCost) {
            _statusBanner.value = "Need ${recipe.gilCost} Gil to forge."
            return
        }
        val missing = recipe.materials.entries.firstOrNull { (matId, need) ->
            (hero.inventory[matId] ?: 0L) < need
        }
        if (missing != null) {
            val matName = GameCatalog.itemsById[missing.key]?.name ?: missing.key
            _statusBanner.value = "Missing material: $matName"
            return
        }

        audio.playSfx(SfxType.FORGE)
        val inv = hero.inventory.toMutableMap()
        recipe.materials.forEach { (matId, need) ->
            val rem = (inv[matId] ?: 0L) - need
            if (rem <= 0L) inv.remove(matId) else inv[matId] = rem
        }
        inv[recipe.resultItemId] = (inv[recipe.resultItemId] ?: 0L) + 1L

        val progress = hero.questProgress.toMutableMap()
        hero.activeQuests.forEach { qId ->
            if (GameCatalog.questsById[qId]?.type == QuestType.CRAFT_GEAR) {
                progress[qId] = (progress[qId] ?: 0L) + 1L
            }
        }
        val resultName = GameCatalog.itemsById[recipe.resultItemId]?.name ?: recipe.resultItemId
        persistHero(hero.copy(gil = hero.gil - recipe.gilCost, inventory = inv, questProgress = progress))
        _statusBanner.value = "Forged $resultName!"
    }

    fun temperGear(gearId: String) {
        val hero = currentHero() ?: return
        val currentTier = (hero.gearTiers[gearId] ?: 0L).toInt()
        if (currentTier >= 5) {
            _statusBanner.value = "Already tempered to +5 Max!"
            return
        }
        val shardCost = (currentTier + 1).toLong()
        val gilCost = 100L * (currentTier + 1)
        if ((hero.inventory["crystal_shard"] ?: 0L) < shardCost || hero.gil < gilCost) {
            _statusBanner.value = "Need $shardCost Crystal Shards & $gilCost Gil."
            return
        }
        audio.playSfx(SfxType.FORGE)
        val inv = hero.inventory.toMutableMap().apply {
            val rem = (get("crystal_shard") ?: 0L) - shardCost
            if (rem <= 0L) remove("crystal_shard") else put("crystal_shard", rem)
        }
        val tiers = hero.gearTiers.toMutableMap().apply { put(gearId, (currentTier + 1).toLong()) }
        persistHero(hero.copy(gil = hero.gil - gilCost, inventory = inv, gearTiers = tiers))
        _statusBanner.value = "Tempered gear to +${currentTier + 1}!"
    }

    fun infuseGearElement(gearId: String, element: ElementType) {
        val hero = currentHero() ?: return
        if (hero.gil < 150L || (hero.inventory["astral_dust"] ?: 0L) < 1L) {
            _statusBanner.value = "Need 1 Astral Dust & 150 Gil to infuse."
            return
        }
        audio.playSfx(SfxType.MAGIC)
        val inv = hero.inventory.toMutableMap().apply {
            val rem = (get("astral_dust") ?: 0L) - 1L
            if (rem <= 0L) remove("astral_dust") else put("astral_dust", rem)
        }
        val elements = hero.gearElements.toMutableMap().apply { put(gearId, element.name) }
        persistHero(hero.copy(gil = hero.gil - 150L, inventory = inv, gearElements = elements))
        _statusBanner.value = "Infused with ${element.displayName}!"
    }

    // --- QUESTS ---

    fun acceptQuest(questId: String) {
        val hero = currentHero() ?: return
        if (questId in hero.activeQuests || questId in hero.completedQuests) return
        audio.playSfx(SfxType.CURSOR)
        val progress = hero.questProgress.toMutableMap()
        if (GameCatalog.questsById[questId]?.type == QuestType.REACH_LEVEL) {
            progress[questId] = hero.level
        }
        persistHero(hero.copy(activeQuests = hero.activeQuests + questId, questProgress = progress))
    }

    fun claimQuestReward(questId: String) {
        val hero = currentHero() ?: return
        val q = GameCatalog.questsById[questId] ?: return
        val curProgress = when (q.type) {
            QuestType.REACH_LEVEL -> hero.level.toInt()
            QuestType.CLEAR_CHAPTER -> if (hero.storyChapter.toInt() > q.targetId.toInt()) 1 else 0
            else -> (hero.questProgress[questId] ?: 0L).toInt()
        }
        if (curProgress < q.targetCount || questId in hero.completedQuests) return

        audio.playSfx(SfxType.QUEST_COMPLETE)
        val inv = hero.inventory.toMutableMap()
        q.rewardItemId?.let { inv[it] = (inv[it] ?: 0L) + 1L }

        var lv = hero.level.toInt()
        var xp = hero.xp + q.rewardXp
        var statPts = hero.statPoints + q.rewardStatPoints
        var skillPts = hero.skillPoints + q.rewardSkillPoints
        while (xp >= GameCatalog.xpForNextLevel(lv) && lv < 99) {
            xp -= GameCatalog.xpForNextLevel(lv)
            lv++
            statPts += 3L
            skillPts += 2L
        }

        val nextActive = hero.activeQuests.filter { it != questId }
        val nextCompleted = hero.completedQuests + questId
        // Auto-unlock next chapter quest if available
        val autoNext = GameCatalog.quests.firstOrNull {
            it.id !in nextActive && it.id !in nextCompleted && it.minChapter <= hero.storyChapter.toInt()
        }?.id
        val finalActive = if (autoNext != null) nextActive + autoNext else nextActive

        persistHero(
            hero.copy(
                level = lv.toLong(),
                xp = xp,
                gil = hero.gil + q.rewardGil,
                statPoints = statPts,
                skillPoints = skillPts,
                inventory = inv,
                activeQuests = finalActive,
                completedQuests = nextCompleted
            )
        )
        _statusBanner.value = "Quest Complete! +${q.rewardStatPoints} Stat Pts, +${q.rewardSkillPoints} Skill Pts!"
    }

    // --- MULTIPLAYER CO-OP PARTY ---

    fun createCoopParty(title: String, bossId: String) {
        val repo = repository ?: run {
            _statusBanner.value = "Sign in with Google to host Co-Op Parties."
            return
        }
        val hero = currentHero() ?: return
        val code = buildString {
            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            repeat(6) { append(chars.random()) }
        }
        viewModelScope.launch {
            val res = repo.createPartyRoom(code, title, hero, bossId, WeatherType.fromKey(hero.weather))
            res.onSuccess {
                audio.playSfx(SfxType.QUEST_COMPLETE)
                _activeRoomCode.value = it
                _statusBanner.value = "Party $it created! Share code with friends."
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to create party."
            }
        }
    }

    fun joinCoopParty(codeInput: String) {
        val repo = repository ?: run {
            _statusBanner.value = "Sign in with Google to join Co-Op Parties."
            return
        }
        val hero = currentHero() ?: return
        viewModelScope.launch {
            val res = repo.joinPartyRoom(codeInput, hero)
            res.onSuccess {
                audio.playSfx(SfxType.QUEST_COMPLETE)
                _activeRoomCode.value = it.roomCode
                _statusBanner.value = "Joined party ${it.roomCode}!"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Could not join party."
            }
        }
    }

    fun selectPartyRoom(code: String) {
        _activeRoomCode.value = code
    }

    fun leaveCoopParty(room: PartyRoom) {
        val repo = repository ?: return
        val hero = currentHero() ?: return
        viewModelScope.launch {
            repo.leavePartyRoom(room, hero.heroName)
            _activeRoomCode.value = null
        }
    }

    fun startCoopRaid(room: PartyRoom, bossId: String) {
        val repo = repository ?: return
        val hero = currentHero() ?: return
        viewModelScope.launch {
            audio.playSfx(SfxType.MAGIC)
            repo.startCoopRaid(room, bossId, WeatherType.fromKey(hero.weather))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun returnCoopToLobby(room: PartyRoom) {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.returnCoopToLobby(room)
        }
    }

    fun performCoopAction(room: PartyRoom, skill: SkillDefinition?) {
        val repo = repository ?: return
        val hero = currentHero() ?: return
        if (room.status != "BATTLE") return
        val stats = GameCatalog.computeStats(hero)
        val parsed = room.parsedMembers().toMutableMap()
        val me = parsed[currentUserId] ?: PartyMemberSummary(
            hero.heroName, hero.jobId, hero.level, stats.maxHp.toLong(), stats.maxHp.toLong(), stats.maxMp.toLong(), stats.maxMp.toLong(), true
        )
        if (me.hp <= 0L) {
            _statusBanner.value = "You are fallen! Wait for an ally heal!"
            return
        }

        val boss = GameCatalog.enemiesById[room.bossId] ?: GameCatalog.enemies.first { it.isBoss }
        val weather = WeatherType.fromKey(room.weather)
        var newBossHp = room.bossHp
        var eventMsg: String

        if (skill != null && skill.isHealing) {
            if (me.mp < skill.mpCost) {
                _statusBanner.value = "Not enough MP!"
                return
            }
            audio.playSfx(SfxType.HEAL)
            val heal = max(25L, ((stats.mag * 1.6f + 25f) * skill.powerMultiplier).toLong())
            parsed.forEach { (uid, m) ->
                val baseHp = if (m.hp <= 0L) 1L else m.hp
                val updatedMp = if (uid == currentUserId) max(0L, m.mp - skill.mpCost) else m.mp
                parsed[uid] = m.copy(hp = (baseHp + heal).coerceAtMost(m.maxHp), mp = updatedMp)
            }
            eventMsg = "${hero.heroName} cast ${skill.name}! Party +$heal HP."
        } else {
            val mpCost = skill?.mpCost ?: 0
            if (me.mp < mpCost) {
                _statusBanner.value = "Not enough MP!"
                return
            }
            audio.playSfx(if (skill != null) SfxType.MAGIC else SfxType.HIT)
            val elem = skill?.element ?: ElementType.NONE
            val wMult = BattleEngine.weatherMultiplier(elem, weather, (hero.skillRanks["p_stormcaller"] ?: 0L).toInt())
            val weakMult = if (elem != ElementType.NONE && elem == boss.weakness) 1.45f else 1f
            val baseStat = if (skill != null && elem != ElementType.NONE) stats.mag * 1.6f else stats.atk * 1.5f
            val mult = skill?.powerMultiplier ?: 1.15f
            val dmg = max(14L, ((baseStat * mult - boss.def * 0.4f) * wMult * weakMult).toLong())
            newBossHp = max(0L, room.bossHp - dmg)

            val bossCounter = if (newBossHp > 0L) max(8L, (boss.atk * 0.9f - stats.def * 0.4f).toLong()) else 0L
            parsed[currentUserId] = me.copy(
                hp = max(0L, me.hp - bossCounter),
                mp = max(0L, me.mp - mpCost)
            )
            val attackName = skill?.name ?: "Strike"
            eventMsg = if (newBossHp <= 0L) {
                "${hero.heroName} defeated ${room.bossName} with $attackName ($dmg)!"
            } else {
                "${hero.heroName} used $attackName (-$dmg HP)! Boss hit back (-$bossCounter)."
            }
        }

        val newStatus = if (newBossHp <= 0L) "LOBBY" else "BATTLE"
        viewModelScope.launch {
            repo.executeCoopAction(room, parsed, newBossHp, newStatus, eventMsg)
            if (newBossHp <= 0L) {
                audio.playSfx(SfxType.QUEST_COMPLETE)
                val reward = applyVictoryRewards(
                    hero = hero,
                    xpGain = boss.xpReward.toLong(),
                    gilGain = boss.gilReward.toLong(),
                    drops = listOf("crown_orb", "astral_dust"),
                    enemiesDefeated = 1,
                    bossChapterCleared = null
                )
                persistHero(reward.first)
                _statusBanner.value = "Co-Op Boss Defeated! +${boss.xpReward} XP & ${boss.gilReward} Gil!"
            }
        }
    }
}

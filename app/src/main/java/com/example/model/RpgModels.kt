package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ElementType(val displayName: String, val colorHex: Long) {
    NONE("Physical", 0xFFE2E8F0),
    FIRE("Fire", 0xFFFF6B4A),
    ICE("Ice", 0xFF60EFFF),
    LIGHTNING("Lightning", 0xFFFFD84D),
    EARTH("Earth", 0xFFB08968),
    WIND("Wind", 0xFF4ADE80),
    DARK("Dark", 0xFF9333EA),
    ASTRAL("Astral", 0xFFA77BFF),
    HOLY("Holy", 0xFFFFF3B0)
}

enum class WeaponStyle {
    SWORD,
    HEAVY,
    DUAL,
    RANGED,
    STAFF
}

enum class StatusKind(
    val shortTag: String,
    val label: String,
    val colorHex: Long,
    val isBuff: Boolean
) {
    HASTE("HST", "Haste", 0xFF3CE8FF, true),
    PROTECT("PRT", "Protect", 0xFFFACC15, true),
    SHIELD("GRD", "Aegis", 0xFF60A5FA, true),
    REGEN("REG", "Regen", 0xFF3EE68A, true),
    ATK_UP("ATK+", "Bravery", 0xFFFF9E3D, true),
    DEF_DOWN("DEF-", "Sunder", 0xFFF97316, false),
    POISON("PSN", "Poison", 0xFFA855F7, false),
    BURN("BRN", "Burn", 0xFFEF4444, false),
    FROZEN("FRZ", "Frostbite", 0xFF60EFFF, false),
    STUN("STN", "Shock", 0xFFFDE047, false),
    BLIND("BLD", "Blind", 0xFF94A3B8, false)
}

enum class WeatherType(
    val displayName: String,
    val summary: String,
    val boostedElement: ElementType,
    val weakenedElement: ElementType?
) {
    CLEAR("Clear Skies", "Balanced elements across the realm", ElementType.NONE, null),
    RAIN("Crystal Rain", "Lightning & Ice +25%, Fire -20%", ElementType.LIGHTNING, ElementType.FIRE),
    THUNDERSTORM("Thunderstorm", "Lightning +35%, chance to stun", ElementType.LIGHTNING, ElementType.EARTH),
    BLIZZARD("Frost Blizzard", "Ice +30%, Fire -25%", ElementType.ICE, ElementType.FIRE),
    SANDSTORM("Amber Sandstorm", "Earth & Physical +25%", ElementType.EARTH, ElementType.WIND),
    STARFALL("Astral Starfall", "Astral & Holy +30%, +MP regen", ElementType.ASTRAL, null);

    companion object {
        fun fromKey(raw: String): WeatherType =
            entries.firstOrNull { it.name == raw } ?: CLEAR
    }
}

enum class JobCategory {
    CLASSIC,
    NEW
}

data class JobDefinition(
    val id: String,
    val name: String,
    val title: String,
    val category: JobCategory,
    val unlockChapter: Int,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val hpBonus: Int,
    val mpBonus: Int,
    val strMod: Int,
    val agiMod: Int,
    val vitMod: Int,
    val intMod: Int,
    val sprMod: Int,
    val passiveName: String,
    val passiveDesc: String,
    val signatureSkillIds: List<String>,
    val weaponStyle: WeaponStyle = WeaponStyle.SWORD
)

enum class SkillTarget {
    SINGLE_ENEMY,
    ALL_ENEMIES,
    SELF,
    SINGLE_ALLY,
    ALL_ALLIES
}

enum class SkillCategory {
    JOB_ACTIVE,
    PASSIVE_MASTERY
}

data class SkillDefinition(
    val id: String,
    val name: String,
    val jobId: String?, // null = universal mastery passive
    val category: SkillCategory,
    val element: ElementType,
    val target: SkillTarget,
    val mpCost: Int,
    val powerMultiplier: Float,
    val isHealing: Boolean = false,
    val appliesBuff: String? = null,
    val description: String,
    val maxRank: Int = 3,
    val isMagic: Boolean = false,
    val inflictsStatus: StatusKind? = null,
    val statusChance: Float = 0f,
    val weaponStyle: WeaponStyle? = null
)

data class SummonDefinition(
    val id: String,
    val name: String,
    val title: String,
    val element: ElementType,
    val mpCost: Int,
    val powerMultiplier: Float,
    val statusInflicted: StatusKind?,
    val statusChance: Float,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val description: String
)

data class LimitBreakDefinition(
    val jobId: String,
    val name: String,
    val element: ElementType,
    val target: SkillTarget,
    val powerMultiplier: Float,
    val hitCount: Int,
    val isHealing: Boolean = false,
    val statusApplied: StatusKind? = null,
    val description: String
)

enum class ItemCategory {
    WEAPON,
    ARMOR,
    ACCESSORY,
    CONSUMABLE,
    MATERIAL
}

data class ItemDefinition(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val description: String,
    val atkBonus: Int = 0,
    val defBonus: Int = 0,
    val magBonus: Int = 0,
    val spdBonus: Int = 0,
    val hpRestore: Int = 0,
    val mpRestore: Int = 0,
    val revive: Boolean = false,
    val cleanse: Boolean = false,
    val buyPrice: Int = 50,
    val rarity: Int = 1, // 1..4
    val weaponStyle: WeaponStyle = WeaponStyle.SWORD
)

data class CraftingRecipe(
    val id: String,
    val resultItemId: String,
    val requiredChapter: Int,
    val gilCost: Int,
    val materials: Map<String, Int>,
    val category: ItemCategory
)

data class EnemyTemplate(
    val id: String,
    val name: String,
    val zoneLevel: Int,
    val maxHp: Int,
    val atk: Int,
    val def: Int,
    val mag: Int,
    val agi: Int,
    val weakness: ElementType,
    val xpReward: Int,
    val gilReward: Int,
    val dropItemIds: List<String>,
    val isBoss: Boolean = false,
    val spriteColorHex: Long = 0xFFE63946,
    val resistances: Set<ElementType> = emptySet(),
    val immunities: Set<ElementType> = emptySet(),
    val weaponStyle: WeaponStyle = WeaponStyle.SWORD,
    val phase2Name: String? = null,
    val phase2SkillName: String? = null,
    val phase2ColorHex: Long? = null
)

enum class QuestType {
    SLAY_MONSTERS,
    CRAFT_GEAR,
    REACH_LEVEL,
    CLEAR_CHAPTER
}

data class QuestDefinition(
    val id: String,
    val title: String,
    val giver: String,
    val description: String,
    val type: QuestType,
    val targetId: String,
    val targetCount: Int,
    val minChapter: Int,
    val rewardXp: Int,
    val rewardGil: Int,
    val rewardStatPoints: Int,
    val rewardSkillPoints: Int,
    val rewardItemId: String? = null
)

data class StoryChapter(
    val chapter: Int,
    val title: String,
    val crystalName: String,
    val regionName: String,
    val synopsis: String,
    val dialogueLines: List<Pair<String, String>>,
    val bossId: String,
    val unlockedJobIds: List<String>,
    val shrineX: Int,
    val shrineY: Int
)

enum class TileType {
    GRASS,
    FOREST,
    MOUNTAIN,
    WATER,
    SAND,
    SNOW,
    TOWN,
    SHRINE,
    DUNGEON,
    BRIDGE
}

enum class BattleBiome(val label: String) {
    MEADOW_RUINS("Sunlit Ruins"),
    CRYSTAL_SHRINE("Crystal Shrine"),
    VOLCANO_CAVERN("Magma Cavern"),
    FROST_CITADEL("Frost Citadel"),
    ASTRAL_VOID("Astral Sanctum")
}

data class WorldPoi(
    val name: String,
    val x: Int,
    val y: Int,
    val tileType: TileType,
    val description: String,
    val chapterRequired: Int = 1,
    val isInn: Boolean = false,
    val isForge: Boolean = false,
    val bossId: String? = null
)

@Keep
@IgnoreExtraProperties
data class HeroSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val heroName: String = "Luneth",
    val jobId: String = "onion_knight",
    val level: Long = 1L,
    val xp: Long = 0L,
    val gil: Long = 250L,
    val statPoints: Long = 3L,
    val skillPoints: Long = 2L,
    val strStat: Long = 10L,
    val agiStat: Long = 10L,
    val vitStat: Long = 10L,
    val intStat: Long = 10L,
    val sprStat: Long = 10L,
    val currentHp: Long = 140L,
    val currentMp: Long = 45L,
    val mapX: Long = 5L,
    val mapY: Long = 9L,
    val storyChapter: Long = 1L,
    val soloPartyMode: Boolean = false,
    val equippedWeaponId: String = "bronze_sword",
    val equippedArmorId: String = "traveler_tunic",
    val equippedAccessoryId: String = "wind_charm",
    val unlockedJobs: List<String> = listOf("onion_knight", "warrior", "monk", "white_mage", "black_mage"),
    val jobLevels: Map<String, Long> = mapOf("onion_knight" to 1L),
    val skillRanks: Map<String, Long> = mapOf("blade_flurry" to 1L, "crystal_spark" to 1L),
    val equippedSkillIds: List<String> = listOf("blade_flurry", "crystal_spark"),
    val inventory: Map<String, Long> = mapOf(
        "bronze_sword" to 1L,
        "traveler_tunic" to 1L,
        "wind_charm" to 1L,
        "potion" to 5L,
        "ether" to 2L,
        "crystal_remedy" to 2L,
        "iron_ore" to 4L,
        "crystal_shard" to 2L
    ),
    val gearTiers: Map<String, Long> = emptyMap(),
    val gearElements: Map<String, String> = emptyMap(),
    val activeQuests: List<String> = listOf("q_ur_goblins", "q_first_forge"),
    val completedQuests: List<String> = emptyList(),
    val questProgress: Map<String, Long> = emptyMap(),
    val weather: String = WeatherType.CLEAR.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "heroName" to heroName.take(24).ifBlank { "Luneth" },
        "jobId" to jobId,
        "level" to level,
        "xp" to xp,
        "gil" to gil,
        "statPoints" to statPoints,
        "skillPoints" to skillPoints,
        "strStat" to strStat,
        "agiStat" to agiStat,
        "vitStat" to vitStat,
        "intStat" to intStat,
        "sprStat" to sprStat,
        "currentHp" to currentHp,
        "currentMp" to currentMp,
        "mapX" to mapX.coerceIn(0L, 23L),
        "mapY" to mapY.coerceIn(0L, 17L),
        "storyChapter" to storyChapter.coerceIn(1L, 5L),
        "soloPartyMode" to soloPartyMode,
        "equippedWeaponId" to equippedWeaponId,
        "equippedArmorId" to equippedArmorId,
        "equippedAccessoryId" to equippedAccessoryId,
        "unlockedJobs" to unlockedJobs.take(15),
        "jobLevels" to jobLevels,
        "skillRanks" to skillRanks,
        "equippedSkillIds" to equippedSkillIds.take(6),
        "inventory" to inventory,
        "gearTiers" to gearTiers,
        "gearElements" to gearElements,
        "activeQuests" to activeQuests.take(20),
        "completedQuests" to completedQuests.take(30),
        "questProgress" to questProgress,
        "weather" to weather
    )
}

@Keep
@IgnoreExtraProperties
data class PartyMemberSummary(
    val heroName: String = "Hero",
    val jobId: String = "onion_knight",
    val level: Long = 1L,
    val hp: Long = 100L,
    val maxHp: Long = 100L,
    val mp: Long = 40L,
    val maxMp: Long = 40L,
    val ready: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "heroName" to heroName.take(24).ifBlank { "Hero" },
        "jobId" to jobId,
        "level" to level.coerceIn(1L, 99L),
        "hp" to hp.coerceAtLeast(0L),
        "maxHp" to maxHp.coerceAtLeast(1L),
        "mp" to mp.coerceAtLeast(0L),
        "maxMp" to maxMp.coerceAtLeast(0L),
        "ready" to ready
    )

    companion object {
        fun fromRaw(raw: Any?): PartyMemberSummary {
            val map = raw as? Map<*, *> ?: return PartyMemberSummary()
            return PartyMemberSummary(
                heroName = map["heroName"] as? String ?: "Hero",
                jobId = map["jobId"] as? String ?: "onion_knight",
                level = (map["level"] as? Number)?.toLong() ?: 1L,
                hp = (map["hp"] as? Number)?.toLong() ?: 100L,
                maxHp = (map["maxHp"] as? Number)?.toLong() ?: 100L,
                mp = (map["mp"] as? Number)?.toLong() ?: 40L,
                maxMp = (map["maxMp"] as? Number)?.toLong() ?: 40L,
                ready = map["ready"] as? Boolean ?: false
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PartyRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val roomCode: String = "",
    val title: String = "Crystal Raid",
    val status: String = "LOBBY",
    val memberUids: List<String> = emptyList(),
    val members: Map<String, Any> = emptyMap(),
    val bossId: String = "djinn_gales",
    val bossName: String = "Djinn of Gales",
    val bossHp: Long = 900L,
    val bossMaxHp: Long = 900L,
    val weather: String = WeatherType.CLEAR.name,
    val turnCount: Long = 0L,
    val lastEvent: String = "Party room opened.",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedMembers(): Map<String, PartyMemberSummary> =
        members.mapValues { (_, v) -> PartyMemberSummary.fromRaw(v) }
}

package com.example.data

import android.content.Context
import com.example.model.HeroSave
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Device-local persistence for Guest Mode so players can enjoy the full solo RPG
 * (map, combat, jobs, stats, skills, crafting, quests, weather) without signing in.
 */
class LocalGuestStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("crystal_saga_guest", Context.MODE_PRIVATE)
    private val _heroFlow = MutableStateFlow(loadOrInit())
    val heroFlow: Flow<HeroSave> = _heroFlow.asStateFlow()

    fun save(hero: HeroSave) {
        _heroFlow.value = hero
        prefs.edit().putString(KEY_HERO, serialize(hero).toString()).apply()
    }

    private fun loadOrInit(): HeroSave {
        val raw = prefs.getString(KEY_HERO, null) ?: return HeroSave(
            id = "guest",
            userId = "guest",
            heroName = "Guest Hero"
        ).also { prefs.edit().putString(KEY_HERO, serialize(it).toString()).apply() }

        return runCatching { deserialize(JSONObject(raw)) }
            .getOrElse {
                HeroSave(id = "guest", userId = "guest", heroName = "Guest Hero")
            }
    }

    private fun serialize(h: HeroSave): JSONObject = JSONObject().apply {
        put("heroName", h.heroName)
        put("jobId", h.jobId)
        put("level", h.level)
        put("xp", h.xp)
        put("gil", h.gil)
        put("statPoints", h.statPoints)
        put("skillPoints", h.skillPoints)
        put("strStat", h.strStat)
        put("agiStat", h.agiStat)
        put("vitStat", h.vitStat)
        put("intStat", h.intStat)
        put("sprStat", h.sprStat)
        put("currentHp", h.currentHp)
        put("currentMp", h.currentMp)
        put("mapX", h.mapX)
        put("mapY", h.mapY)
        put("storyChapter", h.storyChapter)
        put("soloPartyMode", h.soloPartyMode)
        put("equippedWeaponId", h.equippedWeaponId)
        put("equippedArmorId", h.equippedArmorId)
        put("equippedAccessoryId", h.equippedAccessoryId)
        put("unlockedJobs", JSONArray(h.unlockedJobs))
        put("jobLevels", mapLongToJson(h.jobLevels))
        put("skillRanks", mapLongToJson(h.skillRanks))
        put("equippedSkillIds", JSONArray(h.equippedSkillIds))
        put("inventory", mapLongToJson(h.inventory))
        put("gearTiers", mapLongToJson(h.gearTiers))
        put("gearElements", mapStringToJson(h.gearElements))
        put("activeQuests", JSONArray(h.activeQuests))
        put("completedQuests", JSONArray(h.completedQuests))
        put("questProgress", mapLongToJson(h.questProgress))
        put("weather", h.weather)
    }

    private fun deserialize(j: JSONObject): HeroSave {
        val defaults = HeroSave(id = "guest", userId = "guest", heroName = "Guest Hero")
        return defaults.copy(
            heroName = j.optString("heroName", defaults.heroName),
            jobId = j.optString("jobId", defaults.jobId),
            level = j.optLong("level", defaults.level),
            xp = j.optLong("xp", defaults.xp),
            gil = j.optLong("gil", defaults.gil),
            statPoints = j.optLong("statPoints", defaults.statPoints),
            skillPoints = j.optLong("skillPoints", defaults.skillPoints),
            strStat = j.optLong("strStat", defaults.strStat),
            agiStat = j.optLong("agiStat", defaults.agiStat),
            vitStat = j.optLong("vitStat", defaults.vitStat),
            intStat = j.optLong("intStat", defaults.intStat),
            sprStat = j.optLong("sprStat", defaults.sprStat),
            currentHp = j.optLong("currentHp", defaults.currentHp),
            currentMp = j.optLong("currentMp", defaults.currentMp),
            mapX = j.optLong("mapX", defaults.mapX),
            mapY = j.optLong("mapY", defaults.mapY),
            storyChapter = j.optLong("storyChapter", defaults.storyChapter),
            soloPartyMode = j.optBoolean("soloPartyMode", defaults.soloPartyMode),
            equippedWeaponId = j.optString("equippedWeaponId", defaults.equippedWeaponId),
            equippedArmorId = j.optString("equippedArmorId", defaults.equippedArmorId),
            equippedAccessoryId = j.optString("equippedAccessoryId", defaults.equippedAccessoryId),
            unlockedJobs = jsonToStringList(j.optJSONArray("unlockedJobs"), defaults.unlockedJobs),
            jobLevels = jsonToLongMap(j.optJSONObject("jobLevels"), defaults.jobLevels),
            skillRanks = jsonToLongMap(j.optJSONObject("skillRanks"), defaults.skillRanks),
            equippedSkillIds = jsonToStringList(j.optJSONArray("equippedSkillIds"), defaults.equippedSkillIds),
            inventory = jsonToLongMap(j.optJSONObject("inventory"), defaults.inventory),
            gearTiers = jsonToLongMap(j.optJSONObject("gearTiers"), defaults.gearTiers),
            gearElements = jsonToStringMap(j.optJSONObject("gearElements"), defaults.gearElements),
            activeQuests = jsonToStringList(j.optJSONArray("activeQuests"), defaults.activeQuests),
            completedQuests = jsonToStringList(j.optJSONArray("completedQuests"), defaults.completedQuests),
            questProgress = jsonToLongMap(j.optJSONObject("questProgress"), defaults.questProgress),
            weather = j.optString("weather", defaults.weather)
        )
    }

    private fun mapLongToJson(map: Map<String, Long>): JSONObject = JSONObject().apply {
        map.forEach { (k, v) -> put(k, v) }
    }

    private fun mapStringToJson(map: Map<String, String>): JSONObject = JSONObject().apply {
        map.forEach { (k, v) -> put(k, v) }
    }

    private fun jsonToStringList(arr: JSONArray?, fallback: List<String>): List<String> {
        if (arr == null) return fallback
        return List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotEmpty() }
    }

    private fun jsonToLongMap(obj: JSONObject?, fallback: Map<String, Long>): Map<String, Long> {
        if (obj == null) return fallback
        val result = mutableMapOf<String, Long>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            result[k] = obj.optLong(k, 0L)
        }
        return result
    }

    private fun jsonToStringMap(obj: JSONObject?, fallback: Map<String, String>): Map<String, String> {
        if (obj == null) return fallback
        val result = mutableMapOf<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            result[k] = obj.optString(k, "")
        }
        return result
    }

    private companion object {
        const val KEY_HERO = "guest_hero_save_v1"
    }
}

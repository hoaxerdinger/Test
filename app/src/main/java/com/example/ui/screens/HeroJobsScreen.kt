package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.HeroSave
import com.example.model.JobCategory
import com.example.model.SkillCategory
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class HeroSubTab(val label: String) {
    STATS("Stats"),
    JOBS("Jobs (10)"),
    SKILLS("Skills")
}

@Composable
fun HeroJobsScreen(
    hero: HeroSave,
    onAllocateStat: (String) -> Unit,
    onSwitchJob: (String) -> Unit,
    onUpgradeSkill: (String) -> Unit,
    onToggleEquipSkill: (String) -> Unit,
    onRenameHero: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableStateOf(HeroSubTab.STATS) }
    var editingName by remember { mutableStateOf(false) }
    var nameDraft by remember(hero.heroName) { mutableStateOf(hero.heroName) }

    val stats = GameCatalog.computeStats(hero)
    val activeJob = GameCatalog.jobsById[hero.jobId]

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sub-navigation Segmented Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HeroSubTab.entries.forEach { tab ->
                val selected = subTab == tab
                RetroButton(
                    text = tab.label,
                    onClick = { subTab = tab },
                    modifier = Modifier.weight(1f),
                    containerColor = if (selected) CrystalCyanDim else WindowBlueBottom,
                    borderColor = if (selected) CrystalCyan else OutlineSteel,
                    testTagValue = "hero_subtab_${tab.name.lowercase()}"
                )
            }
        }

        when (subTab) {
            HeroSubTab.STATS -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        RetroWindow(title = "Hero Profile") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                PixelHeroSprite(jobId = hero.jobId, frame = 0, facingLeft = false, size = 64.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    if (editingName) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = nameDraft,
                                                onValueChange = { nameDraft = it.take(20) },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            RetroButton(
                                                text = "Save",
                                                onClick = {
                                                    onRenameHero(nameDraft)
                                                    editingName = false
                                                },
                                                borderColor = EmeraldHp
                                            )
                                        }
                                    } else {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = hero.heroName,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = RoyalGold
                                            )
                                            IconButton(onClick = { editingName = true }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Rename Hero", tint = CrystalCyan, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Lv.${hero.level} ${activeJob?.name ?: ""} (Job Lv.${hero.jobLevels[hero.jobId] ?: 1})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrystalCyan
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    val neededXp = GameCatalog.xpForNextLevel(hero.level.toInt()).toInt()
                                    PixelBar("XP", hero.xp.toInt(), neededXp, ArcaneViolet)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatChip("ATK", stats.atk.toString(), CrimsonDamage)
                                StatChip("DEF", stats.def.toString(), EmeraldHp)
                                StatChip("MAG", stats.mag.toString(), ArcaneViolet)
                                StatChip("SPD", stats.spd.toString(), CrystalCyan)
                            }
                        }
                    }

                    item {
                        RetroWindow(
                            title = "Attribute Build · ${hero.statPoints} Stat Pts Available",
                            accentColor = if (hero.statPoints > 0) RoyalGold else PanelBorderGold
                        ) {
                            Text(
                                text = "Customize your hero build by investing Stat Points earned from Levels & Quests.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedBlue
                            )
                            Spacer(Modifier.height(10.dp))
                            val rows = listOf(
                                Triple("STR", hero.strStat, "Physical Attack & Weapon Damage"),
                                Triple("AGI", hero.agiStat, "Turn Speed & Critical Hit Chance"),
                                Triple("VIT", hero.vitStat, "Max HP & Physical Defense"),
                                Triple("INT", hero.intStat, "Elemental & Astral Spell Power"),
                                Triple("SPR", hero.sprStat, "Max MP & White Magic Healing")
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                rows.forEach { (key, value, desc) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("$key : $value", style = MaterialTheme.typography.titleSmall, color = TextIvory)
                                            Text(desc, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                        }
                                        IconButton(
                                            onClick = { onAllocateStat(key) },
                                            enabled = hero.statPoints > 0L,
                                            modifier = Modifier.testTag("add_stat_${key.lowercase()}")
                                        ) {
                                            Icon(
                                                Icons.Filled.Add,
                                                contentDescription = "Increase $key",
                                                tint = if (hero.statPoints > 0L) RoyalGold else OutlineSteel,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        RetroWindow(title = "Equipped Gear") {
                            val w = GameCatalog.itemsById[hero.equippedWeaponId]
                            val a = GameCatalog.itemsById[hero.equippedArmorId]
                            val acc = GameCatalog.itemsById[hero.equippedAccessoryId]
                            Text("Weapon: ${w?.name ?: "None"} (+${hero.gearTiers[hero.equippedWeaponId] ?: 0} ${hero.gearElements[hero.equippedWeaponId] ?: ""})", style = MaterialTheme.typography.bodyMedium, color = TextIvory)
                            Text("Armor: ${a?.name ?: "None"} (+${hero.gearTiers[hero.equippedArmorId] ?: 0})", style = MaterialTheme.typography.bodyMedium, color = TextIvory)
                            Text("Accessory: ${acc?.name ?: "None"}", style = MaterialTheme.typography.bodyMedium, color = TextIvory)
                        }
                    }
                }
            }

            HeroSubTab.JOBS -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(GameCatalog.jobs) { job ->
                        val unlocked = job.id in hero.unlockedJobs
                        val isCurrent = hero.jobId == job.id
                        val jLv = hero.jobLevels[job.id] ?: 1L
                        ClickableRetroCard(
                            onClick = { onSwitchJob(job.id) },
                            selected = isCurrent,
                            testTagValue = "job_card_${job.id}"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PixelHeroSprite(jobId = job.id, frame = 0, facingLeft = false, size = 48.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(job.name, style = MaterialTheme.typography.titleMedium, color = if (isCurrent) CrystalCyan else TextIvory)
                                        RetroBadge(
                                            text = if (job.category == JobCategory.CLASSIC) "Classic" else "New",
                                            color = if (job.category == JobCategory.CLASSIC) RoyalGold else ArcaneViolet
                                        )
                                        if (unlocked) {
                                            RetroBadge(text = "JLv.$jLv", color = EmeraldHp)
                                        }
                                    }
                                    Text("${job.title} · Passive: ${job.passiveName}", style = MaterialTheme.typography.bodySmall, color = RoyalGold)
                                    Text(job.passiveDesc, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                }
                                if (!unlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextMutedBlue, modifier = Modifier.size(20.dp))
                                } else if (isCurrent) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = CrystalCyan, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }
            }

            HeroSubTab.SKILLS -> {
                val activeJobSkills = GameCatalog.skills.filter { it.jobId == hero.jobId || it.category == SkillCategory.PASSIVE_MASTERY }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        RetroWindow(title = "Skill Points: ${hero.skillPoints} · Equipped (${hero.equippedSkillIds.size}/6)") {
                            Text(
                                text = "Spend Skill Points to unlock & rank up ${activeJob?.name ?: ""} skills or Universal Passives. Tap Equip to add to your battle deck.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedBlue
                            )
                        }
                    }

                    items(activeJobSkills) { skill ->
                        val rank = (hero.skillRanks[skill.id] ?: 0L).toInt()
                        val equipped = skill.id in hero.equippedSkillIds
                        RetroWindow(
                            borderColor = if (equipped) CrystalCyan else PanelBorderLight.copy(alpha = 0.65f),
                            contentPadding = 10.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(skill.name, style = MaterialTheme.typography.titleSmall, color = TextIvory)
                                        RetroBadge(
                                            text = if (skill.category == SkillCategory.PASSIVE_MASTERY) "Passive" else "${skill.mpCost} MP",
                                            color = if (skill.category == SkillCategory.PASSIVE_MASTERY) ArcaneViolet else MpAzure
                                        )
                                        RetroBadge(text = "Rank $rank/${skill.maxRank}", color = RoyalGold)
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(skill.description, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RetroButton(
                                    text = if (rank == 0) "Unlock (1 SP)" else if (rank < skill.maxRank) "Upgrade (1 SP)" else "Max Rank",
                                    onClick = { onUpgradeSkill(skill.id) },
                                    enabled = rank < skill.maxRank && hero.skillPoints > 0L,
                                    modifier = Modifier.weight(1f),
                                    borderColor = RoyalGold,
                                    testTagValue = "upgrade_skill_${skill.id}"
                                )
                                if (skill.category == SkillCategory.JOB_ACTIVE) {
                                    RetroButton(
                                        text = if (equipped) "Equipped" else "Equip",
                                        onClick = { onToggleEquipSkill(skill.id) },
                                        enabled = rank > 0,
                                        modifier = Modifier.weight(1f),
                                        containerColor = if (equipped) CrystalCyanDim else WindowBlueBottom,
                                        borderColor = if (equipped) CrystalCyan else OutlineSteel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color) {
    Surface(
        color = CrystalAbyss,
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text(value, style = MaterialTheme.typography.titleSmall, color = TextIvory)
        }
    }
}

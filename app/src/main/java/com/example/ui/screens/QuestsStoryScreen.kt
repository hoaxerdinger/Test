package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.HeroSave
import com.example.model.QuestType
import com.example.ui.components.PixelBar
import com.example.ui.components.RetroBadge
import com.example.ui.components.RetroButton
import com.example.ui.components.RetroWindow
import com.example.ui.theme.*

@Composable
fun QuestsStoryScreen(
    hero: HeroSave,
    onAcceptQuest: (String) -> Unit,
    onClaimQuest: (String) -> Unit,
    onOpenChapter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            RetroWindow(title = "Story Campaign · Chapter ${hero.storyChapter}/5") {
                Text(
                    text = "Restore the Four Elemental Crystals on the World Map to unlock new Jobs and confront Xande's Echo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedBlue
                )
            }
        }

        items(GameCatalog.chapters) { chap ->
            val unlocked = hero.storyChapter.toInt() >= chap.chapter
            val cleared = hero.storyChapter.toInt() > chap.chapter
            RetroWindow(
                borderColor = if (cleared) EmeraldHp else if (unlocked) RoyalGold else OutlineSteel,
                contentPadding = 10.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Ch.${chap.chapter}: ${chap.title}", style = MaterialTheme.typography.titleSmall, color = TextIvory)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (unlocked) chap.synopsis else "Complete Chapter ${chap.chapter - 1} to unlock.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedBlue
                        )
                        if (unlocked) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Shrine Coords: (${chap.shrineX}, ${chap.shrineY}) · ${chap.crystalName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrystalCyan
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    if (unlocked) {
                        RetroButton(
                            text = if (cleared) "Replay" else "Briefing",
                            onClick = { onOpenChapter(chap.chapter) },
                            borderColor = if (cleared) EmeraldHp else RoyalGold
                        )
                    }
                }
            }
        }

        item {
            RetroWindow(title = "Guild Quest Board (Stat & Skill Point Rewards)") {
                Text(
                    text = "Complete quests for Stat Points, Skill Points, Gil, and rare forging relics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedBlue
                )
            }
        }

        items(GameCatalog.quests) { quest ->
            val isCompleted = quest.id in hero.completedQuests
            val isActive = quest.id in hero.activeQuests
            val unlocked = hero.storyChapter.toInt() >= quest.minChapter
            val progress = when (quest.type) {
                QuestType.REACH_LEVEL -> hero.level.toInt()
                QuestType.CLEAR_CHAPTER -> if (hero.storyChapter.toInt() > quest.targetId.toInt()) 1 else 0
                else -> (hero.questProgress[quest.id] ?: 0L).toInt()
            }.coerceAtMost(quest.targetCount)
            val readyToClaim = isActive && !isCompleted && progress >= quest.targetCount

            RetroWindow(
                borderColor = when {
                    isCompleted -> EmeraldHp.copy(alpha = 0.6f)
                    readyToClaim -> RoyalGold
                    isActive -> CrystalCyan
                    else -> OutlineSteel
                },
                contentPadding = 10.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(quest.title, style = MaterialTheme.typography.titleSmall, color = TextIvory)
                    RetroBadge(
                        text = when {
                            isCompleted -> "Completed"
                            readyToClaim -> "Ready!"
                            isActive -> "Active"
                            else -> "Ch.${quest.minChapter}+"
                        },
                        color = if (isCompleted) EmeraldHp else if (readyToClaim) RoyalGold else CrystalCyan
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(quest.description, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Rewards: +${quest.rewardStatPoints} Stat Pts · +${quest.rewardSkillPoints} Skill Pts · ${quest.rewardXp} XP · ${quest.rewardGil} Gil",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalGold
                )
                if (isActive && !isCompleted) {
                    Spacer(Modifier.height(6.dp))
                    PixelBar("Progress", progress, quest.targetCount, CrystalCyan)
                }
                if (!isCompleted && unlocked) {
                    Spacer(Modifier.height(8.dp))
                    if (!isActive) {
                        RetroButton(
                            text = "Accept Quest",
                            onClick = { onAcceptQuest(quest.id) },
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = CrystalCyan
                        )
                    } else if (readyToClaim) {
                        RetroButton(
                            text = "Claim Rewards",
                            onClick = { onClaimQuest(quest.id) },
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = RoyalGold,
                            testTagValue = "claim_${quest.id}"
                        )
                    }
                }
            }
        }
    }
}

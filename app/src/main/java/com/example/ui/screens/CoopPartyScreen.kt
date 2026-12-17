package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.HeroSave
import com.example.model.PartyRoom
import com.example.model.SkillCategory
import com.example.model.SkillDefinition
import com.example.model.WeatherType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.UiState

@Composable
fun CoopPartyScreen(
    hero: HeroSave,
    currentUserId: String,
    isGuestMode: Boolean,
    myPartiesState: UiState<List<PartyRoom>>,
    activeRoom: PartyRoom?,
    onCreateParty: (title: String, bossId: String) -> Unit,
    onJoinParty: (code: String) -> Unit,
    onSelectParty: (String) -> Unit,
    onLeaveParty: (PartyRoom) -> Unit,
    onStartRaid: (PartyRoom, String) -> Unit,
    onReturnToLobby: (PartyRoom) -> Unit,
    onCoopAction: (PartyRoom, SkillDefinition?) -> Unit,
    onUpgradeToGoogle: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isGuestMode) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RetroWindow(title = "Co-Op Tavern · Guest Mode", borderColor = RoyalGold) {
                Text(
                    text = "You are currently playing in Local Guest Mode. All solo features (World Map, Story, 10 Jobs, Forging, Quests, Dynamic Weather) are active!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextIvory
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Sign in with Google to host or join real-time Co-Op Boss Raid Parties and sync your hero to the cloud.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedBlue
                )
                Spacer(Modifier.height(14.dp))
                RetroButton(
                    text = "Sign in with Google for Co-Op",
                    onClick = onUpgradeToGoogle,
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CrystalCyan,
                    testTagValue = "coop_guest_signin_btn"
                )
            }
        }
        return
    }

    var roomTitleInput by remember { mutableStateOf("${hero.heroName}'s Raid") }
    var joinCodeInput by remember { mutableStateOf("") }
    val raidBosses = remember { GameCatalog.enemies.filter { it.isBoss } }
    var selectedBossId by remember { mutableStateOf(raidBosses.first().id) }

    if (activeRoom != null) {
        val members = activeRoom.parsedMembers()
        val isHost = activeRoom.hostId == currentUserId
        val bossTpl = GameCatalog.enemiesById[activeRoom.bossId] ?: raidBosses.first()
        val weather = WeatherType.fromKey(activeRoom.weather)

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                RetroWindow(
                    title = "Party ${activeRoom.roomCode} · ${activeRoom.status}",
                    borderColor = CrystalCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeRoom.title, style = MaterialTheme.typography.titleMedium, color = RoyalGold)
                            Text("Share Room Code: ${activeRoom.roomCode} (${activeRoom.memberUids.size}/4 Heroes)", style = MaterialTheme.typography.bodySmall, color = CrystalCyan)
                            Text("Weather: ${weather.displayName}", style = MaterialTheme.typography.labelSmall, color = TextMutedBlue)
                        }
                        RetroButton(
                            text = if (isHost) "Disband" else "Leave",
                            onClick = { onLeaveParty(activeRoom) },
                            borderColor = CrimsonDamage
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("▸ ${activeRoom.lastEvent}", style = MaterialTheme.typography.bodySmall, color = TextIvory)
                }
            }

            if (activeRoom.status == "BATTLE") {
                item {
                    RetroWindow(title = "Co-Op Boss: ${activeRoom.bossName}", borderColor = CrimsonDamage) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                PixelEnemySprite(
                                    enemyId = bossTpl.id,
                                    colorHex = bossTpl.spriteColorHex,
                                    frame = (activeRoom.turnCount % 2).toInt(),
                                    size = 86.dp
                                )
                                Spacer(Modifier.height(6.dp))
                                PixelBar(
                                    label = "Weak: ${bossTpl.weakness.displayName} · Turn ${activeRoom.turnCount}",
                                    current = activeRoom.bossHp.toInt(),
                                    max = activeRoom.bossMaxHp.toInt(),
                                    barColor = CrimsonDamage,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        RetroButton(
                            text = "Strike Boss",
                            onClick = { onCoopAction(activeRoom, null) },
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = CrimsonDamage,
                            testTagValue = "coop_strike_btn"
                        )
                        val skills = hero.equippedSkillIds
                            .mapNotNull { GameCatalog.skillsById[it] }
                            .filter { it.category == SkillCategory.JOB_ACTIVE }
                        if (skills.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            skills.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { sk ->
                                        RetroButton(
                                            text = "${sk.name} (${sk.mpCost}MP)",
                                            onClick = { onCoopAction(activeRoom, sk) },
                                            modifier = Modifier.weight(1f),
                                            borderColor = if (sk.isHealing) EmeraldHp else CrystalCyan
                                        )
                                    }
                                }
                            }
                        }
                        if (isHost) {
                            Spacer(Modifier.height(4.dp))
                            RetroButton(
                                text = "Retreat to Camp",
                                onClick = { onReturnToLobby(activeRoom) },
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = TextMutedBlue
                            )
                        }
                    }
                }
            } else {
                // LOBBY CONTROLS
                if (isHost) {
                    item {
                        RetroWindow(title = "Select Raid Boss") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                raidBosses.forEach { boss ->
                                    val chosen = selectedBossId == boss.id
                                    ClickableRetroCard(
                                        onClick = { selectedBossId = boss.id },
                                        selected = chosen
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(boss.name, style = MaterialTheme.typography.titleSmall, color = TextIvory)
                                                Text("HP ${boss.maxHp} · Weak: ${boss.weakness.displayName}", style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                            }
                                            RetroBadge(text = "+${boss.xpReward} XP", color = RoyalGold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                RetroButton(
                                    text = "Launch Co-Op Raid!",
                                    onClick = { onStartRaid(activeRoom, selectedBossId) },
                                    modifier = Modifier.fillMaxWidth(),
                                    borderColor = RoyalGold,
                                    testTagValue = "start_coop_raid_btn"
                                )
                            }
                        }
                    }
                } else {
                    item {
                        RetroWindow {
                            Text("Waiting for party host to launch the Crystal Raid...", style = MaterialTheme.typography.bodyMedium, color = CrystalCyan)
                        }
                    }
                }
            }

            item {
                RetroWindow(title = "Party Roster (${members.size}/4)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        members.forEach { (uid, m) ->
                            val job = GameCatalog.jobsById[m.jobId]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PixelHeroSprite(jobId = m.jobId, frame = 0, facingLeft = false, size = 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${m.heroName} · Lv.${m.level}", style = MaterialTheme.typography.titleSmall, color = if (uid == currentUserId) RoyalGold else TextIvory)
                                        RetroBadge(job?.name ?: m.jobId, CrystalCyan)
                                    }
                                    PixelBar("HP", m.hp.toInt(), m.maxHp.toInt(), EmeraldHp)
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // No active room selected: Create / Join / Active Parties
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            RetroWindow(title = "Join Co-Op Party") {
                Text(
                    text = "Enter a 6-character Party Room Code to battle Crystal Raid Bosses together in real time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedBlue
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { joinCodeInput = it.uppercase().take(10) },
                        label = { Text("Room Code") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("join_room_code_input")
                    )
                    RetroButton(
                        text = "Join",
                        onClick = { onJoinParty(joinCodeInput) },
                        borderColor = CrystalCyan,
                        testTagValue = "join_party_btn"
                    )
                }
            }
        }

        item {
            RetroWindow(title = "Host New Party Room") {
                OutlinedTextField(
                    value = roomTitleInput,
                    onValueChange = { roomTitleInput = it.take(36) },
                    label = { Text("Party Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                RetroButton(
                    text = "Create Party Room",
                    onClick = { onCreateParty(roomTitleInput, selectedBossId) },
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = RoyalGold,
                    testTagValue = "create_party_btn"
                )
            }
        }

        item {
            RetroWindow(title = "Your Active Parties") {
                when (myPartiesState) {
                    is UiState.Loading -> Text("Checking party tavern...", style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                    is UiState.Error -> Text(myPartiesState.message, style = MaterialTheme.typography.bodySmall, color = CrimsonDamage)
                    is UiState.Success -> {
                        val list = myPartiesState.data
                        if (list.isEmpty()) {
                            Text("No active co-op rooms yet. Host one above or join with a friend's code!", style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                list.forEach { room ->
                                    ClickableRetroCard(
                                        onClick = { onSelectParty(room.roomCode) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("${room.title} (${room.roomCode})", style = MaterialTheme.typography.titleSmall, color = RoyalGold)
                                                Text("${room.memberUids.size}/4 Heroes · ${room.status} · ${room.bossName}", style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                            }
                                            RetroBadge("Enter", CrystalCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

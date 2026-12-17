package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.ChiptuneAudioEngine
import com.example.audio.ChiptuneTrack
import com.example.data.CrystalRepository
import com.example.data.LocalGuestStore
import com.example.model.HeroSave
import com.example.model.StoryChapter
import com.example.ui.components.RetroBadge
import com.example.ui.components.RetroButton
import com.example.ui.components.RetroWindow
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.CrystalViewModel
import com.example.viewmodel.MainTab
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrystalSagaTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(false) }
    val audioEngine = remember { ChiptuneAudioEngine() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isGuestMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
            audioEngine.release()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> audioEngine.onLifecyclePause()
                Lifecycle.Event.ON_RESUME -> audioEngine.onLifecycleResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val user = currentUser
    if (user == null && !isGuestMode) {
        LaunchedEffect(Unit) {
            audioEngine.playTrack(ChiptuneTrack.TITLE)
        }
        AuthScreen(
            onAuthSuccess = {
                isGuestMode = false
                currentUser = Firebase.auth.currentUser
            },
            onContinueAsGuest = {
                isGuestMode = true
            }
        )
    } else if (user != null) {
        val uid = user.uid
        LaunchedEffect(uid) {
            audioEngine.playTrack(ChiptuneTrack.OVERWORLD)
        }
        key(uid) {
            CrystalSagaShell(
                currentUserId = uid,
                isGuestMode = false,
                audioEngine = audioEngine,
                onExitGuestToSignIn = { isGuestMode = false }
            )
        }
    } else {
        LaunchedEffect("guest") {
            audioEngine.playTrack(ChiptuneTrack.OVERWORLD)
        }
        key("guest") {
            CrystalSagaShell(
                currentUserId = "guest",
                isGuestMode = true,
                audioEngine = audioEngine,
                onExitGuestToSignIn = { isGuestMode = false }
            )
        }
    }
}

@Composable
private fun CrystalSagaShell(
    currentUserId: String,
    isGuestMode: Boolean,
    audioEngine: ChiptuneAudioEngine,
    onExitGuestToSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: CrystalViewModel = viewModel(
        key = "${currentUserId}_$isGuestMode",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                if (isGuestMode) {
                    CrystalViewModel(
                        repository = null,
                        guestStore = LocalGuestStore(app),
                        currentUserId = "guest",
                        isGuestMode = true,
                        audio = audioEngine
                    )
                } else {
                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                    CrystalViewModel(
                        repository = CrystalRepository(db),
                        guestStore = null,
                        currentUserId = currentUserId,
                        isGuestMode = false,
                        audio = audioEngine
                    )
                }
            }
        }
    )

    val heroState by vm.heroState.collectAsStateWithLifecycle()
    val myPartiesState by vm.myPartiesState.collectAsStateWithLifecycle()
    val activePartyRoom by vm.activePartyRoom.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val battleState by vm.battleState.collectAsStateWithLifecycle()
    val storyModal by vm.storyChapterModal.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
    val isMuted by vm.isMuted.collectAsStateWithLifecycle()
    var showCharacterStudio by remember { mutableStateOf(false) }

    if (showCharacterStudio) {
        BackHandler { showCharacterStudio = false }
    } else if (battleState != null) {
        BackHandler {
            if (battleState?.outcome != com.example.viewmodel.BattleOutcome.ONGOING) {
                vm.closeBattleScreen()
            } else {
                vm.battleFlee()
            }
        }
    } else if (storyModal != null) {
        BackHandler { vm.dismissStoryModal() }
    } else if (selectedTab != MainTab.WORLD) {
        BackHandler { vm.selectTab(MainTab.WORLD) }
    }

    when (val state = heroState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CrystalVoid),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = CrystalCyan)
                    Spacer(Modifier.height(12.dp))
                    Text("Awakening the Wind Crystal...", style = MaterialTheme.typography.titleSmall, color = CrystalCyan)
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CrystalVoid)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                RetroWindow(title = "Crystal Sync Error") {
                    Text(state.message, style = MaterialTheme.typography.bodyMedium, color = CrimsonDamage)
                    Spacer(Modifier.height(12.dp))
                    RetroButton(
                        text = "Sign Out",
                        onClick = { signOutUser(credentialManager, scope) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        is UiState.Success -> {
            val hero = state.data
            val activeBattle = battleState
            if (showCharacterStudio) {
                CharacterStudioScreen(onClose = { showCharacterStudio = false })
            } else if (activeBattle != null) {
                BattleScreen(
                    hero = hero,
                    battle = activeBattle,
                    onSelectEnemy = vm::selectBattleEnemy,
                    onSelectAlly = vm::selectBattleAlly,
                    onMenuPausedChanged = vm::setBattleMenuPaused,
                    onAttack = vm::battleAttack,
                    onDefend = vm::battleDefend,
                    onUseSkill = vm::battleUseSkill,
                    onSummon = vm::battleSummon,
                    onLimitBreak = vm::battleLimitBreak,
                    onUseItem = vm::battleUseItem,
                    onFlee = vm::battleFlee,
                    onClose = vm::closeBattleScreen
                )
            } else {
                MainGameScaffold(
                    hero = hero,
                    currentUserId = currentUserId,
                    isGuestMode = isGuestMode,
                    selectedTab = selectedTab,
                    myPartiesState = myPartiesState,
                    activePartyRoom = activePartyRoom,
                    statusBanner = statusBanner,
                    isMuted = isMuted,
                    onSelectTab = vm::selectTab,
                    onToggleMute = vm::toggleMute,
                    onOpenCharacterStudio = { showCharacterStudio = true },
                    onSignOut = {
                        if (isGuestMode) onExitGuestToSignIn()
                        else signOutUser(credentialManager, scope)
                    },
                    onUpgradeToGoogle = {
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { onExitGuestToSignIn() },
                            onAuthError = { _ -> onExitGuestToSignIn() },
                            scope = scope
                        )
                    },
                    onDismissBanner = vm::clearBanner,
                    vm = vm
                )
            }

            storyModal?.let { chapter ->
                StoryDialogueDialog(
                    chapter = chapter,
                    onDismiss = vm::dismissStoryModal
                )
            }
        }
    }
}

@Composable
private fun MainGameScaffold(
    hero: HeroSave,
    currentUserId: String,
    isGuestMode: Boolean,
    selectedTab: MainTab,
    myPartiesState: UiState<List<com.example.model.PartyRoom>>,
    activePartyRoom: com.example.model.PartyRoom?,
    statusBanner: String?,
    isMuted: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onToggleMute: () -> Unit,
    onOpenCharacterStudio: () -> Unit,
    onSignOut: () -> Unit,
    onUpgradeToGoogle: () -> Unit,
    onDismissBanner: () -> Unit,
    vm: CrystalViewModel
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CrystalVoid,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = WindowBlueBottom,
                tonalElevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("CRYSTAL SAGA", style = MaterialTheme.typography.titleMedium, color = CrystalCyan)
                                if (isGuestMode) {
                                    RetroBadge(text = "GUEST", color = RoyalGold)
                                }
                            }
                            Text(
                                "${hero.gil} Gil · ${hero.statPoints} SP / ${hero.skillPoints} SK",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = onOpenCharacterStudio,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .testTag("character_studio_header_btn"),
                                color = Color(0x33EAB308),
                                border = androidx.compose.foundation.BorderStroke(1.2.dp, RoyalGold),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(15.dp))
                                    Text("Character Studio", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = RoyalGold)
                                }
                            }
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier.testTag("audio_mute_btn")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isMuted) "Unmute Chiptune" else "Mute Chiptune",
                                    tint = if (isMuted) TextMutedBlue else CrystalCyan
                                )
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("sign_out_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = if (isGuestMode) "Back to Sign-In" else "Sign Out",
                                    tint = TextMutedBlue
                                )
                            }
                        }
                    }

                    if (!statusBanner.isNullOrBlank()) {
                        Surface(
                            onClick = onDismissBanner,
                            color = CrystalCyanDim.copy(alpha = 0.85f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "★ $statusBanner",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextIvory,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = WindowBlueBottom,
                contentColor = TextIvory,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == MainTab.WORLD,
                    onClick = { onSelectTab(MainTab.WORLD) },
                    icon = { Icon(Icons.Filled.Public, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_world), maxLines = 1) },
                    colors = retroNavColors(),
                    modifier = Modifier.testTag("nav_world")
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.HERO,
                    onClick = { onSelectTab(MainTab.HERO) },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_party), maxLines = 1) },
                    colors = retroNavColors(),
                    modifier = Modifier.testTag("nav_hero")
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.FORGE,
                    onClick = { onSelectTab(MainTab.FORGE) },
                    icon = { Icon(Icons.Filled.Build, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_craft), maxLines = 1) },
                    colors = retroNavColors(),
                    modifier = Modifier.testTag("nav_forge")
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.QUESTS,
                    onClick = { onSelectTab(MainTab.QUESTS) },
                    icon = { Icon(Icons.Filled.MenuBook, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_quests), maxLines = 1) },
                    colors = retroNavColors(),
                    modifier = Modifier.testTag("nav_quests")
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.COOP,
                    onClick = { onSelectTab(MainTab.COOP) },
                    icon = { Icon(Icons.Filled.Group, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_coop), maxLines = 1) },
                    colors = retroNavColors(),
                    modifier = Modifier.testTag("nav_coop")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                MainTab.WORLD -> WorldMapScreen(
                    hero = hero,
                    onMove = vm::moveHero,
                    onInteract = vm::interactCurrentTile,
                    onPatrol = vm::triggerPatrolBattle,
                    onShowcaseBattle = vm::startShowcaseBattle,
                    onOpenCharacterStudio = onOpenCharacterStudio,
                    onRestInn = vm::restAtInn,
                    onCycleWeather = vm::cycleWeatherManually,
                    onToggleSoloMode = vm::toggleSoloPartyMode,
                    onOpenChapter = vm::openStoryChapter
                )
                MainTab.HERO -> HeroJobsScreen(
                    hero = hero,
                    onAllocateStat = vm::allocateStatPoint,
                    onSwitchJob = vm::switchJob,
                    onUpgradeSkill = vm::upgradeOrUnlockSkill,
                    onToggleEquipSkill = vm::toggleEquipSkill,
                    onRenameHero = vm::updateHeroName
                )
                MainTab.FORGE -> ForgeInventoryScreen(
                    hero = hero,
                    onCraftRecipe = vm::craftRecipe,
                    onTemperGear = vm::temperGear,
                    onInfuseGear = vm::infuseGearElement,
                    onEquipItem = vm::equipItem,
                    onUseConsumable = vm::useConsumableOutOfBattle,
                    onBuyItem = vm::buyShopItem
                )
                MainTab.QUESTS -> QuestsStoryScreen(
                    hero = hero,
                    onAcceptQuest = vm::acceptQuest,
                    onClaimQuest = vm::claimQuestReward,
                    onOpenChapter = vm::openStoryChapter
                )
                MainTab.COOP -> CoopPartyScreen(
                    hero = hero,
                    currentUserId = currentUserId,
                    isGuestMode = isGuestMode,
                    myPartiesState = myPartiesState,
                    activeRoom = activePartyRoom,
                    onCreateParty = vm::createCoopParty,
                    onJoinParty = vm::joinCoopParty,
                    onSelectParty = vm::selectPartyRoom,
                    onLeaveParty = vm::leaveCoopParty,
                    onStartRaid = vm::startCoopRaid,
                    onReturnToLobby = vm::returnCoopToLobby,
                    onCoopAction = vm::performCoopAction,
                    onUpgradeToGoogle = onUpgradeToGoogle
                )
            }
        }
    }
}

@Composable
private fun retroNavColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = CrystalCyan,
    selectedTextColor = CrystalCyan,
    indicatorColor = CrystalCyanDim.copy(alpha = 0.55f),
    unselectedIconColor = TextMutedBlue,
    unselectedTextColor = TextMutedBlue
)

@Composable
private fun StoryDialogueDialog(
    chapter: StoryChapter,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WindowBlueBottom,
        titleContentColor = RoyalGold,
        textContentColor = TextIvory,
        title = {
            Text("Ch.${chapter.chapter}: ${chapter.title}", style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(chapter.synopsis, style = MaterialTheme.typography.bodySmall, color = CrystalCyan)
                chapter.dialogueLines.forEach { (speaker, line) ->
                    Text("$speaker: \"$line\"", style = MaterialTheme.typography.bodyMedium, color = TextIvory)
                }
                Text(
                    "Objective: Travel to (${chapter.shrineX}, ${chapter.shrineY}) on the World Map.",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalGold
                )
            }
        },
        confirmButton = {
            RetroButton(text = "Onward!", onClick = onDismiss, borderColor = RoyalGold)
        }
    )
}

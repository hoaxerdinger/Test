package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalHotel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.HeroSave
import com.example.model.TileType
import com.example.model.WeatherType
import com.example.ui.components.PixelBar
import com.example.ui.components.PixelHeroSprite
import com.example.ui.components.RetroBadge
import com.example.ui.components.RetroButton
import com.example.ui.components.RetroWindow
import com.example.ui.components.SpritePose
import com.example.ui.components.WeatherOverlay
import com.example.ui.components.WorldMapCanvas
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun WorldMapScreen(
    hero: HeroSave,
    onMove: (dx: Int, dy: Int) -> Unit,
    onInteract: () -> Unit,
    onPatrol: () -> Unit,
    onShowcaseBattle: () -> Unit = {},
    onOpenCharacterStudio: () -> Unit = {},
    onRestInn: () -> Unit,
    onCycleWeather: () -> Unit,
    onToggleSoloMode: () -> Unit,
    onOpenChapter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = GameCatalog.computeStats(hero)
    val weather = WeatherType.fromKey(hero.weather)
    val currentPoi = GameCatalog.poiAt(hero.mapX.toInt(), hero.mapY.toInt())
    val chapter = GameCatalog.chapters.firstOrNull { it.chapter == hero.storyChapter.toInt() }
    val job = GameCatalog.jobsById[hero.jobId]

    val infinite = rememberInfiniteTransition(label = "map_anim")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Restart),
        label = "wave"
    )
    val animFrame = wavePhase.toInt() % 2

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Hero Party Quick Status + Weather Compass
        RetroWindow(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PixelHeroSprite(jobId = hero.jobId, frame = animFrame, facingLeft = false, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${hero.heroName} · Lv.${hero.level}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextIvory
                        )
                        RetroBadge(text = job?.name ?: "Hero", color = CrystalCyan)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PixelBar(
                            label = "HP",
                            current = hero.currentHp.toInt().coerceAtMost(stats.maxHp),
                            max = stats.maxHp,
                            barColor = EmeraldHp,
                            modifier = Modifier.weight(1f)
                        )
                        PixelBar(
                            label = "MP",
                            current = hero.currentMp.toInt().coerceAtMost(stats.maxMp),
                            max = stats.maxMp,
                            barColor = MpAzure,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onCycleWeather,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("weather_toggle_btn"),
                    color = CrystalAbyss.copy(alpha = 0.7f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CrystalCyan.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Cloud, contentDescription = "Weather", tint = CrystalCyan, modifier = Modifier.size(18.dp))
                        Column {
                            Text(weather.displayName, style = MaterialTheme.typography.labelMedium, color = CrystalCyan)
                            Text(weather.summary, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue, maxLines = 1)
                        }
                    }
                }

                Surface(
                    onClick = onToggleSoloMode,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("solo_party_toggle"),
                    color = CrystalAbyss.copy(alpha = 0.7f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (hero.soloPartyMode) Icons.Filled.Person else Icons.Filled.Group,
                            contentDescription = "Party Mode",
                            tint = RoyalGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hero.soloPartyMode) "Solo" else "4-Party",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalGold
                        )
                    }
                }
            }
        }

        // Overhead Pixel-Art World Map Viewport (13x9 camera window centered on hero)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(258.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(2.dp, PanelBorderLight, RoundedCornerShape(8.dp))
                .background(CrystalVoid)
        ) {
            val viewCols = 13
            val viewRows = 9
            val animHeroX by animateFloatAsState(
                targetValue = hero.mapX.toFloat(),
                animationSpec = tween(durationMillis = 155, easing = LinearEasing),
                label = "hero_map_x"
            )
            val animHeroY by animateFloatAsState(
                targetValue = hero.mapY.toFloat(),
                animationSpec = tween(durationMillis = 155, easing = LinearEasing),
                label = "hero_map_y"
            )
            var lastTileX by remember { mutableStateOf(hero.mapX.toInt()) }
            var facingLeft by remember { mutableStateOf(false) }
            LaunchedEffect(hero.mapX) {
                val cur = hero.mapX.toInt()
                if (cur < lastTileX) facingLeft = true
                else if (cur > lastTileX) facingLeft = false
                lastTileX = cur
            }

            val isMoving = abs(animHeroX - hero.mapX.toFloat()) > 0.02f ||
                abs(animHeroY - hero.mapY.toFloat()) > 0.02f
            var walkStep by remember { mutableStateOf(0) }
            LaunchedEffect(isMoving) {
                while (isMoving) {
                    delay(85L)
                    walkStep = (walkStep + 1) % 4
                }
                walkStep = 0
            }

            val overworldPose = if (isMoving) {
                when (walkStep) {
                    0 -> SpritePose.WALK_1
                    1 -> SpritePose.WALK_2
                    2 -> SpritePose.WALK_3
                    else -> SpritePose.WALK_2
                }
            } else {
                if (animFrame == 1) SpritePose.IDLE_B else SpritePose.IDLE_A
            }

            val camXf = (animHeroX - viewCols / 2f).coerceIn(0f, (GameCatalog.MAP_WIDTH - viewCols).toFloat())
            val camYf = (animHeroY - viewRows / 2f).coerceIn(0f, (GameCatalog.MAP_HEIGHT - viewRows).toFloat())

            WorldMapCanvas(
                heroX = hero.mapX.toInt(),
                heroY = hero.mapY.toInt(),
                camXf = camXf,
                camYf = camYf,
                viewCols = viewCols,
                viewRows = viewRows,
                animFrame = animFrame,
                chapter = chapter,
                onMove = onMove,
                modifier = Modifier.fillMaxSize()
            )

            // Smoothly interpolated Hero Sprite
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val relX = animHeroX - camXf
                val relY = animHeroY - camYf
                val cellW = maxWidth / viewCols
                val cellH = maxHeight / viewRows
                Box(
                    modifier = Modifier
                        .offset(x = cellW * relX, y = cellH * relY)
                        .size(width = cellW, height = cellH),
                    contentAlignment = Alignment.Center
                ) {
                    PixelHeroSprite(
                        jobId = hero.jobId,
                        frame = animFrame,
                        facingLeft = facingLeft,
                        size = 38.dp,
                        pose = overworldPose
                    )
                }
            }

            WeatherOverlay(weather = weather, modifier = Modifier.fillMaxSize())

            // Coordinate & Chapter chip
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(CrystalVoid.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                    .border(1.dp, PanelBorderGold.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Ch.${hero.storyChapter} · (${hero.mapX},${hero.mapY})",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalGold
                )
            }
        }

        // Current Tile / POI Card + Story Guidance
        RetroWindow(
            title = currentPoi?.name ?: "Overworld · ${chapter?.regionName ?: "Crystal Realm"}",
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = currentPoi?.description ?: (chapter?.synopsis ?: "Explore the realm and battle monsters."),
                style = MaterialTheme.typography.bodyMedium,
                color = TextIvory
            )
            Spacer(Modifier.height(10.dp))

            // Controls Row: Retro D-Pad on Left + Action Stack on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Retro D-Pad
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DPadButton(
                        icon = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Move North",
                        testTag = "dpad_up",
                        onClick = { onMove(0, -1) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DPadButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Move West",
                            testTag = "dpad_left",
                            onClick = { onMove(-1, 0) }
                        )
                        Surface(
                            modifier = Modifier.size(48.dp),
                            color = CrystalAbyss,
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSteel),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Explore, contentDescription = null, tint = CrystalCyan, modifier = Modifier.size(20.dp))
                            }
                        }
                        DPadButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Move East",
                            testTag = "dpad_right",
                            onClick = { onMove(1, 0) }
                        )
                    }
                    DPadButton(
                        icon = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Move South",
                        testTag = "dpad_down",
                        onClick = { onMove(0, 1) }
                    )
                }

                // Action Buttons
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RetroButton(
                        text = when {
                            currentPoi?.bossId != null -> "Challenge Shrine Boss"
                            currentPoi?.isInn == true -> "Enter Town / Rest"
                            else -> "Search / Battle"
                        },
                        onClick = onInteract,
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (currentPoi?.bossId != null) CrimsonDamage else CrystalCyan,
                        testTagValue = "world_interact_button"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RetroButton(
                            text = "Hunt",
                            onClick = onPatrol,
                            modifier = Modifier.weight(1f),
                            borderColor = ForgeAmber,
                            testTagValue = "world_hunt_button"
                        )
                        RetroButton(
                            text = "Camp",
                            onClick = onRestInn,
                            modifier = Modifier.weight(1f),
                            borderColor = EmeraldHp,
                            testTagValue = "world_camp_button"
                        )
                    }
                    Surface(
                        onClick = onOpenCharacterStudio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("character_studio_world_btn"),
                        color = Color(0xD8080C1E),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, RoyalGold),
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Character Studio (HD-2D Inspection)", style = MaterialTheme.typography.labelLarge, color = RoyalGold, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = onShowcaseBattle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("battle_showcase_button"),
                        color = WindowBlueTop.copy(alpha = 0.85f),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, CrystalCyan),
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.SportsKabaddi, contentDescription = null, tint = CrystalCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("HD-2D Battle Scene Preview", style = MaterialTheme.typography.labelLarge, color = CrystalCyan)
                        }
                    }
                    Surface(
                        onClick = { onOpenChapter(hero.storyChapter.toInt()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("story_recap_button"),
                        color = ArcaneVioletDim.copy(alpha = 0.55f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ArcaneViolet),
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, tint = ArcaneViolet, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Chapter ${hero.storyChapter} Chronicle", style = MaterialTheme.typography.labelLarge, color = TextIvory)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DPadButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val scope = rememberCoroutineScope()
    Surface(
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        currentOnClick()
                        val holdJob = scope.launch {
                            delay(240L)
                            while (true) {
                                currentOnClick()
                                delay(160L)
                            }
                        }
                        tryAwaitRelease()
                        holdJob.cancel()
                    }
                )
            },
        color = WindowBlueTop,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, PanelBorderGold),
        shape = RoundedCornerShape(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = TextIvory, modifier = Modifier.size(26.dp))
        }
    }
}

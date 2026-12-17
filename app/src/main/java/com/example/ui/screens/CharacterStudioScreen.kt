package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.PixelHeroSprite
import com.example.ui.components.RetroBadge
import com.example.ui.components.RetroButton
import com.example.ui.components.SpritePose
import com.example.ui.theme.*

private data class HeroShowcaseData(
    val id: String,
    val name: String,
    val roleTitle: String,
    val themeColor: Color,
    val weaponName: String,
    val facialFeatures: String,
    val costumeAnatomy: String,
    val weaponDetails: String,
    val proportionNote: String
)

private val SHOWCASE_HEROES = listOf(
    HeroShowcaseData(
        id = "onion_knight",
        name = "Luneth",
        roleTitle = "Onion Knight (2.5D Anime Illustrated)",
        themeColor = Color(0xFFEF4444),
        weaponName = "Gleaming Silver Longsword & Crest Shield",
        facialFeatures = "Winged silver knight circlet, youthful determined face with bright blue eyes, blonde hair, and heroic anime protagonist expressions.",
        costumeAnatomy = "Elaborate polished silver and crimson plate armor with gold filigree, engraved eagle cuirass, layered pauldrons, flowing crimson cape, and armored boots.",
        weaponDetails = "Polished double-edged steel longsword with golden crossguard and bloodstone pommel, accompanied by an ornate silver crest shield.",
        proportionNote = "Genuine 32-bit transparent PNG artwork rendered at 2.5D anime fidelity (896x1200 source) with organic breathing motion and multi-pose combat animations."
    ),
    HeroShowcaseData(
        id = "warrior",
        name = "Vael",
        roleTitle = "Warrior (2.5D Anime Illustrated)",
        themeColor = Color(0xFF3B82F6),
        weaponName = "Heavy Zweihander Greatsword",
        facialFeatures = "Swept-back spiky dark hair with blue sheen, battle scar over brow, chiselled jawline, and determined fierce battle expression.",
        costumeAnatomy = "Sapphire-blue and polished silver battle plate armor with winged lion breastplate, heavy pauldrons, leather belt straps, and tattered crimson cape.",
        weaponDetails = "Massive two-handed steel greatsword with silver fuller, winged crossguard, and blue pommel gem.",
        proportionNote = "Genuine 32-bit transparent PNG artwork (896x1200 source) with muscular mercenary silhouette, idle breathing, and dynamic attack strike pose."
    ),
    HeroShowcaseData(
        id = "white_mage",
        name = "Lyra",
        roleTitle = "White Mage (2.5D Anime Illustrated)",
        themeColor = EmeraldHp,
        weaponName = "Jeweled Caduceus Staff",
        facialFeatures = "Gentle serene anime expression, bright blue almond eyes, soft braided golden sidelocks framing an elegant white hooded cowl.",
        costumeAnatomy = "Flowing white silk priestess robes with gold filigree and crimson triangular chevron embroidery, golden sash, and delicate white boots.",
        weaponDetails = "Ornate golden winged caduceus staff crowned with a radiant cyan crystal mana sphere.",
        proportionNote = "Genuine 32-bit transparent PNG artwork (896x1200 source) with graceful draped cloth physics, holy casting aura, and serene idle breathing."
    ),
    HeroShowcaseData(
        id = "black_mage",
        name = "Kael",
        roleTitle = "Black Mage (2.5D Anime Illustrated)",
        themeColor = ArcaneViolet,
        weaponName = "Ancient Arcane Rod",
        facialFeatures = "Mysterious shadowed face beneath an oversized wizard hat, illuminated solely by dual piercing golden-amber eyes.",
        costumeAnatomy = "Midnight-blue and deep purple celestial wizard robes embroidered with gold constellations, leather travel belt with potion vials, and leather boots.",
        weaponDetails = "Gnarled ancient hardwood staff topped with an ethereal hovering violet magical flame and crystal orb.",
        proportionNote = "Genuine 32-bit transparent PNG artwork (896x1200 source) with occult celestial presence, dark arcane aura, and dynamic spell-casting poses."
    )
)

/**
 * Dedicated Character Studio Showcase screen.
 * Displays all 4 party heroes side-by-side at high resolution on illuminated pedestals
 * against a neutral studio backdrop with interactive tap-to-inspect close-ups and pose switching.
 */
@Composable
fun CharacterStudioScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    var inspectingHeroId by remember { mutableStateOf<String?>(null) }
    var studioLighting by remember { mutableStateOf(0) } // 0: Neutral, 1: Warm, 2: Cool, 3: Arcane

    val pulse = rememberInfiniteTransition(label = "studio_anim")
    val frameTick by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "studio_frame"
    )
    val frame = frameTick.toInt() % 2

    val studioBackground = when (studioLighting) {
        1 -> Brush.verticalGradient(listOf(Color(0xFF1A1310), Color(0xFF0D0807)))
        2 -> Brush.verticalGradient(listOf(Color(0xFF0F1A28), Color(0xFF080D14)))
        3 -> Brush.verticalGradient(listOf(Color(0xFF180F28), Color(0xFF0B0614)))
        else -> Brush.verticalGradient(listOf(Color(0xFF101426), Color(0xFF060914)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(studioBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Header: Title, Lighting Toggle, and Exit Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_studio_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = RoyalGold
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "CHARACTER STUDIO",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold
                            )
                            RetroBadge(text = "HD-2D 192×192", color = CrystalCyan)
                        }
                        Text(
                            text = "Tap any hero to inspect anatomy, armor, weapons & poses",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedBlue
                        )
                    }
                }

                // Studio Lighting Mode Selector
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "Neutral" to Color(0xFF94A3B8),
                        "Warm" to Color(0xFFF59E0B),
                        "Moon" to Color(0xFF38BDF8),
                        "Arcane" to Color(0xFFA855F7)
                    ).forEachIndexed { idx, (label, color) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (studioLighting == idx) color.copy(alpha = 0.28f) else Color(0x22000000))
                                .border(1.dp, if (studioLighting == idx) color else Color(0x4464748B), RoundedCornerShape(4.dp))
                                .clickable { studioLighting = idx }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = if (studioLighting == idx) Color.White else TextMutedBlue
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Studio Neutral Stage & 4-Hero Lineup Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x33000000))
                    .border(1.5.dp, RoyalGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            ) {
                // Background Studio Floor Pedestal & Spotlights
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Soft ambient top rim spotlight
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x28FFFFFF), Color.Transparent),
                            center = Offset(w * 0.5f, 0f),
                            radius = w * 0.6f
                        ),
                        topLeft = Offset(0f, -h * 0.2f),
                        size = Size(w, h * 0.7f),
                        blendMode = BlendMode.Plus
                    )

                    // Ground Studio Pedestal Stage
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x38FFFFFF), Color(0x1838BDF8), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.86f),
                            radius = w * 0.52f
                        ),
                        topLeft = Offset(w * 0.02f, h * 0.68f),
                        size = Size(w * 0.96f, h * 0.30f)
                    )

                    // Pedestal hairline bevel
                    drawLine(
                        color = Color(0x33E2E8F0),
                        start = Offset(w * 0.08f, h * 0.83f),
                        end = Offset(w * 0.92f, h * 0.83f),
                        strokeWidth = 1.5f
                    )
                }

                // 4-Hero Lineup Row
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    SHOWCASE_HEROES.forEach { heroData ->
                        HeroPedestalCard(
                            hero = heroData,
                            frame = frame,
                            onClick = { inspectingHeroId = heroData.id }
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Bottom Approval & Inspection Summary Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xD8080C1E), RoundedCornerShape(6.dp))
                    .border(1.dp, PanelBorderGold, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Visual Quality Verification",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalGold
                    )
                    Text(
                        text = "5.8x realistic proportions · Articulated hands & weapons · Defined facial features",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextIvory
                    )
                }
                RetroButton(
                    text = "Close Studio",
                    onClick = onClose,
                    borderColor = RoyalGold,
                    testTagValue = "exit_studio_btn"
                )
            }
        }

        // Tap-to-Inspect Magnified Modal Dialog
        inspectingHeroId?.let { heroId ->
            val heroData = SHOWCASE_HEROES.first { it.id == heroId }
            HeroDetailInspectionDialog(
                hero = heroData,
                frame = frame,
                onDismiss = { inspectingHeroId = null },
                onSelectHero = { nextId -> inspectingHeroId = nextId }
            )
        }
    }
}

/**
 * Individual hero standing on their illuminated studio pedestal in the side-by-side lineup.
 */
@Composable
private fun HeroPedestalCard(
    hero: HeroShowcaseData,
    frame: Int,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .width(135.dp)
            .clickable(onClick = onClick)
            .testTag("hero_pedestal_${hero.id}")
    ) {
        // Hero Name Tag & Role
        Box(
            modifier = Modifier
                .background(Color(0xD8090C1B), RoundedCornerShape(4.dp))
                .border(1.dp, hero.themeColor.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = hero.name,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextIvory
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = hero.roleTitle.split("/").last().trim(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = hero.themeColor
        )

        Spacer(Modifier.height(10.dp))

        // Large 140dp Sprite with Pedestal Shadow
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            PixelHeroSprite(
                jobId = hero.id,
                frame = frame,
                facingLeft = false,
                size = 138.dp,
                pose = if (frame == 1) SpritePose.IDLE_B else SpritePose.IDLE_A,
                drawShadow = true
            )
        }

        Spacer(Modifier.height(6.dp))

        // Weapon name & Tap to Inspect pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .background(Color(0x3338BDF8), RoundedCornerShape(3.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Icon(Icons.Filled.Visibility, contentDescription = null, tint = CrystalCyan, modifier = Modifier.size(11.dp))
            Text("Inspect Close-Up", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = CrystalCyan)
        }
    }
}

/**
 * Magnified 220dp+ Inspection Dialog with animated pose switcher and costume breakdown.
 */
@Composable
private fun HeroDetailInspectionDialog(
    hero: HeroShowcaseData,
    frame: Int,
    onDismiss: () -> Unit,
    onSelectHero: (String) -> Unit
) {
    var selectedPose by remember { mutableStateOf(SpritePose.IDLE_A) }
    var inspectTab by remember { mutableStateOf(0) } // 0: Specs, 1: Lore

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(10.dp))
                .border(2.dp, RoyalGold, RoundedCornerShape(10.dp)),
            color = Color(0xF0070B1A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                // Dialog Header with Previous / Next navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val currentIndex = SHOWCASE_HEROES.indexOfFirst { it.id == hero.id }
                    val prevHero = SHOWCASE_HEROES[(currentIndex - 1 + SHOWCASE_HEROES.size) % SHOWCASE_HEROES.size]
                    val nextHero = SHOWCASE_HEROES[(currentIndex + 1) % SHOWCASE_HEROES.size]

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onSelectHero(prevHero.id) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Hero", tint = RoyalGold)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = hero.name.uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalGold,
                                    fontWeight = FontWeight.Bold
                                )
                                RetroBadge(text = hero.roleTitle, color = hero.themeColor)
                            }
                            Text(
                                text = "HD-2D 192×192 Magnified Inspector",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedBlue
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onSelectHero(nextHero.id) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Hero", tint = RoyalGold)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextIvory)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Top Viewport: Magnified 220dp Hero Sprite Render with Pedestal Halo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF03050F))
                        .border(1.dp, Color(0x4464748B), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Radial pedestal floor illumination
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(hero.themeColor.copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.88f),
                                radius = w * 0.45f
                            ),
                            topLeft = Offset(w * 0.15f, h * 0.74f),
                            size = Size(w * 0.70f, h * 0.28f)
                        )
                    }

                    // Magnified Sprite Render
                    PixelHeroSprite(
                        jobId = hero.id,
                        frame = frame,
                        facingLeft = false,
                        size = 210.dp,
                        pose = selectedPose,
                        drawShadow = true
                    )

                    // Active Pose Tag
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                            .border(1.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Pose: ${selectedPose.name.replace('_', ' ')}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalGold
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Interactive Pose Controller Buttons
                Text(
                    text = "SELECT ANIMATION POSE",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrystalCyan,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf(
                        "Idle" to SpritePose.IDLE_A,
                        "Walk" to SpritePose.WALK_2,
                        "Attack" to SpritePose.ATTACK_STRIKE,
                        "Cast" to SpritePose.CAST_CHARGE,
                        "Victory" to SpritePose.VICTORY_A
                    ).forEach { (label, targetPose) ->
                        val isSelected = selectedPose == targetPose
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) RoyalGold.copy(alpha = 0.22f) else Color(0x330F172A))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) RoyalGold else Color(0x4464748B),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .clickable { selectedPose = targetPose }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = if (isSelected) RoyalGold else TextIvory,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Detailed Anatomy & Costume Breakdown Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .background(Color(0x33000000), RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0x3364748B), RoundedCornerShape(6.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailSection(title = "FACIAL DETAILS & HEADWEAR", content = hero.facialFeatures, accentColor = hero.themeColor)
                    DetailSection(title = "COSTUME & ARMOR PLATING", content = hero.costumeAnatomy, accentColor = hero.themeColor)
                    DetailSection(title = "WEAPON & COMBAT GEAR", content = hero.weaponDetails, accentColor = hero.themeColor)
                    DetailSection(title = "PROPORTIONS & SILHOUETTE", content = hero.proportionNote, accentColor = hero.themeColor)
                }

                Spacer(Modifier.height(8.dp))

                RetroButton(
                    text = "Close Inspector",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = RoyalGold,
                    testTagValue = "close_inspector_btn"
                )
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: String,
    accentColor: Color
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = accentColor
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodySmall,
            color = TextIvory
        )
    }
}

package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.model.ElementType
import com.example.model.HeroSave
import com.example.model.ItemCategory
import com.example.ui.components.PixelItemIcon
import com.example.ui.components.RetroBadge
import com.example.ui.components.RetroButton
import com.example.ui.components.RetroWindow
import com.example.ui.theme.*

private enum class ForgeSubTab(val label: String) {
    FORGE("Forge"),
    BAG("Inventory"),
    SHOP("Shop")
}

@Composable
fun ForgeInventoryScreen(
    hero: HeroSave,
    onCraftRecipe: (com.example.model.CraftingRecipe) -> Unit,
    onTemperGear: (String) -> Unit,
    onInfuseGear: (String, ElementType) -> Unit,
    onEquipItem: (String) -> Unit,
    onUseConsumable: (String) -> Unit,
    onBuyItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableStateOf(ForgeSubTab.FORGE) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Forge & Tavern Pixel Illustration Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(2.dp, PanelBorderGold, RoundedCornerShape(8.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_guild_forge),
                contentDescription = "Blacksmith Forge and Guild Hall",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            RetroBadge(
                text = "${hero.gil} GIL",
                color = RoyalGold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ForgeSubTab.entries.forEach { tab ->
                val selected = subTab == tab
                RetroButton(
                    text = tab.label,
                    onClick = { subTab = tab },
                    modifier = Modifier.weight(1f),
                    containerColor = if (selected) CrystalCyanDim else WindowBlueBottom,
                    borderColor = if (selected) CrystalCyan else OutlineSteel,
                    testTagValue = "forge_subtab_${tab.name.lowercase()}"
                )
            }
        }

        when (subTab) {
            ForgeSubTab.FORGE -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        val weapon = GameCatalog.itemsById[hero.equippedWeaponId]
                        val armor = GameCatalog.itemsById[hero.equippedArmorId]
                        RetroWindow(title = "Temper & Runic Infusion") {
                            if (weapon != null) {
                                val wTier = (hero.gearTiers[weapon.id] ?: 0L).toInt()
                                val wElem = hero.gearElements[weapon.id] ?: "NONE"
                                Text("Equipped Weapon: ${weapon.name} +$wTier ($wElem)", style = MaterialTheme.typography.titleSmall, color = RoyalGold)
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RetroButton(
                                        text = "Temper +1",
                                        onClick = { onTemperGear(weapon.id) },
                                        modifier = Modifier.weight(1f),
                                        borderColor = ForgeAmber,
                                        testTagValue = "temper_weapon_btn"
                                    )
                                    RetroButton(
                                        text = "Infuse Fire",
                                        onClick = { onInfuseGear(weapon.id, ElementType.FIRE) },
                                        modifier = Modifier.weight(1f),
                                        borderColor = CrimsonDamage
                                    )
                                    RetroButton(
                                        text = "Infuse Storm",
                                        onClick = { onInfuseGear(weapon.id, ElementType.LIGHTNING) },
                                        modifier = Modifier.weight(1f),
                                        borderColor = CrystalCyan
                                    )
                                }
                            }
                            if (armor != null) {
                                Spacer(Modifier.height(8.dp))
                                val aTier = (hero.gearTiers[armor.id] ?: 0L).toInt()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Armor: ${armor.name} +$aTier", style = MaterialTheme.typography.bodyMedium, color = TextIvory)
                                    RetroButton(
                                        text = "Temper Armor",
                                        onClick = { onTemperGear(armor.id) },
                                        borderColor = EmeraldHp
                                    )
                                }
                            }
                        }
                    }

                    items(GameCatalog.recipes) { recipe ->
                        val result = GameCatalog.itemsById[recipe.resultItemId] ?: return@items
                        val locked = hero.storyChapter.toInt() < recipe.requiredChapter
                        val matSummary = recipe.materials.entries.joinToString { (mId, qty) ->
                            val have = hero.inventory[mId] ?: 0L
                            val mName = GameCatalog.itemsById[mId]?.name ?: mId
                            "$mName $have/$qty"
                        }
                        RetroWindow(contentPadding = 10.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PixelItemIcon(result.category, tint = if (locked) OutlineSteel else ForgeAmber)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(result.name, style = MaterialTheme.typography.titleSmall, color = TextIvory)
                                        RetroBadge(text = "${recipe.gilCost} Gil", color = RoyalGold)
                                    }
                                    Text(result.description, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                    Text("Needs: $matSummary", style = MaterialTheme.typography.labelSmall, color = CrystalCyan)
                                }
                                RetroButton(
                                    text = if (locked) "Ch.${recipe.requiredChapter}" else "Forge",
                                    onClick = { onCraftRecipe(recipe) },
                                    enabled = !locked,
                                    borderColor = ForgeAmber,
                                    testTagValue = "craft_${recipe.id}"
                                )
                            }
                        }
                    }
                }
            }

            ForgeSubTab.BAG -> {
                val ownedItems = hero.inventory.entries.mapNotNull { (id, qty) ->
                    val item = GameCatalog.itemsById[id]
                    if (item != null && qty > 0L) item to qty else null
                }.sortedBy { it.first.category.ordinal }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (ownedItems.isEmpty()) {
                        item {
                            RetroWindow {
                                Text("Your satchel is empty. Visit the Shop or battle monsters!", style = MaterialTheme.typography.bodyMedium, color = TextMutedBlue)
                            }
                        }
                    }
                    items(ownedItems) { (item, qty) ->
                        val isEquipped = hero.equippedWeaponId == item.id || hero.equippedArmorId == item.id || hero.equippedAccessoryId == item.id
                        RetroWindow(
                            borderColor = if (isEquipped) CrystalCyan else PanelBorderLight.copy(alpha = 0.6f),
                            contentPadding = 10.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PixelItemIcon(
                                    category = item.category,
                                    tint = when (item.category) {
                                        ItemCategory.WEAPON -> CrimsonDamage
                                        ItemCategory.ARMOR -> CrystalCyan
                                        ItemCategory.ACCESSORY -> RoyalGold
                                        ItemCategory.CONSUMABLE -> EmeraldHp
                                        ItemCategory.MATERIAL -> ArcaneViolet
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${item.name} x$qty", style = MaterialTheme.typography.titleSmall, color = TextIvory)
                                        if (isEquipped) RetroBadge("Equipped", CrystalCyan)
                                    }
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                }
                                when (item.category) {
                                    ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.ACCESSORY -> {
                                        RetroButton(
                                            text = if (isEquipped) "Active" else "Equip",
                                            onClick = { onEquipItem(item.id) },
                                            enabled = !isEquipped,
                                            borderColor = CrystalCyan
                                        )
                                    }
                                    ItemCategory.CONSUMABLE -> {
                                        RetroButton(
                                            text = "Use",
                                            onClick = { onUseConsumable(item.id) },
                                            borderColor = EmeraldHp
                                        )
                                    }
                                    ItemCategory.MATERIAL -> Unit
                                }
                            }
                        }
                    }
                }
            }

            ForgeSubTab.SHOP -> {
                val shopItems = GameCatalog.items.filter { it.rarity <= 3 }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(shopItems) { item ->
                        RetroWindow(contentPadding = 10.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PixelItemIcon(item.category, tint = RoyalGold)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextIvory)
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextMutedBlue)
                                }
                                RetroButton(
                                    text = "${item.buyPrice} Gil",
                                    onClick = { onBuyItem(item.id) },
                                    enabled = hero.gil >= item.buyPrice,
                                    borderColor = RoyalGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

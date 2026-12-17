package com.example.data

import com.example.model.*

object GameCatalog {

    // 10 Jobs: 6 Classic FF3 Jobs + 4 Original New Jobs
    val jobs: List<JobDefinition> = listOf(
        JobDefinition(
            id = "onion_knight",
            name = "Onion Knight",
            title = "Bearer of Dawn",
            category = JobCategory.CLASSIC,
            unlockChapter = 1,
            primaryColorHex = 0xFFE53935,
            accentColorHex = 0xFFFFD54F,
            hpBonus = 20, mpBonus = 15,
            strMod = 2, agiMod = 3, vitMod = 2, intMod = 2, sprMod = 2,
            passiveName = "Hidden Potential",
            passiveDesc = "+2 to all base attributes & rapid Job XP growth.",
            signatureSkillIds = listOf("blade_flurry", "crystal_spark"),
            weaponStyle = WeaponStyle.SWORD
        ),
        JobDefinition(
            id = "warrior",
            name = "Warrior",
            title = "Vanguard Knight",
            category = JobCategory.CLASSIC,
            unlockChapter = 1,
            primaryColorHex = 0xFF1E88E5,
            accentColorHex = 0xFFE0E7FF,
            hpBonus = 55, mpBonus = 5,
            strMod = 6, agiMod = 2, vitMod = 5, intMod = 0, sprMod = 1,
            passiveName = "Iron Bastion",
            passiveDesc = "+15% Physical DEF when wielding a sword.",
            signatureSkillIds = listOf("heavy_slash", "advance_strike", "aegis_stance"),
            weaponStyle = WeaponStyle.SWORD
        ),
        JobDefinition(
            id = "monk",
            name = "Monk",
            title = "Fist of Gale",
            category = JobCategory.CLASSIC,
            unlockChapter = 1,
            primaryColorHex = 0xFFFB8C00,
            accentColorHex = 0xFFFFF3E0,
            hpBonus = 60, mpBonus = 10,
            strMod = 5, agiMod = 5, vitMod = 4, intMod = 0, sprMod = 2,
            passiveName = "Barehanded Fury",
            passiveDesc = "+20% Crit Chance & self-healing Ki.",
            signatureSkillIds = listOf("chi_strike", "chakra_mend", "hundred_fists"),
            weaponStyle = WeaponStyle.DUAL
        ),
        JobDefinition(
            id = "white_mage",
            name = "White Mage",
            title = "Crystal Cleric",
            category = JobCategory.CLASSIC,
            unlockChapter = 1,
            primaryColorHex = 0xFFF8FAFC,
            accentColorHex = 0xFFEF4444,
            hpBonus = 15, mpBonus = 45,
            strMod = 0, agiMod = 2, vitMod = 2, intMod = 3, sprMod = 7,
            passiveName = "Grace of Light",
            passiveDesc = "+25% Healing potency across all Cure spells.",
            signatureSkillIds = listOf("cure_light", "cura_wave", "radiant_ward", "holy_judgment"),
            weaponStyle = WeaponStyle.STAFF
        ),
        JobDefinition(
            id = "black_mage",
            name = "Black Mage",
            title = "Arcane Scholar",
            category = JobCategory.CLASSIC,
            unlockChapter = 1,
            primaryColorHex = 0xFF4338CA,
            accentColorHex = 0xFFFACC15,
            hpBonus = 10, mpBonus = 55,
            strMod = 0, agiMod = 2, vitMod = 1, intMod = 8, sprMod = 3,
            passiveName = "Elemental Echo",
            passiveDesc = "+20% Elemental Spell damage & weather boost.",
            signatureSkillIds = listOf("fira_burst", "blizzara_lance", "thundara_bolt", "aero_blades", "quake_crag", "dark_void", "arcane_flare"),
            weaponStyle = WeaponStyle.STAFF
        ),
        JobDefinition(
            id = "dragoon",
            name = "Dragoon",
            title = "Sky Lancer",
            category = JobCategory.CLASSIC,
            unlockChapter = 2,
            primaryColorHex = 0xFF6366F1,
            accentColorHex = 0xFF38BDF8,
            hpBonus = 45, mpBonus = 20,
            strMod = 6, agiMod = 6, vitMod = 3, intMod = 1, sprMod = 2,
            passiveName = "Aerial Mastery",
            passiveDesc = "High-flying Jump attacks pierce 35% enemy DEF.",
            signatureSkillIds = listOf("sky_jump", "dragon_crest", "gale_pierce"),
            weaponStyle = WeaponStyle.HEAVY
        ),
        JobDefinition(
            id = "chronomancer",
            name = "Chronomancer",
            title = "Keeper of Hours",
            category = JobCategory.NEW,
            unlockChapter = 2,
            primaryColorHex = 0xFF0EA5E9,
            accentColorHex = 0xFFFDE047,
            hpBonus = 25, mpBonus = 45,
            strMod = 1, agiMod = 7, vitMod = 2, intMod = 6, sprMod = 4,
            passiveName = "Temporal Flux",
            passiveDesc = "+18% Turn Speed & grants Haste openings.",
            signatureSkillIds = listOf("temporal_bolt", "haste_aura", "chrono_rewind"),
            weaponStyle = WeaponStyle.RANGED
        ),
        JobDefinition(
            id = "runesmith",
            name = "Runesmith",
            title = "Forge Battlemage",
            category = JobCategory.NEW,
            unlockChapter = 3,
            primaryColorHex = 0xFFD97706,
            accentColorHex = 0xFF3CE8FF,
            hpBonus = 50, mpBonus = 30,
            strMod = 5, agiMod = 2, vitMod = 5, intMod = 5, sprMod = 3,
            passiveName = "Runic Temper",
            passiveDesc = "Weapon enchantments add +20% hybrid ATK+MAG.",
            signatureSkillIds = listOf("ignis_rune", "shatter_strike", "aegis_ward"),
            weaponStyle = WeaponStyle.HEAVY
        ),
        JobDefinition(
            id = "starweaver",
            name = "Starweaver",
            title = "Astral Mystic",
            category = JobCategory.NEW,
            unlockChapter = 3,
            primaryColorHex = 0xFF7C3AED,
            accentColorHex = 0xFFF472B6,
            hpBonus = 20, mpBonus = 60,
            strMod = 0, agiMod = 4, vitMod = 2, intMod = 7, sprMod = 6,
            passiveName = "Celestial Resonance",
            passiveDesc = "Restores 5% MP per turn & boosts Astral spells.",
            signatureSkillIds = listOf("starlight_mend", "astral_meteor", "nebula_pulse"),
            weaponStyle = WeaponStyle.RANGED
        ),
        JobDefinition(
            id = "shadowblade",
            name = "Shadowblade",
            title = "Twilight Assassin",
            category = JobCategory.NEW,
            unlockChapter = 4,
            primaryColorHex = 0xFF334155,
            accentColorHex = 0xFFC084FC,
            hpBonus = 35, mpBonus = 25,
            strMod = 6, agiMod = 8, vitMod = 2, intMod = 3, sprMod = 1,
            passiveName = "Veil of Dusk",
            passiveDesc = "+25% Evasion & critical shadow follow-ups.",
            signatureSkillIds = listOf("shadow_fang", "twin_eclipse", "smoke_veil"),
            weaponStyle = WeaponStyle.DUAL
        )
    )

    val jobsById: Map<String, JobDefinition> = jobs.associateBy { it.id }

    val skills: List<SkillDefinition> = listOf(
        // Onion Knight
        SkillDefinition("blade_flurry", "Blade Flurry", "onion_knight", SkillCategory.JOB_ACTIVE, ElementType.NONE, SkillTarget.SINGLE_ENEMY, 4, 1.45f, description = "Two rapid twin-slash sword arcs with crisp follow-through.", weaponStyle = WeaponStyle.DUAL),
        SkillDefinition("crystal_spark", "Crystal Spark", "onion_knight", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.SINGLE_ENEMY, 6, 1.55f, isMagic = true, description = "Fires a radiant crystal lance from your blade."),
        // Warrior
        SkillDefinition("heavy_slash", "Heavy Slash", "warrior", SkillCategory.JOB_ACTIVE, ElementType.NONE, SkillTarget.SINGLE_ENEMY, 6, 1.75f, inflictsStatus = StatusKind.DEF_DOWN, statusChance = 0.55f, description = "Crushing greatsword cleave that can Sunder enemy DEF.", weaponStyle = WeaponStyle.HEAVY),
        SkillDefinition("advance_strike", "Earthshaker", "warrior", SkillCategory.JOB_ACTIVE, ElementType.EARTH, SkillTarget.ALL_ENEMIES, 12, 1.45f, description = "Sweeping tectonic shockwave shattering every foe's footing.", weaponStyle = WeaponStyle.HEAVY),
        SkillDefinition("aegis_stance", "Aegis Stance", "warrior", SkillCategory.JOB_ACTIVE, ElementType.NONE, SkillTarget.SELF, 5, 0f, appliesBuff = "SHIELD", description = "Raises guard (-45% damage taken) & fortifies frontline."),
        // Monk
        SkillDefinition("chi_strike", "Chi Wave", "monk", SkillCategory.JOB_ACTIVE, ElementType.WIND, SkillTarget.SINGLE_ENEMY, 5, 1.65f, description = "Launches a spiralling gale palm blast at range.", weaponStyle = WeaponStyle.RANGED),
        SkillDefinition("chakra_mend", "Chakra Mend", "monk", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.SELF, 7, 1.35f, isHealing = true, description = "Centers breathing to restore HP and cleanse ailments."),
        SkillDefinition("hundred_fists", "Hundred Fists", "monk", SkillCategory.JOB_ACTIVE, ElementType.NONE, SkillTarget.SINGLE_ENEMY, 14, 2.25f, inflictsStatus = StatusKind.STUN, statusChance = 0.40f, description = "Relentless dual-fist barrage ending in a shockwave.", weaponStyle = WeaponStyle.DUAL),
        // White Mage (Magic)
        SkillDefinition("cure_light", "Cure", "white_mage", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.SINGLE_ALLY, 6, 1.65f, isHealing = true, isMagic = true, description = "Mends the most wounded ally with warm celestial light."),
        SkillDefinition("cura_wave", "Cura Wave", "white_mage", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.ALL_ALLIES, 14, 1.4f, isHealing = true, isMagic = true, inflictsStatus = StatusKind.REGEN, statusChance = 0.7f, description = "Bathes the entire party in restorative Regen light."),
        SkillDefinition("radiant_ward", "Protecta", "white_mage", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.ALL_ALLIES, 10, 0f, appliesBuff = "PROTECT", isMagic = true, description = "Surrounds allies with a golden barrier (-25% dmg)."),
        SkillDefinition("holy_judgment", "Holy", "white_mage", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.SINGLE_ENEMY, 16, 2.25f, isMagic = true, description = "Calls down a blinding beam of sacred judgment."),
        // Black Mage (All 7 Elements!)
        SkillDefinition("fira_burst", "Fira", "black_mage", SkillCategory.JOB_ACTIVE, ElementType.FIRE, SkillTarget.ALL_ENEMIES, 10, 1.6f, isMagic = true, inflictsStatus = StatusKind.BURN, statusChance = 0.45f, description = "Expanding crimson flames engulf all foes (chance to Burn)."),
        SkillDefinition("blizzara_lance", "Blizzara", "black_mage", SkillCategory.JOB_ACTIVE, ElementType.ICE, SkillTarget.SINGLE_ENEMY, 9, 1.9f, isMagic = true, inflictsStatus = StatusKind.FROZEN, statusChance = 0.50f, description = "Glacial ice crystals erupt around the target (Frostbite Slow)."),
        SkillDefinition("thundara_bolt", "Thundara", "black_mage", SkillCategory.JOB_ACTIVE, ElementType.LIGHTNING, SkillTarget.ALL_ENEMIES, 12, 1.7f, isMagic = true, inflictsStatus = StatusKind.STUN, statusChance = 0.35f, description = "Branching storm thunderbolts strike the enemy formation."),
        SkillDefinition("aero_blades", "Aerora", "black_mage", SkillCategory.JOB_ACTIVE, ElementType.WIND, SkillTarget.ALL_ENEMIES, 10, 1.55f, isMagic = true, description = "Swirling emerald gale blades slice through all opponents."),
        SkillDefinition("quake_crag", "Quake", "black_mage", SkillCategory.JOB_ACTIVE, ElementType.EARTH, SkillTarget.ALL_ENEMIES, 13, 1.75f, isMagic = true, inflictsStatus = StatusKind.DEF_DOWN, statusChance = 0.40f, description = "Shatters bedrock to erupt jagged stone pillars beneath foes."),
        SkillDefinition("dark_void", "Darkra", "black_mage", SkillCategory.JOB_ACTIVE, ElementType.DARK, SkillTarget.SINGLE_ENEMY, 13, 2.0f, isMagic = true, inflictsStatus = StatusKind.POISON, statusChance = 0.60f, description = "Implodes shadow energy into a dark blast (chance to Poison)."),
        SkillDefinition("arcane_flare", "Flare", "black_mage", SkillCategory.JOB_ACTIVE, ElementType.ASTRAL, SkillTarget.SINGLE_ENEMY, 22, 2.6f, isMagic = true, description = "Cataclysmic astral detonation of pure star mana."),
        // Dragoon
        SkillDefinition("sky_jump", "Jump", "dragoon", SkillCategory.JOB_ACTIVE, ElementType.WIND, SkillTarget.SINGLE_ENEMY, 8, 1.95f, description = "Leaps off-screen skyward and crashes down with piercing force.", weaponStyle = WeaponStyle.HEAVY),
        SkillDefinition("dragon_crest", "Dragon Crest", "dragoon", SkillCategory.JOB_ACTIVE, ElementType.FIRE, SkillTarget.ALL_ENEMIES, 15, 1.65f, description = "Sweeping wyrm-flame arc across all enemies.", weaponStyle = WeaponStyle.HEAVY),
        SkillDefinition("gale_pierce", "Gale Lance", "dragoon", SkillCategory.JOB_ACTIVE, ElementType.WIND, SkillTarget.SINGLE_ENEMY, 12, 2.15f, description = "Supersonic spear thrust sending shockwaves through armor.", weaponStyle = WeaponStyle.RANGED),
        // Chronomancer
        SkillDefinition("temporal_bolt", "Temporal Bolt", "chronomancer", SkillCategory.JOB_ACTIVE, ElementType.ASTRAL, SkillTarget.SINGLE_ENEMY, 9, 1.8f, isMagic = true, description = "Fires a crackling spacetime bolt at a single enemy.", weaponStyle = WeaponStyle.RANGED),
        SkillDefinition("haste_aura", "Hastega", "chronomancer", SkillCategory.JOB_ACTIVE, ElementType.WIND, SkillTarget.ALL_ALLIES, 12, 0f, appliesBuff = "HASTE", isMagic = true, description = "Accelerates party ATB speed by +45% for 3 rounds."),
        SkillDefinition("chrono_rewind", "Chrono Rewind", "chronomancer", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.ALL_ALLIES, 16, 1.3f, isHealing = true, isMagic = true, description = "Rewinds recent wounds across all allies."),
        // Runesmith
        SkillDefinition("ignis_rune", "Ignis Runeblade", "runesmith", SkillCategory.JOB_ACTIVE, ElementType.FIRE, SkillTarget.SINGLE_ENEMY, 9, 1.85f, inflictsStatus = StatusKind.BURN, statusChance = 0.5f, description = "Blazing rune hammer strike leaving burning embers.", weaponStyle = WeaponStyle.HEAVY),
        SkillDefinition("shatter_strike", "Shatter Rune", "runesmith", SkillCategory.JOB_ACTIVE, ElementType.EARTH, SkillTarget.ALL_ENEMIES, 14, 1.6f, inflictsStatus = StatusKind.DEF_DOWN, statusChance = 0.45f, description = "Detonates earthen runes beneath all foes.", weaponStyle = WeaponStyle.HEAVY),
        SkillDefinition("aegis_ward", "Runic Aegis", "runesmith", SkillCategory.JOB_ACTIVE, ElementType.EARTH, SkillTarget.ALL_ALLIES, 11, 0f, appliesBuff = "PROTECT", isMagic = true, description = "Forges glowing rune shields around the party."),
        // Starweaver
        SkillDefinition("starlight_mend", "Starlight", "starweaver", SkillCategory.JOB_ACTIVE, ElementType.HOLY, SkillTarget.ALL_ALLIES, 12, 1.4f, isHealing = true, isMagic = true, description = "Gentle starlight restores party HP & clears stress."),
        SkillDefinition("astral_meteor", "Astral Meteor", "starweaver", SkillCategory.JOB_ACTIVE, ElementType.ASTRAL, SkillTarget.ALL_ENEMIES, 20, 2.05f, isMagic = true, description = "Summons a shower of radiant crystal meteors."),
        SkillDefinition("nebula_pulse", "Nebula Pulse", "starweaver", SkillCategory.JOB_ACTIVE, ElementType.ASTRAL, SkillTarget.SINGLE_ENEMY, 10, 1.85f, isMagic = true, description = "Focused starbeam streaking from a cosmic glyph.", weaponStyle = WeaponStyle.RANGED),
        // Shadowblade
        SkillDefinition("shadow_fang", "Shadow Fang", "shadowblade", SkillCategory.JOB_ACTIVE, ElementType.DARK, SkillTarget.SINGLE_ENEMY, 8, 2.0f, inflictsStatus = StatusKind.POISON, statusChance = 0.65f, description = "Vicious dark-infused twin slash (chance to Poison).", weaponStyle = WeaponStyle.DUAL),
        SkillDefinition("twin_eclipse", "Twin Eclipse", "shadowblade", SkillCategory.JOB_ACTIVE, ElementType.DARK, SkillTarget.ALL_ENEMIES, 15, 1.65f, inflictsStatus = StatusKind.BLIND, statusChance = 0.50f, description = "Criss-crossing shadow dash blinding all enemies.", weaponStyle = WeaponStyle.DUAL),
        SkillDefinition("smoke_veil", "Smoke Veil", "shadowblade", SkillCategory.JOB_ACTIVE, ElementType.WIND, SkillTarget.SELF, 6, 0f, appliesBuff = "HASTE", description = "Cloaks in mist for rapid ATB speed & focus."),
        // Universal Passive Mastery Nodes
        SkillDefinition("p_crystal_heart", "Crystal Heart", null, SkillCategory.PASSIVE_MASTERY, ElementType.NONE, SkillTarget.SELF, 0, 0.15f, description = "+12% Max HP per rank."),
        SkillDefinition("p_mana_well", "Mana Well", null, SkillCategory.PASSIVE_MASTERY, ElementType.NONE, SkillTarget.SELF, 0, 0.15f, description = "+15% Max MP & lower spell cost per rank."),
        SkillDefinition("p_stormcaller", "Weather Attunement", null, SkillCategory.PASSIVE_MASTERY, ElementType.NONE, SkillTarget.SELF, 0, 0.2f, description = "+15% bonus damage when weather aligns with element."),
        SkillDefinition("p_master_crafter", "Forge Savant", null, SkillCategory.PASSIVE_MASTERY, ElementType.NONE, SkillTarget.SELF, 0, 0.15f, description = "+10% effectiveness from equipped weapons & armor."),
        SkillDefinition("p_battle_focus", "Battle Focus", null, SkillCategory.PASSIVE_MASTERY, ElementType.NONE, SkillTarget.SELF, 0, 0.12f, description = "+10% Critical Hit Chance & Strike Damage.")
    )

    val skillsById: Map<String, SkillDefinition> = skills.associateBy { it.id }

    fun skillsForJob(jobId: String, hero: HeroSave, isPlayerHero: Boolean): List<SkillDefinition> {
        return if (isPlayerHero) {
            hero.equippedSkillIds.mapNotNull { skillsById[it] }
                .ifEmpty { jobsById[jobId]?.signatureSkillIds?.mapNotNull { skillsById[it] } ?: emptyList() }
        } else {
            jobsById[jobId]?.signatureSkillIds?.mapNotNull { skillsById[it] } ?: emptyList()
        }
    }

    // Classic Elemental Summon Trio
    val summons: List<SummonDefinition> = listOf(
        SummonDefinition(
            id = "ifrit",
            name = "Ifrit",
            title = "Sovereign of Hellfire",
            element = ElementType.FIRE,
            mpCost = 26,
            powerMultiplier = 2.65f,
            statusInflicted = StatusKind.BURN,
            statusChance = 0.85f,
            primaryColorHex = 0xFFEF4444,
            accentColorHex = 0xFFFACC15,
            description = "Erupts from molten fissures to scorch all enemies with Hellfire."
        ),
        SummonDefinition(
            id = "shiva",
            name = "Shiva",
            title = "Empress of Frost",
            element = ElementType.ICE,
            mpCost = 26,
            powerMultiplier = 2.55f,
            statusInflicted = StatusKind.FROZEN,
            statusChance = 0.90f,
            primaryColorHex = 0xFF38BDF8,
            accentColorHex = 0xFFE0F2FE,
            description = "Descends in an aurora blizzard to shatter foes with Diamond Dust."
        ),
        SummonDefinition(
            id = "bahamut",
            name = "Bahamut",
            title = "Dragon King of Stars",
            element = ElementType.ASTRAL,
            mpCost = 38,
            powerMultiplier = 3.35f,
            statusInflicted = StatusKind.DEF_DOWN,
            statusChance = 0.85f,
            primaryColorHex = 0xFF6366F1,
            accentColorHex = 0xFFE879F9,
            description = "Blots out the sky and unleashes defense-piercing Megaflare."
        )
    )

    // Character / Job-Specific Limit Breaks
    val limitBreaksByJob: Map<String, LimitBreakDefinition> = mapOf(
        "onion_knight" to LimitBreakDefinition("onion_knight", "Crystal Omnislash", ElementType.HOLY, SkillTarget.SINGLE_ENEMY, 3.6f, 5, description = "Five blinding cross-dimensional sword slashes in rapid succession."),
        "warrior" to LimitBreakDefinition("warrior", "Aegis Cataclysm", ElementType.EARTH, SkillTarget.ALL_ENEMIES, 2.9f, 3, statusApplied = StatusKind.PROTECT, description = "Three titanic tectonic cleaves that rally the party with Protect."),
        "monk" to LimitBreakDefinition("monk", "Phantom Hundred-Fist", ElementType.WIND, SkillTarget.SINGLE_ENEMY, 3.7f, 6, statusApplied = StatusKind.ATK_UP, description = "Six supersonic gale strikes unleashing surging Bravery."),
        "white_mage" to LimitBreakDefinition("white_mage", "Seraphic Revival", ElementType.HOLY, SkillTarget.ALL_ALLIES, 2.8f, 1, isHealing = true, statusApplied = StatusKind.REGEN, description = "Restores full team vitality, cleanses ailments, and grants Regen."),
        "black_mage" to LimitBreakDefinition("black_mage", "Meteor Apocalypse", ElementType.FIRE, SkillTarget.ALL_ENEMIES, 3.2f, 4, statusApplied = StatusKind.BURN, description = "Calls blazing meteors and elemental lightning across the field."),
        "dragoon" to LimitBreakDefinition("dragoon", "Dragonfall Dive", ElementType.WIND, SkillTarget.ALL_ENEMIES, 3.2f, 3, description = "Soars into the clouds and impacts with armor-piercing shockwaves."),
        "chronomancer" to LimitBreakDefinition("chronomancer", "Chrono Stasis", ElementType.ASTRAL, SkillTarget.ALL_ENEMIES, 2.8f, 3, statusApplied = StatusKind.STUN, description = "Shatters hourglasses to Shock foes and accelerate allies."),
        "runesmith" to LimitBreakDefinition("runesmith", "Vulcan Annihilation", ElementType.FIRE, SkillTarget.ALL_ENEMIES, 3.0f, 3, statusApplied = StatusKind.DEF_DOWN, description = "Slams an ancient colossal forge hammer, sundering enemy armor."),
        "starweaver" to LimitBreakDefinition("starweaver", "Astral Supernova", ElementType.HOLY, SkillTarget.ALL_ENEMIES, 3.1f, 4, statusApplied = StatusKind.REGEN, description = "Collapses a miniature star onto enemies while blessing allies."),
        "shadowblade" to LimitBreakDefinition("shadowblade", "Umbral Guillotine", ElementType.DARK, SkillTarget.SINGLE_ENEMY, 3.8f, 4, statusApplied = StatusKind.POISON, description = "Four shadow-stepping dual katana executions with lethal venom.")
    )

    val items: List<ItemDefinition> = listOf(
        // Weapons
        ItemDefinition("bronze_sword", "Bronze Sword", ItemCategory.WEAPON, "Reliable novice blade forged in Ur.", atkBonus = 8, buyPrice = 80, rarity = 1, weaponStyle = WeaponStyle.SWORD),
        ItemDefinition("mythril_blade", "Mythril Blade", ItemCategory.WEAPON, "Gleaming blue-silver sword of the Wind Shrine.", atkBonus = 18, spdBonus = 2, buyPrice = 320, rarity = 2, weaponStyle = WeaponStyle.SWORD),
        ItemDefinition("ember_claymore", "Ember Claymore", ItemCategory.WEAPON, "Volcanic greatsword humming with fire runes.", atkBonus = 28, magBonus = 6, buyPrice = 640, rarity = 3, weaponStyle = WeaponStyle.HEAVY),
        ItemDefinition("sky_halberd", "Skyrender Halberd", ItemCategory.WEAPON, "Dragoon polearm light as a falcon feather.", atkBonus = 34, spdBonus = 6, buyPrice = 850, rarity = 3, weaponStyle = WeaponStyle.HEAVY),
        ItemDefinition("astral_staff", "Astral Staff", ItemCategory.WEAPON, "Crystal-tipped rod amplifying arcane & holy arts.", atkBonus = 10, magBonus = 28, buyPrice = 580, rarity = 3, weaponStyle = WeaponStyle.STAFF),
        ItemDefinition("ultima_edge", "Crystal Ultima Edge", ItemCategory.WEAPON, "Legendary blade tempered with four crystal essences.", atkBonus = 52, magBonus = 24, spdBonus = 6, buyPrice = 2400, rarity = 4, weaponStyle = WeaponStyle.SWORD),
        // Armor
        ItemDefinition("traveler_tunic", "Traveler Tunic", ItemCategory.ARMOR, "Sturdy stitched cloak for long road marches.", defBonus = 6, buyPrice = 70, rarity = 1),
        ItemDefinition("knight_plate", "Mythril Plate", ItemCategory.ARMOR, "Light yet resilient royal knight armor.", defBonus = 16, buyPrice = 340, rarity = 2),
        ItemDefinition("sage_robe", "Starweave Robe", ItemCategory.ARMOR, "Enchanted vestments woven with astral silk.", defBonus = 12, magBonus = 16, buyPrice = 520, rarity = 3),
        ItemDefinition("dragon_mail", "Dragonscale Mail", ItemCategory.ARMOR, "Refracts fire and storm strikes effortlessly.", defBonus = 28, spdBonus = 3, buyPrice = 1100, rarity = 3),
        ItemDefinition("aegis_vestments", "Crystal Aegis Armor", ItemCategory.ARMOR, "Masterwork armor blessed by the Four Crystals.", defBonus = 42, magBonus = 18, buyPrice = 2200, rarity = 4),
        // Accessories
        ItemDefinition("wind_charm", "Wind Charm", ItemCategory.ACCESSORY, "Carved emerald feather that quickens footsteps.", spdBonus = 4, defBonus = 2, buyPrice = 120, rarity = 1),
        ItemDefinition("ruby_ring", "Ember Signet", ItemCategory.ACCESSORY, "Raises strike power with inner flame.", atkBonus = 8, magBonus = 6, buyPrice = 420, rarity = 2),
        ItemDefinition("crystal_crown", "Crystal Crown", ItemCategory.ACCESSORY, "Balanced relic boosting attack, defense, and spirit.", atkBonus = 12, defBonus = 12, magBonus = 14, spdBonus = 5, buyPrice = 1500, rarity = 4),
        // Consumables
        ItemDefinition("potion", "Hi-Potion", ItemCategory.CONSUMABLE, "Restores 140 HP to a party member.", hpRestore = 140, buyPrice = 45, rarity = 1),
        ItemDefinition("mega_potion", "X-Potion", ItemCategory.CONSUMABLE, "Restores 360 HP in emergencies.", hpRestore = 360, buyPrice = 140, rarity = 2),
        ItemDefinition("ether", "Crystal Ether", ItemCategory.CONSUMABLE, "Restores 50 MP to an ally.", mpRestore = 50, buyPrice = 75, rarity = 1),
        ItemDefinition("crystal_remedy", "Crystal Remedy", ItemCategory.CONSUMABLE, "Cleanses Poison, Burn, Frost, Blind & restores 75 HP.", hpRestore = 75, cleanse = true, buyPrice = 65, rarity = 1),
        ItemDefinition("phoenix_feather", "Phoenix Plume", ItemCategory.CONSUMABLE, "Revives a fallen hero with 60% HP.", hpRestore = 180, revive = true, buyPrice = 220, rarity = 3),
        // Crafting Materials
        ItemDefinition("iron_ore", "Iron Ore", ItemCategory.MATERIAL, "Common ore mined near Kazus.", buyPrice = 25, rarity = 1),
        ItemDefinition("crystal_shard", "Crystal Shard", ItemCategory.MATERIAL, "Resonant blue shard dropped by crystal foes.", buyPrice = 60, rarity = 2),
        ItemDefinition("ember_core", "Ember Core", ItemCategory.MATERIAL, "Glowing magma stone from molten caverns.", buyPrice = 95, rarity = 2),
        ItemDefinition("storm_feather", "Storm Plume", ItemCategory.MATERIAL, "Crackling pinion from sky harpies.", buyPrice = 110, rarity = 3),
        ItemDefinition("astral_dust", "Astral Dust", ItemCategory.MATERIAL, "Luminous stardust from the Floating Spire.", buyPrice = 160, rarity = 3),
        ItemDefinition("crown_orb", "Sovereign Orb", ItemCategory.MATERIAL, "Rare boss relic used for legendary forging.", buyPrice = 450, rarity = 4)
    )

    val itemsById: Map<String, ItemDefinition> = items.associateBy { it.id }

    val recipes: List<CraftingRecipe> = listOf(
        CraftingRecipe("r_mythril_blade", "mythril_blade", 1, 120, mapOf("iron_ore" to 3, "crystal_shard" to 2), ItemCategory.WEAPON),
        CraftingRecipe("r_knight_plate", "knight_plate", 1, 140, mapOf("iron_ore" to 4, "crystal_shard" to 1), ItemCategory.ARMOR),
        CraftingRecipe("r_ruby_ring", "ruby_ring", 1, 150, mapOf("crystal_shard" to 2, "ember_core" to 1), ItemCategory.ACCESSORY),
        CraftingRecipe("r_potion", "potion", 1, 20, mapOf("crystal_shard" to 1), ItemCategory.CONSUMABLE),
        CraftingRecipe("r_ember_claymore", "ember_claymore", 2, 260, mapOf("iron_ore" to 3, "ember_core" to 3), ItemCategory.WEAPON),
        CraftingRecipe("r_astral_staff", "astral_staff", 2, 240, mapOf("crystal_shard" to 3, "astral_dust" to 2), ItemCategory.WEAPON),
        CraftingRecipe("r_sage_robe", "sage_robe", 2, 220, mapOf("crystal_shard" to 2, "astral_dust" to 2), ItemCategory.ARMOR),
        CraftingRecipe("r_sky_halberd", "sky_halberd", 2, 340, mapOf("iron_ore" to 3, "storm_feather" to 3), ItemCategory.WEAPON),
        CraftingRecipe("r_dragon_mail", "dragon_mail", 3, 450, mapOf("ember_core" to 2, "storm_feather" to 3, "crystal_shard" to 2), ItemCategory.ARMOR),
        CraftingRecipe("r_crystal_crown", "crystal_crown", 3, 600, mapOf("astral_dust" to 3, "crown_orb" to 1), ItemCategory.ACCESSORY),
        CraftingRecipe("r_ultima_edge", "ultima_edge", 4, 900, mapOf("ember_core" to 2, "storm_feather" to 2, "astral_dust" to 3, "crown_orb" to 2), ItemCategory.WEAPON),
        CraftingRecipe("r_aegis_vestments", "aegis_vestments", 4, 850, mapOf("iron_ore" to 4, "astral_dust" to 3, "crown_orb" to 2), ItemCategory.ARMOR)
    )

    val enemies: List<EnemyTemplate> = listOf(
        EnemyTemplate(
            id = "goblin_scout", name = "Goblin Scout", zoneLevel = 1, maxHp = 95, atk = 16, def = 6, mag = 6, agi = 11,
            weakness = ElementType.FIRE, xpReward = 45, gilReward = 55, dropItemIds = listOf("iron_ore", "potion"),
            isBoss = false, spriteColorHex = 0xFF65A30D, resistances = setOf(ElementType.EARTH), weaponStyle = WeaponStyle.SWORD
        ),
        EnemyTemplate(
            id = "crystal_slime", name = "Crystal Slime", zoneLevel = 1, maxHp = 105, atk = 14, def = 10, mag = 14, agi = 9,
            weakness = ElementType.LIGHTNING, xpReward = 52, gilReward = 65, dropItemIds = listOf("crystal_shard", "ether"),
            isBoss = false, spriteColorHex = 0xFF38BDF8, resistances = setOf(ElementType.ICE), weaponStyle = WeaponStyle.RANGED
        ),
        EnemyTemplate(
            id = "sand_stalker", name = "Dune Stalker", zoneLevel = 2, maxHp = 175, atk = 25, def = 12, mag = 10, agi = 16,
            weakness = ElementType.ICE, xpReward = 88, gilReward = 95, dropItemIds = listOf("iron_ore", "ember_core"),
            isBoss = false, spriteColorHex = 0xFFF59E0B, resistances = setOf(ElementType.FIRE, ElementType.EARTH), weaponStyle = WeaponStyle.DUAL
        ),
        EnemyTemplate(
            id = "storm_harpy", name = "Storm Harpy", zoneLevel = 3, maxHp = 240, atk = 32, def = 14, mag = 24, agi = 22,
            weakness = ElementType.EARTH, xpReward = 130, gilReward = 135, dropItemIds = listOf("storm_feather", "crystal_shard"),
            isBoss = false, spriteColorHex = 0xFF818CF8, resistances = setOf(ElementType.WIND), weaponStyle = WeaponStyle.RANGED
        ),
        EnemyTemplate(
            id = "frost_wraith", name = "Frost Wraith", zoneLevel = 4, maxHp = 320, atk = 34, def = 18, mag = 36, agi = 20,
            weakness = ElementType.FIRE, xpReward = 175, gilReward = 180, dropItemIds = listOf("astral_dust", "ether"),
            isBoss = false, spriteColorHex = 0xFF67E8F9, resistances = setOf(ElementType.ICE, ElementType.DARK), weaponStyle = WeaponStyle.STAFF
        ),
        EnemyTemplate(
            id = "iron_golem", name = "Runic Golem", zoneLevel = 4, maxHp = 395, atk = 44, def = 28, mag = 12, agi = 12,
            weakness = ElementType.LIGHTNING, xpReward = 210, gilReward = 220, dropItemIds = listOf("iron_ore", "ember_core", "astral_dust"),
            isBoss = false, spriteColorHex = 0xFF94A3B8, resistances = setOf(ElementType.NONE, ElementType.FIRE), weaponStyle = WeaponStyle.HEAVY
        ),
        // Multi-Phase Story & Co-Op Raid Bosses
        EnemyTemplate(
            id = "djinn_gales", name = "Djinn of Gales", zoneLevel = 2, maxHp = 520, atk = 30, def = 14, mag = 26, agi = 18,
            weakness = ElementType.EARTH, xpReward = 260, gilReward = 350, dropItemIds = listOf("crystal_shard", "storm_feather", "crown_orb"),
            isBoss = true, spriteColorHex = 0xFF22D3EE, resistances = setOf(ElementType.WIND), weaponStyle = WeaponStyle.RANGED,
            phase2Name = "Tempest Djinn Awakened", phase2SkillName = "Tornado Maelstrom", phase2ColorHex = 0xFF38BDF8
        ),
        EnemyTemplate(
            id = "djinn_embers", name = "Djinn of Embers", zoneLevel = 4, maxHp = 780, atk = 42, def = 20, mag = 38, agi = 20,
            weakness = ElementType.ICE, xpReward = 420, gilReward = 520, dropItemIds = listOf("ember_core", "crown_orb", "mega_potion"),
            isBoss = true, spriteColorHex = 0xFFEF4444, resistances = setOf(ElementType.FIRE), weaponStyle = WeaponStyle.HEAVY,
            phase2Name = "Inferno Sovereign", phase2SkillName = "Molten Apocalypse", phase2ColorHex = 0xFFDC2626
        ),
        EnemyTemplate(
            id = "abyssal_kraken", name = "Abyssal Kraken", zoneLevel = 6, maxHp = 1060, atk = 50, def = 24, mag = 44, agi = 22,
            weakness = ElementType.LIGHTNING, xpReward = 600, gilReward = 740, dropItemIds = listOf("storm_feather", "astral_dust", "crown_orb"),
            isBoss = true, spriteColorHex = 0xFF3B82F6, resistances = setOf(ElementType.ICE), weaponStyle = WeaponStyle.DUAL,
            phase2Name = "Abyssal Dread-Lord", phase2SkillName = "Tidal Vortex", phase2ColorHex = 0xFF1D4ED8
        ),
        EnemyTemplate(
            id = "iron_colossus", name = "Crystal Colossus", zoneLevel = 8, maxHp = 1420, atk = 62, def = 34, mag = 35, agi = 19,
            weakness = ElementType.ASTRAL, xpReward = 850, gilReward = 980, dropItemIds = listOf("astral_dust", "crown_orb", "phoenix_feather"),
            isBoss = true, spriteColorHex = 0xFFA855F7, resistances = setOf(ElementType.EARTH, ElementType.FIRE), weaponStyle = WeaponStyle.HEAVY,
            phase2Name = "Overdrive Sentinel", phase2SkillName = "Giga Reactor Beam", phase2ColorHex = 0xFFC026D3
        ),
        EnemyTemplate(
            id = "xande_echo", name = "Xande's Echo", zoneLevel = 10, maxHp = 1980, atk = 72, def = 36, mag = 68, agi = 26,
            weakness = ElementType.HOLY, xpReward = 1400, gilReward = 1600, dropItemIds = listOf("crown_orb", "astral_dust", "phoenix_feather"),
            isBoss = true, spriteColorHex = 0xFFE11D48, resistances = setOf(ElementType.DARK, ElementType.ASTRAL), weaponStyle = WeaponStyle.STAFF,
            phase2Name = "Void Emperor Xande", phase2SkillName = "Meteor Cataclysm", phase2ColorHex = 0xFF9333EA
        )
    )

    val enemiesById: Map<String, EnemyTemplate> = enemies.associateBy { it.id }

    val chapters: List<StoryChapter> = listOf(
        StoryChapter(
            chapter = 1,
            title = "Whisper of the Wind Crystal",
            crystalName = "Wind Crystal",
            regionName = "Ur Grasslands & Wind Shrine",
            synopsis = "A tremor fractures the Altar of Dawn. Seek the Wind Crystal Shrine in the northwest hills and quell the rogue Djinn of Gales.",
            dialogueLines = listOf(
                "Elder Topapa" to "The Wind Crystal grows dim, child of dawn. Monsters roam where calm breezes once sang.",
                "Hero" to "My companions and I will restore the Wind Shrine—no storm will stop us!",
                "Wind Crystal" to "Take my blessing: the ancient jobs of Warrior, Monk, and Mage awaken within you."
            ),
            bossId = "djinn_gales",
            unlockedJobIds = listOf("onion_knight", "warrior", "monk", "white_mage", "black_mage"),
            shrineX = 4, shrineY = 3
        ),
        StoryChapter(
            chapter = 2,
            title = "Embers Beneath the Forge",
            crystalName = "Fire Crystal",
            regionName = "Kazus & Molten Cavern",
            synopsis = "The smiths of Kazus cannot tame the volcanic rift. Claim the Fire Crystal's blessing to unlock the Dragoon and Chronomancer jobs.",
            dialogueLines = listOf(
                "Master Cid" to "The Molten Cavern's heat turned wild overnight! My anvil trembles!",
                "Chronos Spirit" to "Time fractures near the Fire Crystal. Master the hours and soar like a Dragoon."
            ),
            bossId = "djinn_embers",
            unlockedJobIds = listOf("dragoon", "chronomancer"),
            shrineX = 18, shrineY = 4
        ),
        StoryChapter(
            chapter = 3,
            title = "Tides of the Sunken Temple",
            crystalName = "Water Crystal",
            regionName = "Port Saron & Coral Sanctuary",
            synopsis = "Tempests block the southern sea bridge. Defeat the Abyssal Kraken to awaken the Runesmith and Starweaver jobs.",
            dialogueLines = listOf(
                "Aria of Saron" to "The Water Crystal sleeps beneath the coral arches, guarded by an ancient sea terror.",
                "Starweaver Echo" to "When water mirrors the night sky, Runesmiths and Starweavers answer the call."
            ),
            bossId = "abyssal_kraken",
            unlockedJobIds = listOf("runesmith", "starweaver"),
            shrineX = 19, shrineY = 14
        ),
        StoryChapter(
            chapter = 4,
            title = "Echoes of the Ancient Earth",
            crystalName = "Earth Crystal",
            regionName = "Northern Peaks & Crystal Spire",
            synopsis = "Ascend the frozen spire where the Earth Crystal slumbers, and unlock the stealthy Shadowblade job.",
            dialogueLines = listOf(
                "Guardian" to "Only heroes who temper steel and spirit may face the Crystal Colossus.",
                "Earth Crystal" to "Step from twilight shadows—become the Shadowblade."
            ),
            bossId = "iron_colossus",
            unlockedJobIds = listOf("shadowblade"),
            shrineX = 12, shrineY = 2
        ),
        StoryChapter(
            chapter = 5,
            title = "The Shattered Veil",
            crystalName = "Heart of Light",
            regionName = "Twilight Citadel",
            synopsis = "With all four Crystals shining once more, confront Xande's Echo at the Twilight Citadel to seal the Veil forever.",
            dialogueLines = listOf(
                "Xande's Echo" to "Time, flame, tide, and stone—all fade to silence! Let us test the light you carry!",
                "Four Crystals" to "Stand united—solo or with allies across the realm—and bring dawn back to the world!"
            ),
            bossId = "xande_echo",
            unlockedJobIds = emptyList(),
            shrineX = 12, shrineY = 8
        )
    )

    val quests: List<QuestDefinition> = listOf(
        QuestDefinition("q_ur_goblins", "Scouts at the Gate", "Elder Topapa", "Defeat 3 Goblin Scouts or Crystal Slimes on the plains.", QuestType.SLAY_MONSTERS, "any", 3, 1, 120, 150, 2, 2, "potion"),
        QuestDefinition("q_first_forge", "First Tempered Steel", "Master Cid", "Craft any weapon or armor at the Blacksmith Forge.", QuestType.CRAFT_GEAR, "any", 1, 1, 100, 180, 2, 1, "crystal_shard"),
        QuestDefinition("q_rising_hero", "Path of Discipline", "Guildmaster", "Reach Hero Level 3 to prove your readiness.", QuestType.REACH_LEVEL, "level", 3, 1, 160, 220, 3, 2, "ember_core"),
        QuestDefinition("q_wind_shrine", "Awaken the Wind", "Wind Crystal", "Clear Story Chapter 1 by defeating Djinn of Gales.", QuestType.CLEAR_CHAPTER, "1", 1, 1, 250, 300, 3, 3, "storm_feather"),
        QuestDefinition("q_storm_hunt", "Skyborne Threat", "Captain Alus", "Defeat 4 monsters across the desert or storm ridges.", QuestType.SLAY_MONSTERS, "any", 4, 2, 280, 350, 3, 2, "astral_dust"),
        QuestDefinition("q_fire_shrine", "Heart of Magma", "Master Cid", "Clear Story Chapter 2 by defeating Djinn of Embers.", QuestType.CLEAR_CHAPTER, "2", 1, 2, 420, 500, 4, 3, "crown_orb"),
        QuestDefinition("q_master_smith", "Artisan of Runes", "Master Cid", "Forge 3 pieces of gear or accessories.", QuestType.CRAFT_GEAR, "any", 3, 2, 360, 450, 3, 3, "mega_potion"),
        QuestDefinition("q_water_shrine", "Calm the Tides", "Aria of Saron", "Clear Story Chapter 3 by defeating Abyssal Kraken.", QuestType.CLEAR_CHAPTER, "3", 1, 3, 600, 700, 4, 4, "phoenix_feather")
    )

    val questsById: Map<String, QuestDefinition> = quests.associateBy { it.id }

    private val mapRows = listOf(
        "WWWWWWWWWWWWWWWWWWWWWWWW",
        "WNNNNNMMMMCCCCMMMMNNNNNW",
        "WNFFNNMM..C..C..MMNNFFNW",
        "WN..C..F........F....FFW",
        "W..FFF....MMMM....C..SSW",
        "W..F.T....M..M...FFFSSSW",
        "W....GG...M..M....SSSSSW",
        "W...GGGG..M..M..B..SSSSW",
        "W..FF..GG..MM..BWWWWWW.W",
        "W..F.T..GGGGGGGWWWWWWW.W",
        "W..FF...GGGG..B..GG....W",
        "W......FFFF...B..GGFF..W",
        "W..WW..FF.....GGGG.F...W",
        "W.WWWW.....T..GG..FFF..W",
        "W.WWWW...GGGG..C...D...W",
        "W..WW....GGGG......D...W",
        "W.......SSSSSS.........W",
        "WWWWWWWWWWWWWWWWWWWWWWWW"
    )

    const val MAP_WIDTH = 24
    const val MAP_HEIGHT = 18

    fun tileAt(x: Int, y: Int): TileType {
        if (x !in 0 until MAP_WIDTH || y !in 0 until MAP_HEIGHT) return TileType.WATER
        return when (mapRows[y][x]) {
            'F' -> TileType.FOREST
            'M' -> TileType.MOUNTAIN
            'W' -> TileType.WATER
            'S' -> TileType.SAND
            'N' -> TileType.SNOW
            'T' -> TileType.TOWN
            'C' -> TileType.SHRINE
            'D' -> TileType.DUNGEON
            'B' -> TileType.BRIDGE
            else -> TileType.GRASS
        }
    }

    fun isWalkable(x: Int, y: Int): Boolean {
        val tile = tileAt(x, y)
        return tile != TileType.WATER && tile != TileType.MOUNTAIN
    }

    val worldPois: List<WorldPoi> = listOf(
        WorldPoi("Village of Ur", 5, 9, TileType.TOWN, "Cozy starter town with an Inn & Guild Board.", 1, isInn = true),
        WorldPoi("Wind Shrine", 4, 3, TileType.SHRINE, "Chapter 1 Crystal Shrine — Djinn of Gales.", 1, bossId = "djinn_gales"),
        WorldPoi("Kazus Forge Town", 5, 5, TileType.TOWN, "Home of Master Cid's legendary Blacksmith Forge.", 1, isInn = true, isForge = true),
        WorldPoi("Molten Cavern", 18, 4, TileType.SHRINE, "Chapter 2 Fire Shrine — Djinn of Embers.", 2, bossId = "djinn_embers"),
        WorldPoi("Port Saron", 11, 13, TileType.TOWN, "Harbor city linking the southern coral reefs.", 2, isInn = true, isForge = true),
        WorldPoi("Coral Sanctuary", 19, 14, TileType.SHRINE, "Chapter 3 Water Shrine — Abyssal Kraken.", 3, bossId = "abyssal_kraken"),
        WorldPoi("Crystal Spire", 12, 2, TileType.SHRINE, "Chapter 4 Earth Shrine — Crystal Colossus.", 4, bossId = "iron_colossus"),
        WorldPoi("Twilight Citadel", 19, 15, TileType.DUNGEON, "Chapter 5 Final Citadel — Xande's Echo.", 5, bossId = "xande_echo")
    )

    fun poiAt(x: Int, y: Int): WorldPoi? = worldPois.firstOrNull { it.x == x && it.y == y }

    data class ComputedStats(
        val maxHp: Int,
        val maxMp: Int,
        val atk: Int,
        val def: Int,
        val mag: Int,
        val spd: Int,
        val critChance: Float
    )

    fun computeStats(hero: HeroSave): ComputedStats {
        val job = jobsById[hero.jobId] ?: jobs.first()
        val jobLv = (hero.jobLevels[hero.jobId] ?: 1L).toInt()
        val weapon = itemsById[hero.equippedWeaponId]
        val armor = itemsById[hero.equippedArmorId]
        val acc = itemsById[hero.equippedAccessoryId]

        val weaponTier = (hero.gearTiers[hero.equippedWeaponId] ?: 0L).toInt()
        val armorTier = (hero.gearTiers[hero.equippedArmorId] ?: 0L).toInt()

        val crafterRank = (hero.skillRanks["p_master_crafter"] ?: 0L).toInt()
        val gearMult = 1f + crafterRank * 0.10f
        val hpPassiveRank = (hero.skillRanks["p_crystal_heart"] ?: 0L).toInt()
        val mpPassiveRank = (hero.skillRanks["p_mana_well"] ?: 0L).toInt()
        val focusRank = (hero.skillRanks["p_battle_focus"] ?: 0L).toInt()

        val rawHp = 95 + (hero.level.toInt() * 18) + (hero.vitStat.toInt() * 6) + job.hpBonus + (jobLv * 6)
        val rawMp = 24 + (hero.level.toInt() * 4) + (hero.sprStat.toInt() * 2) + job.mpBonus + (jobLv * 2)

        val gearAtk = ((weapon?.atkBonus ?: 0) + weaponTier * 5 + (acc?.atkBonus ?: 0)) * gearMult
        val gearDef = ((armor?.defBonus ?: 0) + armorTier * 4 + (acc?.defBonus ?: 0)) * gearMult
        val gearMag = ((weapon?.magBonus ?: 0) + (armor?.magBonus ?: 0) + (acc?.magBonus ?: 0) + weaponTier * 3) * gearMult
        val gearSpd = (weapon?.spdBonus ?: 0) + (armor?.spdBonus ?: 0) + (acc?.spdBonus ?: 0)

        val atk = (hero.strStat.toInt() * 2 + job.strMod * 2 + gearAtk.toInt() + hero.level.toInt() * 2)
        val def = (hero.vitStat.toInt() * 2 + job.vitMod * 2 + gearDef.toInt() + hero.level.toInt())
        val mag = (hero.intStat.toInt() * 2 + job.intMod * 2 + gearMag.toInt() + hero.level.toInt() * 2)
        val spd = (hero.agiStat.toInt() + job.agiMod + gearSpd + hero.level.toInt())

        val crit = (0.08f + hero.agiStat * 0.003f + focusRank * 0.06f + if (job.id == "monk") 0.10f else 0f).coerceAtMost(0.65f)

        return ComputedStats(
            maxHp = (rawHp * (1f + hpPassiveRank * 0.12f)).toInt(),
            maxMp = (rawMp * (1f + mpPassiveRank * 0.15f)).toInt(),
            atk = atk,
            def = def,
            mag = mag,
            spd = spd,
            critChance = crit
        )
    }

    fun xpForNextLevel(level: Int): Long = (level * level * 45L) + 60L

    fun randomEnemyForTile(tile: TileType, heroLevel: Int): EnemyTemplate {
        val pool = when (tile) {
            TileType.SAND -> listOf("sand_stalker", "goblin_scout")
            TileType.SNOW -> listOf("frost_wraith", "iron_golem")
            TileType.FOREST -> listOf("goblin_scout", "crystal_slime", "storm_harpy")
            TileType.DUNGEON, TileType.SHRINE -> listOf("storm_harpy", "iron_golem", "frost_wraith")
            else -> if (heroLevel >= 4) listOf("crystal_slime", "sand_stalker", "storm_harpy") else listOf("goblin_scout", "crystal_slime")
        }
        val chosenId = pool.random()
        return enemiesById[chosenId] ?: enemies.first()
    }
}

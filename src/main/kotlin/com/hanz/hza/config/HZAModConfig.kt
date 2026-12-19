package com.hanz.hza.config

import net.minecraftforge.common.ForgeConfigSpec

object HZAModConfig {
    val BUILDER: ForgeConfigSpec.Builder = ForgeConfigSpec.Builder()
    val SPEC: ForgeConfigSpec





    val enableDaySpawning: ForgeConfigSpec.BooleanValue
    val requireOpenSkyForOverworldSpawns: ForgeConfigSpec.BooleanValue
    val daySpawnInterval: ForgeConfigSpec.IntValue
    val daySpawnChance: ForgeConfigSpec.DoubleValue
    val baseZombiesPerSpawn: ForgeConfigSpec.IntValue
    val spawnRange: ForgeConfigSpec.IntValue
    val minSpawnDistance: ForgeConfigSpec.IntValue
    val maxBlockLightForSpawning: ForgeConfigSpec.IntValue
    val maxZombiesPerPlayer: ForgeConfigSpec.IntValue
    val requireHiddenSpawns: ForgeConfigSpec.BooleanValue
    val hiddenSpawnMinDistance: ForgeConfigSpec.IntValue

    val phase2StartDay: ForgeConfigSpec.IntValue
    val zombiesAddedPerDay: ForgeConfigSpec.IntValue
    val maxAdditionalZombies: ForgeConfigSpec.IntValue
    val populationGrowthPerDay: ForgeConfigSpec.IntValue
    val maxPopulationGrowth: ForgeConfigSpec.IntValue
    val speedBoostPerDay: ForgeConfigSpec.DoubleValue
    val damageBoostPerDay: ForgeConfigSpec.DoubleValue
    val healthBoostPerDay: ForgeConfigSpec.DoubleValue
    val evolvedZombieWeapons: ForgeConfigSpec.ConfigValue<List<out String>>

    val bloodMoonIntervalDays: ForgeConfigSpec.IntValue
    val bloodMoonSpeedMultiplier: ForgeConfigSpec.DoubleValue
    val bloodMoonDamageMultiplier: ForgeConfigSpec.DoubleValue
    val bloodMoonHealthMultiplier: ForgeConfigSpec.DoubleValue
    val announceBloodMoons: ForgeConfigSpec.BooleanValue
    val bloodMoonAnnounceAsTitle: ForgeConfigSpec.BooleanValue
    val hordeAnnounceAsTitle: ForgeConfigSpec.BooleanValue
    val eventSoundVolume: ForgeConfigSpec.DoubleValue
    val bloodMoonVisualIntensity: ForgeConfigSpec.DoubleValue

    val announceNewDay: ForgeConfigSpec.BooleanValue
    val daySubtitleLines: ForgeConfigSpec.ConfigValue<List<out String>>
    val dayTitleColor: ForgeConfigSpec.ConfigValue<String>
    val daySubtitleColor: ForgeConfigSpec.ConfigValue<String>

    val enableArchetypeEquipment: ForgeConfigSpec.BooleanValue
    val archetypeDropChance: ForgeConfigSpec.DoubleValue
    val archetypeDebugLogging: ForgeConfigSpec.BooleanValue

    val zombieGrowthStartDay: ForgeConfigSpec.IntValue
    val zombieDisplayName: ForgeConfigSpec.ConfigValue<String>
    val suppressModZombieSpawns: ForgeConfigSpec.BooleanValue
    val suppressedEntityIds: ForgeConfigSpec.ConfigValue<List<out String>>

    val enableFoodScent: ForgeConfigSpec.BooleanValue
    val scentRadius: ForgeConfigSpec.IntValue
    val scentScanInterval: ForgeConfigSpec.IntValue
    val scentLingerTicks: ForgeConfigSpec.IntValue
    val scentWalkSpeed: ForgeConfigSpec.DoubleValue
    val enableThiefMode: ForgeConfigSpec.BooleanValue
    val thiefRummageTicks: ForgeConfigSpec.IntValue
    val thiefBreakFurnace: ForgeConfigSpec.BooleanValue

    val enableFovVision: ForgeConfigSpec.BooleanValue
    val zombieFovDegrees: ForgeConfigSpec.IntValue
    val fovSeeRange: ForgeConfigSpec.IntValue
    val farFovDegrees: ForgeConfigSpec.IntValue
    val fovSneakRangeMultiplier: ForgeConfigSpec.DoubleValue
    val fovMemoryTicks: ForgeConfigSpec.IntValue
    val fovCloseRange: ForgeConfigSpec.DoubleValue
    val seeThroughBlocks: ForgeConfigSpec.ConfigValue<List<out String>>

    val enableAlertPropagation: ForgeConfigSpec.BooleanValue
    val alertRadius: ForgeConfigSpec.DoubleValue
    val nightLoseSightTicks: ForgeConfigSpec.IntValue

    val enableHearing: ForgeConfigSpec.BooleanValue
    val noiseHearRadius: ForgeConfigSpec.IntValue
    val noiseWalkSpeed: ForgeConfigSpec.DoubleValue
    val noiseLingerTicks: ForgeConfigSpec.IntValue
    val noiseDecayPerSecond: ForgeConfigSpec.DoubleValue
    val enableNoiseMeter: ForgeConfigSpec.BooleanValue
    val noiseMeterPosition: ForgeConfigSpec.ConfigValue<String>
    val noiseMeterStyle: ForgeConfigSpec.ConfigValue<String>
    val noiseMeterTheme: ForgeConfigSpec.ConfigValue<String>
    val noiseMeterScale: ForgeConfigSpec.DoubleValue
    val noiseMeterSensitivity: ForgeConfigSpec.DoubleValue
    val noiseMeterShowValue: ForgeConfigSpec.BooleanValue
    val noiseMeterAlwaysVisible: ForgeConfigSpec.BooleanValue
    val jumpNoiseWeight: ForgeConfigSpec.DoubleValue
    val noiseWarnings: ForgeConfigSpec.ConfigValue<List<out String>>
    val loudItemIds: ForgeConfigSpec.ConfigValue<List<out String>>
    val loudItemWeight: ForgeConfigSpec.DoubleValue

    val enableLastKnownPosition: ForgeConfigSpec.BooleanValue
    val lkpMemoryTicks: ForgeConfigSpec.IntValue
    val lkpWalkSpeed: ForgeConfigSpec.DoubleValue
    val lkpSearchTicks: ForgeConfigSpec.IntValue
    val lkpSearchRadius: ForgeConfigSpec.IntValue

    val enableNoiseWarnings: ForgeConfigSpec.BooleanValue
    val enableHordeAttraction: ForgeConfigSpec.BooleanValue
    val hordeNoiseThreshold: ForgeConfigSpec.DoubleValue
    val hordeHearRadius: ForgeConfigSpec.IntValue
    val hordeRelayRadius: ForgeConfigSpec.IntValue
    val hordeMaxHops: ForgeConfigSpec.IntValue
    val hordeLingerTicks: ForgeConfigSpec.IntValue

    val thiefRaidContainers: ForgeConfigSpec.BooleanValue
    val thiefEatFood: ForgeConfigSpec.BooleanValue
    val thiefEatIntervalTicks: ForgeConfigSpec.IntValue
    val thiefEatHeal: ForgeConfigSpec.DoubleValue
    val thiefEatMaxBites: ForgeConfigSpec.IntValue
    val thiefFoodEffects: ForgeConfigSpec.BooleanValue
    val thiefEatDroppedFood: ForgeConfigSpec.BooleanValue

    val enableMigration: ForgeConfigSpec.BooleanValue
    val migrationCheckInterval: ForgeConfigSpec.IntValue
    val migrationPopulationThreshold: ForgeConfigSpec.IntValue
    val migrationBaseChance: ForgeConfigSpec.DoubleValue
    val migrationDistance: ForgeConfigSpec.IntValue
    val migrationGroupRadius: ForgeConfigSpec.IntValue
    val migrationMaxGroupSize: ForgeConfigSpec.IntValue
    val migrationDurationTicks: ForgeConfigSpec.IntValue
    val migrationWalkSpeed: ForgeConfigSpec.DoubleValue

    val enableObstacleHandling: ForgeConfigSpec.BooleanValue
    val obstacleBreakBlocks: ForgeConfigSpec.ConfigValue<List<out String>>
    val obstacleBreakTicks: ForgeConfigSpec.IntValue
    val obstacleStuckTicks: ForgeConfigSpec.IntValue
    val obstacleSearchRadius: ForgeConfigSpec.IntValue
    val obstacleMaxAttempts: ForgeConfigSpec.IntValue

    val enableLightInvestigation: ForgeConfigSpec.BooleanValue
    val lightOnlyAtNight: ForgeConfigSpec.BooleanValue
    val lightScanInterval: ForgeConfigSpec.IntValue
    val lightRadius: ForgeConfigSpec.IntValue
    val lightMinLevel: ForgeConfigSpec.IntValue
    val lightLingerTicks: ForgeConfigSpec.IntValue
    val lightBlocks: ForgeConfigSpec.ConfigValue<List<out String>>
    val lightStareTicks: ForgeConfigSpec.IntValue
    val lightBoredomTicks: ForgeConfigSpec.IntValue
    val lightRevisitTicks: ForgeConfigSpec.IntValue
    val lightWalkSpeed: ForgeConfigSpec.DoubleValue

    val enableVariants: ForgeConfigSpec.BooleanValue
    val variantTankChance: ForgeConfigSpec.DoubleValue
    val variantRunnerChance: ForgeConfigSpec.DoubleValue
    val variantAngryChance: ForgeConfigSpec.DoubleValue
    val tankSpeedMultiplier: ForgeConfigSpec.DoubleValue
    val tankHealthBonus: ForgeConfigSpec.DoubleValue
    val tankDamageMultiplier: ForgeConfigSpec.DoubleValue
    val tankKnockbackResistance: ForgeConfigSpec.DoubleValue
    val runnerSpeedMultiplier: ForgeConfigSpec.DoubleValue
    val enableAngryZombies: ForgeConfigSpec.BooleanValue
    val angerNoiseThreshold: ForgeConfigSpec.DoubleValue
    val angerRadius: ForgeConfigSpec.IntValue
    val angerNoisesToEnrage: ForgeConfigSpec.IntValue
    val angerSpeedBoost: ForgeConfigSpec.DoubleValue
    val angerDamageBoost: ForgeConfigSpec.DoubleValue

    val enableWeatherEffects: ForgeConfigSpec.BooleanValue
    val rainNoiseMuffle: ForgeConfigSpec.DoubleValue
    val rainVisionMultiplier: ForgeConfigSpec.DoubleValue
    val enableNightBlindness: ForgeConfigSpec.BooleanValue
    val nightLightThreshold: ForgeConfigSpec.IntValue
    val heldLightCounts: ForgeConfigSpec.BooleanValue
    val thunderNoiseWeight: ForgeConfigSpec.DoubleValue

    val survivorSkins: ForgeConfigSpec.ConfigValue<List<out String>>
    val enableZombieClothing: ForgeConfigSpec.BooleanValue
    val enableSurvivorClothing: ForgeConfigSpec.BooleanValue
    val clothingOverwriteArchetypes: ForgeConfigSpec.BooleanValue
    val zombieClothingChance: ForgeConfigSpec.DoubleValue
    val zombieMaskChance: ForgeConfigSpec.DoubleValue
    val enableSurvivorGroups: ForgeConfigSpec.BooleanValue
    val survivorGroupChance: ForgeConfigSpec.DoubleValue
    val survivorGroupRadius: ForgeConfigSpec.IntValue
    val survivorGroupMax: ForgeConfigSpec.IntValue
    val survivorGroupAggro: ForgeConfigSpec.BooleanValue
    val survivorBanditChance: ForgeConfigSpec.DoubleValue
    val enableBanditRaiding: ForgeConfigSpec.BooleanValue
    val banditRaidCooldown: ForgeConfigSpec.IntValue
    val enableSurvivorConversion: ForgeConfigSpec.BooleanValue
    val survivorConvertDelay: ForgeConfigSpec.IntValue
    val enableSurvivorRecruitment: ForgeConfigSpec.BooleanValue
    val survivorRecruitChance: ForgeConfigSpec.DoubleValue
    val enableSurvivorTreeChopping: ForgeConfigSpec.BooleanValue
    val enableSurvivorCaveHiding: ForgeConfigSpec.BooleanValue
    val enableSurvivorMutualRecruitment: ForgeConfigSpec.BooleanValue
    val survivorSoloChance: ForgeConfigSpec.DoubleValue
    val enableSurvivorSpawning: ForgeConfigSpec.BooleanValue
    val survivorSpawnInterval: ForgeConfigSpec.IntValue
    val survivorSpawnChance: ForgeConfigSpec.DoubleValue
    val survivorMaxPerPlayer: ForgeConfigSpec.IntValue
    val survivorPurgeDistance: ForgeConfigSpec.IntValue
    val enableSurvivorGuns: ForgeConfigSpec.BooleanValue
    val survivorGunChance: ForgeConfigSpec.DoubleValue
    val survivorGunFireInterval: ForgeConfigSpec.IntValue
    val survivorLootFoods: ForgeConfigSpec.ConfigValue<List<out String>>
    val survivorLootMisc: ForgeConfigSpec.ConfigValue<List<out String>>
    val survivorLootTools: ForgeConfigSpec.ConfigValue<List<out String>>
    val campGuardRadius: ForgeConfigSpec.IntValue

    val enableSurvivorBreaking: ForgeConfigSpec.BooleanValue
    val survivorBreakStuckTicks: ForgeConfigSpec.IntValue
    val survivorBreakTicks: ForgeConfigSpec.IntValue
    val enableSurvivorBarricade: ForgeConfigSpec.BooleanValue
    val survivorBarricadeCooldown: ForgeConfigSpec.IntValue
    val enableSurvivorSenses: ForgeConfigSpec.BooleanValue
    val survivorSightRange: ForgeConfigSpec.DoubleValue
    val survivorFovDegrees: ForgeConfigSpec.IntValue
    val survivorSenseInterval: ForgeConfigSpec.IntValue
    val survivorMemoryTicks: ForgeConfigSpec.IntValue
    val enableSurvivorHearing: ForgeConfigSpec.BooleanValue
    val survivorHearRadius: ForgeConfigSpec.IntValue
    val survivorInvestigateLinger: ForgeConfigSpec.IntValue
    val enableSurvivorSleep: ForgeConfigSpec.BooleanValue
    val survivorBedSearchRadius: ForgeConfigSpec.IntValue
    val survivorWakeRadius: ForgeConfigSpec.DoubleValue
    val enableSurvivorHunting: ForgeConfigSpec.BooleanValue
    val survivorHuntRadius: ForgeConfigSpec.IntValue
    val survivorHuntCooldown: ForgeConfigSpec.IntValue
    val enableSurvivorFishing: ForgeConfigSpec.BooleanValue
    val survivorFishRadius: ForgeConfigSpec.IntValue
    val survivorFishCatchTicks: ForgeConfigSpec.IntValue
    val enableBanditPickpocket: ForgeConfigSpec.BooleanValue
    val banditPickpocketChance: ForgeConfigSpec.DoubleValue
    val survivorTargetLockTicks: ForgeConfigSpec.IntValue

    val smartAiMode: ForgeConfigSpec.BooleanValue
    val enableLadderClimbing: ForgeConfigSpec.BooleanValue
    val ladderSlipChance: ForgeConfigSpec.DoubleValue
    val enableStairRouting: ForgeConfigSpec.BooleanValue
    val stairRouteMaxDistance: ForgeConfigSpec.IntValue
    val stairRouteMaxNodes: ForgeConfigSpec.IntValue
    val enablePiling: ForgeConfigSpec.BooleanValue
    val pileBoost: ForgeConfigSpec.DoubleValue
    val smartWeakPointRadius: ForgeConfigSpec.IntValue


    init {

        BUILDER.push("Spawning")
        enableDaySpawning = BUILDER.define("enableDaySpawning", true)
        requireOpenSkyForOverworldSpawns = BUILDER.define("requireOpenSkyForOverworldSpawns", true)
        daySpawnInterval = BUILDER.defineInRange("daySpawnInterval", 400, 20, 72000)
        daySpawnChance = BUILDER.defineInRange("daySpawnChance", 0.5, 0.0, 1.0)
        baseZombiesPerSpawn = BUILDER.comment("Base amount of zombies to spawn on Day 1.").defineInRange("baseZombiesPerSpawn", 1, 1, 50)
        spawnRange = BUILDER.defineInRange("spawnRange", 40, 16, 128)
        minSpawnDistance = BUILDER.defineInRange("minSpawnDistance", 12, 8, 64)
        maxBlockLightForSpawning = BUILDER.defineInRange("maxBlockLightForSpawning", 0, -1, 15)
        maxZombiesPerPlayer = BUILDER.comment("Base population cap: maximum zombies allowed in a 64-block radius around a player before custom spawning stops. Grows per day via populationGrowthPerDay.").defineInRange("maxZombiesPerPlayer", 12, 0, 500)
        requireHiddenSpawns = BUILDER.comment("Zombies only spawn where the player cannot see them: outside the player's view (behind or beside) or behind objects such as trees, hills and buildings. Also stops spawns on top of player-built roofs.").define("requireHiddenSpawns", true)
        hiddenSpawnMinDistance = BUILDER.comment("Minimum distance in blocks for a hidden spawn. If spawnRange is smaller than this, spawnRange is used.").defineInRange("hiddenSpawnMinDistance", 22, 8, 64)
        BUILDER.pop()

        BUILDER.push("Evolving Zombies")
        phase2StartDay = BUILDER.comment("Day number when Phase 2 evolution starts.").defineInRange("phase2StartDay", 7, 1, 10000)
        zombiesAddedPerDay = BUILDER.defineInRange("zombiesAddedPerDay", 1, 0, 20)
        maxAdditionalZombies = BUILDER.defineInRange("maxAdditionalZombies", 50, 0, 200)
        zombieGrowthStartDay = BUILDER.comment("Day number from which the per-day extra zombie growth begins. Day 1 = first day.").defineInRange("zombieGrowthStartDay", 2, 1, 10000)
        populationGrowthPerDay = BUILDER.comment("Extra population cap gained per growth day, on top of maxZombiesPerPlayer. Shares zombieGrowthStartDay. This is what makes the horde ceiling grow over time.").defineInRange("populationGrowthPerDay", 3, 0, 50)
        maxPopulationGrowth = BUILDER.comment("Hard ceiling on the extra population cap, so the horde does not grow without bound and lag the game.").defineInRange("maxPopulationGrowth", 150, 0, 500)
        speedBoostPerDay = BUILDER.defineInRange("speedBoostPerDay", 0.02, 0.0, 1.0)
        damageBoostPerDay = BUILDER.defineInRange("damageBoostPerDay", 0.1, 0.0, 5.0)
        healthBoostPerDay = BUILDER.defineInRange("healthBoostPerDay", 2.0, 0.0, 50.0)
        evolvedZombieWeapons = BUILDER.comment("Item IDs that evolved zombies can hold, for example \"sa_combat:fire_axe\".", "IDs from mods that are not installed are skipped safely. Empty list means bare hands.").defineList("evolvedZombieWeapons", listOf<String>(), { entry -> entry is String })
        BUILDER.pop()

        BUILDER.push("Blood Moon")
        bloodMoonIntervalDays = BUILDER.defineInRange("bloodMoonIntervalDays", 7, 1, 100)
        bloodMoonSpeedMultiplier = BUILDER.defineInRange("bloodMoonSpeedMultiplier", 0.5, 0.0, 5.0)
        bloodMoonDamageMultiplier = BUILDER.defineInRange("bloodMoonDamageMultiplier", 0.5, 0.0, 5.0)
        bloodMoonHealthMultiplier = BUILDER.defineInRange("bloodMoonHealthMultiplier", 0.5, 0.0, 5.0)
        announceBloodMoons = BUILDER.comment("Master switch for blood moon announcements.").define("announceBloodMoons", true)
        bloodMoonAnnounceAsTitle = BUILDER.comment("If true, blood moon announcements use the big screen title. If false (default), they use red chat messages.").define("bloodMoonAnnounceAsTitle", false)
        hordeAnnounceAsTitle = BUILDER.comment("If true, horde announcements also show the big screen title. If false (default), they only use a red chat message.").define("hordeAnnounceAsTitle", false)
        eventSoundVolume = BUILDER.comment("Volume of the howl played when a horde starts or a blood moon rises. 0 turns it off.").defineInRange("eventSoundVolume", 0.8, 0.0, 1.0)
        bloodMoonVisualIntensity = BUILDER.comment("Client-side strength of the blood moon fog and screen tint.").defineInRange("bloodMoonVisualIntensity", 1.0, 0.0, 1.0)
        BUILDER.pop()

        BUILDER.push("Day Announcements")
        announceNewDay = BUILDER.comment("If true, shows a Day title with a random subtitle each morning.").define("announceNewDay", true)
        dayTitleColor = BUILDER.comment("Color of the Day title.", "Presets: black, dark_blue, dark_green, dark_aqua, dark_red, dark_purple, gold, gray, dark_gray, blue, green, aqua, red, light_purple, yellow, white.", "Not in the presets? Use a hex code like \"#FF8C00\".").define("dayTitleColor", "white")
        daySubtitleColor = BUILDER.comment("Color of the subtitle under the Day title. Same presets and hex support as dayTitleColor.").define("daySubtitleColor", "#FFA500")
        daySubtitleLines = BUILDER.comment("Subtitle lines picked at random under the Day title. Add or edit freely.").defineList("daySubtitleLines", listOf(
                "You survived another day.",
                "The horde grows stronger.",
                "Dawn breaks over the dead.",
                "Another sunrise. Another chance.",
                "They never stop walking."), { entry -> entry is String })
        BUILDER.pop()

        BUILDER.push("Variants")
        zombieDisplayName = BUILDER.comment("Display name given to infected zombies, shown in death messages. Empty = no custom name.").define("zombieDisplayName", "Walker")
        BUILDER.pop()

        BUILDER.push("Mod Zombie Suppression")
        suppressModZombieSpawns = BUILDER.comment("If true, natural spawns of entity types matching suppressedEntityIds are cancelled. Spawn eggs and commands still work.").define("suppressModZombieSpawns", true)
        suppressedEntityIds = BUILDER.comment("Entity type ids, or prefixes ending in *, that must not spawn naturally.", "Empty by default. Add ids here only if another mod spawns its own zombie mobs you want HZA to replace.").defineList("suppressedEntityIds", listOf<String>(), { entry -> entry is String })
        BUILDER.pop()

        BUILDER.push("Clothing")

        BUILDER.push("Archetypes")
        enableArchetypeEquipment = BUILDER.comment("Master switch for the occupation archetype equipment system. Loadouts live in config/hza_archetypes.json.").define("enableArchetypeEquipment", true)
        archetypeDropChance = BUILDER.comment("Drop chance for equipment placed by the archetype system.").defineInRange("archetypeDropChance", 0.35, 0.0, 1.0)
        archetypeDebugLogging = BUILDER.comment("Logs every archetype roll and any item ids missing from the registry.").define("enableArchetypeDebugLogging", false)
        BUILDER.pop()

        BUILDER.push("Zombie Outfits")
        enableZombieClothing = BUILDER.comment("Dress some zombies in Faz Roleplay Clothes, mixed with Survivors Arsenal gear when installed.").define("enableZombieClothing", true)
        zombieClothingChance = BUILDER.comment("Chance a spawning zombie gets a civilian outfit.").defineInRange("zombieClothingChance", 0.35, 0.0, 1.0)
        zombieMaskChance = BUILDER.comment("Chance a zombie with no helmet gets a mask instead.").defineInRange("zombieMaskChance", 0.15, 0.0, 1.0)
        clothingOverwriteArchetypes = BUILDER.comment("If false, civilian clothing only fills slots the archetype kit left empty, so occupation gear is preserved. True = civilian outfits replace archetype gear.").define("clothingOverwriteArchetypes", false)
        BUILDER.pop()

        BUILDER.push("Survivor Appearance")
        enableSurvivorClothing = BUILDER.comment("Dress survivors in Faz Roleplay Clothes. Off = plain leather fallback and everyone counts as a civilian role.").define("enableSurvivorClothing", true)
        survivorSkins = BUILDER.comment("Optional skin override list, paths under assets/hza/textures/entity/survivor/ without .png.", "Leave EMPTY to automatically use every skin found in that folder, including resource packs.").defineList("survivorSkins", listOf<String>(), { entry -> entry is String })
        BUILDER.pop()

        BUILDER.pop()
        
        BUILDER.push("Survivors")
        enableSurvivorGroups = BUILDER.comment("Survivors near each other form persistent groups. Attack one and the whole group retaliates.").define("enableSurvivorGroups", true)
        survivorGroupChance = BUILDER.comment("Chance per second that an ungrouped survivor recruits nearby survivors.").defineInRange("survivorGroupChance", 0.15, 0.0, 1.0)
        survivorGroupRadius = BUILDER.comment("How far a survivor looks for others to group with.").defineInRange("survivorGroupRadius", 12, 4, 32)
        survivorGroupMax = BUILDER.comment("Maximum members in one group.").defineInRange("survivorGroupMax", 5, 2, 16)
        survivorGroupAggro = BUILDER.comment("Attacking one group member makes every member target you.").define("survivorGroupAggro", true)
        survivorBanditChance = BUILDER.comment("Chance a survivor becomes a bandit regardless of outfit. Bandit outfits always count.").defineInRange("survivorBanditChance", 0.12, 0.0, 1.0)
        enableBanditRaiding = BUILDER.comment("Bandits raid nearby containers and pick up loose items, storing them in their stash. Kill them to get it back.").define("enableBanditRaiding", true)
        banditRaidCooldown = BUILDER.comment("Ticks between a bandit's raid/pickup scans. 80 = 4 seconds.").defineInRange("banditRaidCooldown", 80, 20, 400)
        enableSurvivorConversion = BUILDER.comment("Downed survivors rise as zombies after a delay, keeping their worn clothes and weapon.").define("enableSurvivorConversion", true)
        survivorConvertDelay = BUILDER.comment("Ticks a downed survivor stays before rising. 200 = 10 seconds.").defineInRange("survivorConvertDelay", 200, 20, 6000)
        enableSurvivorRecruitment = BUILDER.comment("Right-click a living non-bandit survivor to attempt recruitment. They follow and fight for you on success.").define("enableSurvivorRecruitment", true)
        survivorRecruitChance = BUILDER.comment("Chance a survivor agrees to join you. 0.5 = 50/50.").defineInRange("survivorRecruitChance", 0.5, 0.0, 1.0)
        enableSurvivorTreeChopping = BUILDER.comment("Idle survivors chop nearby trees and stash the wood.").define("enableSurvivorTreeChopping", true)
        enableSurvivorCaveHiding = BUILDER.comment("Survivors seek dark enclosed spots (caves, overhangs) and hide there.").define("enableSurvivorCaveHiding", true)
        enableSurvivorMutualRecruitment = BUILDER.comment("Ungrouped survivors walk over to existing groups and join them.").define("enableSurvivorMutualRecruitment", true)
        survivorSoloChance = BUILDER.comment("Chance a survivor is a loner who never joins groups.").defineInRange("survivorSoloChance", 0.25, 0.0, 1.0)
        enableSurvivorSpawning = BUILDER.comment("Spawn survivors near players over time, up to a per-player cap.").define("enableSurvivorSpawning", true)
        survivorSpawnInterval = BUILDER.comment("Ticks between spawn attempts per player. 200 = 10 seconds.").defineInRange("survivorSpawnInterval", 200, 40, 6000)
        survivorSpawnChance = BUILDER.comment("Chance a spawn attempt succeeds.").defineInRange("survivorSpawnChance", 0.3, 0.0, 1.0)
        survivorMaxPerPlayer = BUILDER.comment("Maximum survivors within 48 blocks of a player.").defineInRange("survivorMaxPerPlayer", 6, 1, 32)
        survivorPurgeDistance = BUILDER.comment("Wild survivors farther than this from every player are removed. Recruited and downed survivors are exempt.").defineInRange("survivorPurgeDistance", 96, 32, 256)
        enableSurvivorGuns = BUILDER.comment("Survivors carry and fire TACZ guns when TACZ is installed. Falls back to melee when absent.").define("enableSurvivorGuns", true)
        survivorGunChance = BUILDER.comment("Chance a survivor carries a TACZ gun instead of a melee weapon.").defineInRange("survivorGunChance", 0.35, 0.0, 1.0)
        survivorGunFireInterval = BUILDER.comment("Ticks between shot requests. TACZ still applies its own fire rate and cooldowns.").defineInRange("survivorGunFireInterval", 12, 2, 200)
        survivorLootFoods = BUILDER.comment("Food ids survivors carry in random amounts.").defineList("survivorLootFoods", listOf(
                "minecraft:bread", "minecraft:cooked_beef", "minecraft:apple", "minecraft:carrot",
                "minecraft:baked_potato", "minecraft:cookie", "minecraft:melon_slice"), { entry -> entry is String })
        survivorLootMisc = BUILDER.comment("Misc loot ids survivors carry.").defineList("survivorLootMisc", listOf(
                "minecraft:torch", "minecraft:coal", "minecraft:string", "minecraft:leather",
                "minecraft:iron_nugget", "minecraft:gold_nugget", "minecraft:flint", "minecraft:paper",
                "minecraft:glass_bottle", "minecraft:bowl"), { entry -> entry is String })
        survivorLootTools = BUILDER.comment("Backup melee tools survivors stash, used automatically when their gun runs dry.").defineList("survivorLootTools", listOf(
                "minecraft:stone_sword", "minecraft:iron_sword", "minecraft:stone_axe",
                "minecraft:iron_axe", "minecraft:wooden_sword"), { entry -> entry is String })
        campGuardRadius = BUILDER.comment("How far a survivor guarding a home may roam from it before heading back.").defineInRange("campGuardRadius", 16, 4, 64)
        BUILDER.pop()
        
        BUILDER.push("Survivor Intelligence")
        enableSurvivorBreaking = BUILDER.comment("Survivors break through blocks when walled in while chasing or fleeing.").define("enableSurvivorBreaking", true)
        survivorBreakStuckTicks = BUILDER.comment("Ticks without progress before a survivor starts breaking. 20 = 1 second.").defineInRange("survivorBreakStuckTicks", 20, 5, 200)
        survivorBreakTicks = BUILDER.comment("Ticks to break one block. Lower = faster survivors.").defineInRange("survivorBreakTicks", 40, 5, 400)
        enableSurvivorBarricade = BUILDER.comment("Survivors place blocks behind them to slow pursuers. Needs blocks in their stash.").define("enableSurvivorBarricade", true)
        survivorBarricadeCooldown = BUILDER.comment("Ticks between barricade placements.").defineInRange("survivorBarricadeCooldown", 60, 10, 600)
        enableSurvivorSenses = BUILDER.comment("Survivors use a forward view cone and line of sight to spot threats.").define("enableSurvivorSenses", true)
        survivorSightRange = BUILDER.comment("How far a survivor can spot a threat.").defineInRange("survivorSightRange", 24.0, 4.0, 64.0)
        survivorFovDegrees = BUILDER.comment("Total view cone width. 120 = 60 degrees either side of facing.").defineInRange("survivorFovDegrees", 120, 30, 360)
        survivorSenseInterval = BUILDER.comment("Ticks between vision scans. Higher = cheaper.").defineInRange("survivorSenseInterval", 10, 2, 100)
        survivorMemoryTicks = BUILDER.comment("How long a survivor remembers where it last saw a threat.").defineInRange("survivorMemoryTicks", 200, 20, 1200)
        enableSurvivorHearing = BUILDER.comment("Survivors investigate the same noise pings zombies hear.").define("enableSurvivorHearing", true)
        survivorHearRadius = BUILDER.comment("How far a survivor notices a noise ping.").defineInRange("survivorHearRadius", 24, 4, 64)
        survivorInvestigateLinger = BUILDER.comment("Ticks a survivor searches a spot before giving up.").defineInRange("survivorInvestigateLinger", 60, 10, 400)
        enableSurvivorSleep = BUILDER.comment("Survivors sleep in nearby beds at night and wake on daylight or danger.").define("enableSurvivorSleep", true)
        survivorBedSearchRadius = BUILDER.comment("How far a survivor looks for a bed.").defineInRange("survivorBedSearchRadius", 8, 2, 24)
        survivorWakeRadius = BUILDER.comment("A zombie this close wakes a sleeping survivor.").defineInRange("survivorWakeRadius", 8.0, 2.0, 32.0)
        survivorTargetLockTicks = BUILDER.comment("Ticks a survivor commits to its current target before it may switch. Stops gun carriers twitching between threats.").defineInRange("survivorTargetLockTicks", 60, 0, 400)
        
        BUILDER.push("Ambience")
        enableSurvivorHunting = BUILDER.comment("Idle non-bandit survivors hunt animals for food and collect the drops.").define("enableSurvivorHunting", true)
        survivorHuntRadius = BUILDER.comment("How far a survivor looks for animals to hunt.").defineInRange("survivorHuntRadius", 12, 4, 32)
        survivorHuntCooldown = BUILDER.comment("Ticks between hunts.").defineInRange("survivorHuntCooldown", 200, 40, 1200)
        enableSurvivorFishing = BUILDER.comment("Survivors fish at water edges, catch fish over time, and bolt when zombies approach.").define("enableSurvivorFishing", true)
        survivorFishRadius = BUILDER.comment("How far a survivor looks for water to fish at.").defineInRange("survivorFishRadius", 8, 2, 24)
        survivorFishCatchTicks = BUILDER.comment("Ticks between fish catches while fishing.").defineInRange("survivorFishCatchTicks", 200, 40, 1200)
        enableBanditPickpocket = BUILDER.comment("Bandits steal an item from the player when they land a melee hit.").define("enableBanditPickpocket", true)
        banditPickpocketChance = BUILDER.comment("Chance per bandit hit to steal an item.").defineInRange("banditPickpocketChance", 0.25, 0.0, 1.0)
        BUILDER.pop()
        
        BUILDER.pop()
        
        

        BUILDER.push("Zombie Intelligence")
        smartAiMode = BUILDER.comment("Master switch for advanced AI: ladder climbing, gap finding, weak point hunting, piling.", "Adds CPU load, mostly while zombies are stuck. Disable on low end devices if big hordes lag.").define("smartAiMode", true)

        BUILDER.push("Smell and Thieves")
        enableFoodScent = BUILDER.comment("Zombies smell food in containers and campfires and walk toward it while they have no target.").define("enableFoodScent", true)
        scentRadius = BUILDER.comment("How far a zombie can smell food. Keep at or below 64 (the purge radius).").defineInRange("scentRadius", 32, 8, 64)
        scentScanInterval = BUILDER.comment("Ticks between scent scans around players. 60 = every 3 seconds.").defineInRange("scentScanInterval", 60, 20, 200)
        scentLingerTicks = BUILDER.comment("How long a smell lingers after the food or nearby player is gone. 600 = 30 seconds.").defineInRange("scentLingerTicks", 600, 0, 12000)
        scentWalkSpeed = BUILDER.comment("Speed multiplier while following a smell. 1.0 = normal walking speed.").defineInRange("scentWalkSpeed", 1.0, 0.1, 1.5)
        enableThiefMode = BUILDER.comment("Zombies that reach food steal it into their hands and scatter the rest.").define("enableThiefMode", true)
        thiefRummageTicks = BUILDER.comment("Ticks a zombie must stand next to food before stealing. 60 = 3 seconds.").defineInRange("thiefRummageTicks", 60, 10, 400)
        thiefBreakFurnace = BUILDER.comment("Also break the container after robbing it. Only when mobGriefing is on.").define("thiefBreakFurnace", false)
        thiefRaidContainers = BUILDER.comment("Also steal from any container: chests, barrels, shulkers, hoppers, modded inventories.").define("thiefRaidContainers", true)
        thiefEatFood = BUILDER.comment("Thieves eat stolen food on the spot. Killing them mid-meal drops what is left.").define("thiefEatFood", true)
        thiefEatIntervalTicks = BUILDER.comment("Ticks between each bite. 20 = 1 second.").defineInRange("thiefEatIntervalTicks", 20, 5, 400)
        thiefEatHeal = BUILDER.comment("Health restored per bite. 0 = no healing.").defineInRange("thiefEatHeal", 2.0, 0.0, 20.0)
        thiefEatMaxBites = BUILDER.comment("Maximum items eaten per visit before wandering off.").defineInRange("thiefEatMaxBites", 6, 1, 64)
        thiefFoodEffects = BUILDER.comment("Apply the food's own mob effects when eaten. Rotten food can poison them.").define("thiefFoodEffects", true)
        thiefEatDroppedFood = BUILDER.comment("Zombies also smell and pick up edible items dropped on the ground.").define("thiefEatDroppedFood", true)
        BUILDER.pop()

        BUILDER.push("Hearing and Noise")
        enableHearing = BUILDER.comment("Zombies hear player footsteps and loud actions and investigate them. Sneaking is silent.").define("enableHearing", true)
        noiseHearRadius = BUILDER.comment("How far a zombie can hear a noise. Keep at or below 64.").defineInRange("noiseHearRadius", 24, 8, 64)
        noiseWalkSpeed = BUILDER.comment("Speed multiplier while investigating a noise. 1.0 = normal walking speed.").defineInRange("noiseWalkSpeed", 1.0, 0.1, 1.5)
        noiseLingerTicks = BUILDER.comment("How long a noise stays investigable. 100 = 5 seconds.").defineInRange("noiseLingerTicks", 100, 20, 1200)
        noiseDecayPerSecond = BUILDER.comment("How fast the player noise meter drains per second.").defineInRange("noiseDecayPerSecond", 2.0, 0.1, 20.0)
        loudItemIds = BUILDER.comment("Item ids that make a loud noise when used, e.g. guns from any mod.").defineList("loudItemIds", listOf<String>(), { entry -> entry is String })
        loudItemWeight = BUILDER.comment("Noise added by using a loud item.").defineInRange("loudItemWeight", 15.0, 1.0, 100.0)
        enableNoiseWarnings = BUILDER.comment("Show the escalating action bar noise warnings.").define("enableNoiseWarnings", false)
        noiseWarnings = BUILDER.comment("Action bar ladder, format: threshold|text|color. Thresholds 0-100 ascending.").defineList("noiseWarnings", listOf(
                "15|Shit, I messed up...|gray",
                "35|They're coming for me...|yellow",
                "55|I need to stay quiet|gold",
                "75|They know where I am|red",
                "90|RUN.|dark_red"), { entry -> entry is String })
        enableNoiseMeter = BUILDER.comment("Show the live microphone-style noise meter overlay.").define("enableNoiseMeter", true)
        noiseMeterPosition = BUILDER.comment("Where to draw the meter: bottom_left, bottom_right, top_left, top_right, top_center, bottom_center.").define("noiseMeterPosition", "bottom_left")
        noiseMeterStyle = BUILDER.comment("Look of the noise meter: bars, horizontal, waveform, equalizer, gauge, minimal.").define("noiseMeterStyle", "bars")
        noiseMeterTheme = BUILDER.comment("Color theme of the noise meter: classic, heat, ice, blood, neon, mono.").define("noiseMeterTheme", "classic")
        noiseMeterScale = BUILDER.comment("Size multiplier of the noise meter.").defineInRange("noiseMeterScale", 1.0, 0.5, 3.0)
        noiseMeterSensitivity = BUILDER.comment("How fast the meter reacts. Higher = snappier rise and fall, lower = smoother.").defineInRange("noiseMeterSensitivity", 1.0, 0.3, 3.0)
        noiseMeterShowValue = BUILDER.comment("Show the numeric noise level under the meter.").define("noiseMeterShowValue", false)
        noiseMeterAlwaysVisible = BUILDER.comment("Keep the meter on screen even when you are silent. If false it fades out when quiet.").define("noiseMeterAlwaysVisible", false)
        jumpNoiseWeight = BUILDER.comment("Noise added when the player jumps (sneaking jumps are silent). 0 disables jump noise.").defineInRange("jumpNoiseWeight", 3.0, 0.0, 25.0)
        BUILDER.pop()

        BUILDER.push("Horde Attraction")
        enableHordeAttraction = BUILDER.comment("Loud noises are heard farther, and investigating zombies signal nearby zombies.").define("enableHordeAttraction", true)
        hordeNoiseThreshold = BUILDER.comment("Noise weight that counts as loud. Explosions 25, horns 20, gunshots 15, doors 6.").defineInRange("hordeNoiseThreshold", 12.0, 1.0, 100.0)
        hordeHearRadius = BUILDER.comment("How far the loud noise itself is heard. Keep at or below 64.").defineInRange("hordeHearRadius", 48, 8, 64)
        hordeRelayRadius = BUILDER.comment("How far an investigating zombie's follow-me signal reaches.").defineInRange("hordeRelayRadius", 14, 4, 32)
        hordeMaxHops = BUILDER.comment("How many times the signal passes zombie to zombie. 0 = no chain reaction.").defineInRange("hordeMaxHops", 3, 0, 8)
        hordeLingerTicks = BUILDER.comment("How long loud noise and relay signals stay active. 200 = 10 seconds.").defineInRange("hordeLingerTicks", 200, 20, 1200)
        BUILDER.pop()

        BUILDER.push("Vision")
        enableFovVision = BUILDER.comment("Zombies only spot players inside their forward field of view. Sneaking behind them works.").define("enableFovVision", true)
        zombieFovDegrees = BUILDER.comment("Total horizontal vision cone in degrees. 110 = 55 each side.").defineInRange("zombieFovDegrees", 110, 30, 360)
        fovSeeRange = BUILDER.comment("Base sight range in blocks. Zombies can spot you this far away, but only inside their view cone and never in the dark (see nightLightThreshold).").defineInRange("fovSeeRange", 56, 4, 96)
        farFovDegrees = BUILDER.comment("Dynamic field of view: the vision cone narrows from zombieFovDegrees up close to this angle at maximum sight range. Distant zombies only see straight ahead, so you can sneak past from the side.").defineInRange("farFovDegrees", 60, 20, 360)
        fovSneakRangeMultiplier = BUILDER.comment("Sight range multiplier while the player sneaks.").defineInRange("fovSneakRangeMultiplier", 0.5, 0.1, 1.0)
        fovMemoryTicks = BUILDER.comment("How long a zombie stays aggroed after losing sight of you. 20 = 1 second, so entering a house calms them fast.").defineInRange("fovMemoryTicks", 20, 0, 1200)
        fovCloseRange = BUILDER.comment("Within this range a zombie senses you even from behind.").defineInRange("fovCloseRange", 2.5, 0.0, 8.0)
        seeThroughBlocks = BUILDER.comment("Blocks zombies can see through. Leading or trailing * wildcard supported.").defineList("seeThroughBlocks", listOf(
                "minecraft:glass",
                "minecraft:glass_pane",
                "minecraft:tinted_glass",
                "minecraft:*_stained_glass",
                "minecraft:*_stained_glass_pane",
                "minecraft:iron_bars",
                "*_fence",
                "*_fence_gate"), { entry -> entry is String })
        enableAlertPropagation = BUILDER.comment("When one zombie spots you, it alerts nearby zombies even if they are facing away.").define("enableAlertPropagation", true)
        alertRadius = BUILDER.comment("How far the alert reaches other zombies.").defineInRange("alertRadius", 12.0, 4.0, 32.0)
        nightLoseSightTicks = BUILDER.comment("How long a zombie stays aggroed after losing sight of you in the dark. Much shorter than daytime. 10 = half a second.").defineInRange("nightLoseSightTicks", 10, 0, 200)
        BUILDER.pop()

        BUILDER.push("Last Known Position")
        enableLastKnownPosition = BUILDER.comment("When a zombie loses sight of you it walks to where it last saw you and searches there.").define("enableLastKnownPosition", true)
        lkpMemoryTicks = BUILDER.comment("How long after the last sighting it still bothers checking. 200 = 10 seconds.").defineInRange("lkpMemoryTicks", 200, 20, 1200)
        lkpWalkSpeed = BUILDER.comment("Speed multiplier while heading to the last known position. 1.0 = normal walking speed.").defineInRange("lkpWalkSpeed", 1.0, 0.1, 1.5)
        lkpSearchTicks = BUILDER.comment("How long it looks around the spot before giving up. 60 = 3 seconds.").defineInRange("lkpSearchTicks", 60, 0, 400)
        lkpSearchRadius = BUILDER.comment("How far it will walk to a last known position. Keep at or below 64.").defineInRange("lkpSearchRadius", 48, 8, 64)
        BUILDER.pop()

        BUILDER.push("Light Investigation")
        enableLightInvestigation = BUILDER.comment("Zombies notice artificial light and investigate it. Sunlight never counts.").define("enableLightInvestigation", true)
        lightOnlyAtNight = BUILDER.comment("Only investigate lights at night.").define("lightOnlyAtNight", true)
        lightScanInterval = BUILDER.comment("Ticks between light scans around players. 60 = every 3 seconds.").defineInRange("lightScanInterval", 60, 20, 200)
        lightRadius = BUILDER.comment("Horizontal scan radius. Keep at or below 64.").defineInRange("lightRadius", 24, 8, 64)
        lightMinLevel = BUILDER.comment("Minimum block light level that counts as noticeable.").defineInRange("lightMinLevel", 12, 1, 15)
        lightLingerTicks = BUILDER.comment("How long a light stays investigable after it goes out. 200 = 10 seconds.").defineInRange("lightLingerTicks", 200, 20, 1200)
        lightBlocks = BUILDER.comment("Blocks that count as light sources. Wildcards: *text (ends with), text* (starts with), *text* (contains). Modded torches, lanterns and lamps match the defaults automatically. A source must also actually be lit (block light at or above lightMinLevel), so burnt-out torches do not count.").defineList("lightBlocks", listOf(
                "*torch*",
                "*lantern*",
                "*campfire*",
                "*lamp*",
                "minecraft:jack_o_lantern",
                "minecraft:glowstone",
                "minecraft:sea_lantern",
                "minecraft:shroomlight",
                "minecraft:redstone_lamp",
                "*_light"), { entry -> entry is String })
        lightStareTicks = BUILDER.comment("Ticks a zombie stares at a light before losing interest. 40 = 2 seconds.").defineInRange("lightStareTicks", 40, 5, 200)
        lightBoredomTicks = BUILDER.comment("After investigating a light, ticks before it cares about any light again.").defineInRange("lightBoredomTicks", 200, 0, 1200)
        lightRevisitTicks = BUILDER.comment("Ticks before a specific investigated light becomes interesting again.").defineInRange("lightRevisitTicks", 600, 0, 3600)
        lightWalkSpeed = BUILDER.comment("Speed multiplier while investigating a light. 1.0 = normal walking speed.").defineInRange("lightWalkSpeed", 1.0, 0.1, 1.5)
        BUILDER.pop()

        BUILDER.push("Migration")
        enableMigration = BUILDER.comment("Groups of idle zombies occasionally migrate instead of clustering in one spot.").define("enableMigration", true)
        migrationCheckInterval = BUILDER.comment("Ticks between migration rolls per player. 600 = 30 seconds.").defineInRange("migrationCheckInterval", 600, 100, 6000)
        migrationPopulationThreshold = BUILDER.comment("Minimum zombies within 64 blocks before migration can trigger.").defineInRange("migrationPopulationThreshold", 20, 5, 200)
        migrationBaseChance = BUILDER.comment("Chance per roll at threshold population. Scales up to 3x as population grows.").defineInRange("migrationBaseChance", 0.15, 0.0, 1.0)
        migrationDistance = BUILDER.comment("How far the group travels, in blocks.").defineInRange("migrationDistance", 48, 16, 96)
        migrationGroupRadius = BUILDER.comment("Radius around the leader used to recruit the group.").defineInRange("migrationGroupRadius", 24, 8, 64)
        migrationMaxGroupSize = BUILDER.comment("Maximum zombies pulled into one migration.").defineInRange("migrationMaxGroupSize", 25, 1, 200)
        migrationDurationTicks = BUILDER.comment("How long the waypoint stays active. Migrants ignore the distance purge during this.").defineInRange("migrationDurationTicks", 600, 100, 2400)
        migrationWalkSpeed = BUILDER.comment("Speed multiplier while migrating.").defineInRange("migrationWalkSpeed", 0.6, 0.1, 1.5)
        BUILDER.pop()

        BUILDER.push("Obstacles and Breaking")
        enableObstacleHandling = BUILDER.comment("Zombies try alternate routes when blocked and break listed blocks as a last resort.").define("enableObstacleHandling", true)
        obstacleBreakBlocks = BUILDER.comment("Blocks zombies may break. Leading or trailing * wildcard supported. Requires mobGriefing.").defineList("obstacleBreakBlocks", listOf(
                "*_door",
                "*_fence",
                "*_fence_gate",
                "minecraft:glass",
                "minecraft:glass_pane",
                "minecraft:*_stained_glass",
                "minecraft:*_stained_glass_pane"), { entry -> entry is String })
        obstacleBreakTicks = BUILDER.comment("Ticks to break through a block. 60 = 3 seconds of visible cracking.").defineInRange("obstacleBreakTicks", 60, 10, 600)
        obstacleStuckTicks = BUILDER.comment("Ticks without progress before a zombie counts as stuck. 20 = 1 second.").defineInRange("obstacleStuckTicks", 20, 5, 200)
        obstacleSearchRadius = BUILDER.comment("Radius used when picking an alternate waypoint.").defineInRange("obstacleSearchRadius", 4, 1, 16)
        obstacleMaxAttempts = BUILDER.comment("Alternate waypoints to try before breaking through.").defineInRange("obstacleMaxAttempts", 3, 0, 32)
        smartWeakPointRadius = BUILDER.comment("How far around a stuck zombie to search for weak points like doors and glass.").defineInRange("smartWeakPointRadius", 6, 2, 16)
        enableLadderClimbing = BUILDER.comment("Zombies climb ladders and vines when their target is above them.").define("enableLadderClimbing", true)
        ladderSlipChance = BUILDER.comment("Chance per tick that a climbing zombie slips and slides.").defineInRange("ladderSlipChance", 0.03, 0.0, 0.5)
        enableStairRouting = BUILDER.comment("Zombies that cannot reach an elevated target (tower, roof, bridge) search for a real route with stairs, ledges, drops, ladders and doors instead of crowding underneath. Needs smartAiMode.").define("enableStairRouting", true)
        stairRouteMaxDistance = BUILDER.comment("Max horizontal distance in blocks to the target for stair routing.").defineInRange("stairRouteMaxDistance", 24, 8, 48)
        stairRouteMaxNodes = BUILDER.comment("Search budget per route (blocks examined). Higher finds longer routes in big structures but costs more CPU.").defineInRange("stairRouteMaxNodes", 3000, 300, 20000)
        BUILDER.pop()

        BUILDER.push("Piling")
        enablePiling = BUILDER.comment("Zombies pressed against each other get small upward kicks and crawl up one another. No leaping.").define("enablePiling", true)
        pileBoost = BUILDER.comment("Ceiling for the per-tick upward kick. 0.16 matches Enhanced Hordes. Babies get double.").defineInRange("pileBoost", 0.16, 0.02, 0.6)
        BUILDER.pop()

        BUILDER.push("Behavior Variants")
        enableVariants = BUILDER.comment("Random behavior variants: slow tanks, fast runners, angry sleepers.").define("enableVariants", true)
        variantTankChance = BUILDER.comment("Chance a zombie is a tank: very slow, huge health, weak hits, hard to push.").defineInRange("variantTankChance", 0.08, 0.0, 1.0)
        variantRunnerChance = BUILDER.comment("Chance a zombie is a runner: faster than walking, slower than your sprint.").defineInRange("variantRunnerChance", 0.12, 0.0, 1.0)
        variantAngryChance = BUILDER.comment("Chance a zombie is an angry sleeper: normal until loud noises enrage it.").defineInRange("variantAngryChance", 0.10, 0.0, 1.0)
        tankSpeedMultiplier = BUILDER.comment("Tank speed modifier. -0.55 means 45% of normal speed.").defineInRange("tankSpeedMultiplier", -0.55, -0.9, 0.0)
        tankHealthBonus = BUILDER.comment("Extra max health for tanks.").defineInRange("tankHealthBonus", 40.0, 0.0, 200.0)
        tankDamageMultiplier = BUILDER.comment("Tank damage modifier. -0.6 means 40% of normal damage.").defineInRange("tankDamageMultiplier", -0.6, -1.0, 0.0)
        tankKnockbackResistance = BUILDER.comment("Tank knockback resistance. 1.0 = immune.").defineInRange("tankKnockbackResistance", 0.7, 0.0, 1.0)
        runnerSpeedMultiplier = BUILDER.comment("Runner speed bonus. 0.15 = 15% faster than a normal zombie.").defineInRange("runnerSpeedMultiplier", 0.15, 0.0, 1.0)
        BUILDER.pop()

        BUILDER.push("Anger")
        enableAngryZombies = BUILDER.comment("Angry sleepers enrage after enough loud noises nearby, permanently gaining speed and damage.").define("enableAngryZombies", true)
        angerNoiseThreshold = BUILDER.comment("Noise weight that counts toward anger. 6 = doors, breaking, gunshots and up.").defineInRange("angerNoiseThreshold", 6.0, 1.0, 100.0)
        angerRadius = BUILDER.comment("How far around a noise angry sleepers can hear it.").defineInRange("angerRadius", 16, 4, 64)
        angerNoisesToEnrage = BUILDER.comment("How many loud noises it takes to enrage a sleeper.").defineInRange("angerNoisesToEnrage", 3, 1, 20)
        angerSpeedBoost = BUILDER.comment("Speed bonus when enraged. 0.25 puts them around your sprint speed.").defineInRange("angerSpeedBoost", 0.25, 0.0, 1.0)
        angerDamageBoost = BUILDER.comment("Damage bonus when enraged. 0.6 = 160% of normal damage.").defineInRange("angerDamageBoost", 0.6, 0.0, 3.0)
        BUILDER.pop()

        BUILDER.push("Weather and Darkness")
        enableWeatherEffects = BUILDER.comment("Rain muffles sound and shortens sight, lightning attracts hordes, darkness hides you at night.").define("enableWeatherEffects", true)
        rainNoiseMuffle = BUILDER.comment("Multiplier on your noise weight and zombie hearing radius while it rains.").defineInRange("rainNoiseMuffle", 0.4, 0.0, 1.0)
        rainVisionMultiplier = BUILDER.comment("Zombie sight range multiplier while it rains.").defineInRange("rainVisionMultiplier", 0.5, 0.1, 1.0)
        enableNightBlindness = BUILDER.comment("Master switch for night blindness: in the dark of night, zombies only notice you very close up unless you stand in light or carry a light. Turn off to let zombies see normally at night.").define("enableNightBlindness", true)
        nightLightThreshold = BUILDER.comment("At night, zombies only see you if the BLOCK light at your position is above this. Moonlight does not count - only torches, lamps, fire. 0 = any artificial light reveals you.").defineInRange("nightLightThreshold", 5, 0, 15)
        heldLightCounts = BUILDER.comment("At night, carrying a light source (torch, lantern, glowstone, etc.) in either hand makes you visible, same as standing in a lit area. Dynamic lights mods only light the screen on the client, so this makes the server agree with what you see.").define("heldLightCounts", true)
        thunderNoiseWeight = BUILDER.comment("Noise weight of a lightning strike. Loud enough to trigger horde attraction.").defineInRange("thunderNoiseWeight", 40.0, 10.0, 100.0)
        BUILDER.pop()

        BUILDER.pop()

        SPEC = BUILDER.build()
    }
}

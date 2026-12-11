package com.hanz.hza.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class HZAModConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue enableDaySpawning;
    public static final ForgeConfigSpec.BooleanValue requireOpenSkyForOverworldSpawns;
    public static final ForgeConfigSpec.IntValue daySpawnInterval;
    public static final ForgeConfigSpec.DoubleValue daySpawnChance;
    public static final ForgeConfigSpec.IntValue baseZombiesPerSpawn;
    public static final ForgeConfigSpec.IntValue spawnRange;
    public static final ForgeConfigSpec.IntValue minSpawnDistance;
    public static final ForgeConfigSpec.IntValue maxBlockLightForSpawning;
    public static final ForgeConfigSpec.IntValue maxZombiesPerPlayer;

    public static final ForgeConfigSpec.IntValue phase2StartDay;
    public static final ForgeConfigSpec.IntValue zombiesAddedPerDay;
    public static final ForgeConfigSpec.IntValue maxAdditionalZombies;
    public static final ForgeConfigSpec.IntValue populationGrowthPerDay;
    public static final ForgeConfigSpec.IntValue maxPopulationGrowth;
    public static final ForgeConfigSpec.DoubleValue speedBoostPerDay;
    public static final ForgeConfigSpec.DoubleValue damageBoostPerDay;
    public static final ForgeConfigSpec.DoubleValue healthBoostPerDay;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> evolvedZombieWeapons;

    public static final ForgeConfigSpec.IntValue bloodMoonIntervalDays;
    public static final ForgeConfigSpec.DoubleValue bloodMoonSpeedMultiplier;
    public static final ForgeConfigSpec.DoubleValue bloodMoonDamageMultiplier;
    public static final ForgeConfigSpec.DoubleValue bloodMoonHealthMultiplier;
    public static final ForgeConfigSpec.BooleanValue announceBloodMoons;
    public static final ForgeConfigSpec.BooleanValue bloodMoonAnnounceAsTitle;
    public static final ForgeConfigSpec.DoubleValue bloodMoonVisualIntensity;

    public static final ForgeConfigSpec.BooleanValue announceNewDay;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> daySubtitleLines;
    public static final ForgeConfigSpec.ConfigValue<String> dayTitleColor;
    public static final ForgeConfigSpec.ConfigValue<String> daySubtitleColor;

    public static final ForgeConfigSpec.BooleanValue enableArchetypeEquipment;
    public static final ForgeConfigSpec.DoubleValue archetypeDropChance;
    public static final ForgeConfigSpec.BooleanValue archetypeDebugLogging;

    public static final ForgeConfigSpec.IntValue zombieGrowthStartDay;
    public static final ForgeConfigSpec.ConfigValue<String> zombieDisplayName;
    public static final ForgeConfigSpec.BooleanValue suppressModZombieSpawns;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> suppressedEntityIds;

    public static final ForgeConfigSpec.BooleanValue enableFoodScent;
    public static final ForgeConfigSpec.IntValue scentRadius;
    public static final ForgeConfigSpec.IntValue scentScanInterval;
    public static final ForgeConfigSpec.IntValue scentLingerTicks;
    public static final ForgeConfigSpec.DoubleValue scentWalkSpeed;
    public static final ForgeConfigSpec.BooleanValue enableThiefMode;
    public static final ForgeConfigSpec.IntValue thiefRummageTicks;
    public static final ForgeConfigSpec.BooleanValue thiefBreakFurnace;
    
    public static final ForgeConfigSpec.BooleanValue enableFovVision;
    public static final ForgeConfigSpec.IntValue zombieFovDegrees;
    public static final ForgeConfigSpec.IntValue fovSeeRange;
    public static final ForgeConfigSpec.DoubleValue fovSneakRangeMultiplier;
    public static final ForgeConfigSpec.IntValue fovMemoryTicks;
    public static final ForgeConfigSpec.DoubleValue fovCloseRange;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> seeThroughBlocks;
    
    public static final ForgeConfigSpec.BooleanValue enableAlertPropagation;
    public static final ForgeConfigSpec.DoubleValue alertRadius;
    public static final ForgeConfigSpec.IntValue nightLoseSightTicks;
    
    public static final ForgeConfigSpec.BooleanValue enableHearing;
    public static final ForgeConfigSpec.IntValue noiseHearRadius;
    public static final ForgeConfigSpec.DoubleValue noiseWalkSpeed;
    public static final ForgeConfigSpec.IntValue noiseLingerTicks;
    public static final ForgeConfigSpec.DoubleValue noiseDecayPerSecond;
    public static final ForgeConfigSpec.BooleanValue enableNoiseMeter;
    public static final ForgeConfigSpec.ConfigValue<String> noiseMeterPosition;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> noiseWarnings;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> loudItemIds;
    public static final ForgeConfigSpec.DoubleValue loudItemWeight;
    
    public static final ForgeConfigSpec.BooleanValue enableLastKnownPosition;
    public static final ForgeConfigSpec.IntValue lkpMemoryTicks;
    public static final ForgeConfigSpec.DoubleValue lkpWalkSpeed;
    public static final ForgeConfigSpec.IntValue lkpSearchTicks;
    public static final ForgeConfigSpec.IntValue lkpSearchRadius;
    
    public static final ForgeConfigSpec.BooleanValue enableNoiseWarnings;
    public static final ForgeConfigSpec.BooleanValue enableHordeAttraction;
    public static final ForgeConfigSpec.DoubleValue hordeNoiseThreshold;
    public static final ForgeConfigSpec.IntValue hordeHearRadius;
    public static final ForgeConfigSpec.IntValue hordeRelayRadius;
    public static final ForgeConfigSpec.IntValue hordeMaxHops;
    public static final ForgeConfigSpec.IntValue hordeLingerTicks;
    
    public static final ForgeConfigSpec.BooleanValue thiefRaidContainers;
    public static final ForgeConfigSpec.BooleanValue thiefEatFood;
    public static final ForgeConfigSpec.IntValue thiefEatIntervalTicks;
    public static final ForgeConfigSpec.DoubleValue thiefEatHeal;
    public static final ForgeConfigSpec.IntValue thiefEatMaxBites;
    public static final ForgeConfigSpec.BooleanValue thiefFoodEffects;
    public static final ForgeConfigSpec.BooleanValue thiefEatDroppedFood;
    
    public static final ForgeConfigSpec.BooleanValue enableMigration;
    public static final ForgeConfigSpec.IntValue migrationCheckInterval;
    public static final ForgeConfigSpec.IntValue migrationPopulationThreshold;
    public static final ForgeConfigSpec.DoubleValue migrationBaseChance;
    public static final ForgeConfigSpec.IntValue migrationDistance;
    public static final ForgeConfigSpec.IntValue migrationGroupRadius;
    public static final ForgeConfigSpec.IntValue migrationMaxGroupSize;
    public static final ForgeConfigSpec.IntValue migrationDurationTicks;
    public static final ForgeConfigSpec.DoubleValue migrationWalkSpeed;
    
    public static final ForgeConfigSpec.BooleanValue enableObstacleHandling;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> obstacleBreakBlocks;
    public static final ForgeConfigSpec.IntValue obstacleBreakTicks;
    public static final ForgeConfigSpec.IntValue obstacleStuckTicks;
    public static final ForgeConfigSpec.IntValue obstacleSearchRadius;
    public static final ForgeConfigSpec.IntValue obstacleMaxAttempts;
    
    public static final ForgeConfigSpec.BooleanValue enableLightInvestigation;
    public static final ForgeConfigSpec.BooleanValue lightOnlyAtNight;
    public static final ForgeConfigSpec.IntValue lightScanInterval;
    public static final ForgeConfigSpec.IntValue lightRadius;
    public static final ForgeConfigSpec.IntValue lightMinLevel;
    public static final ForgeConfigSpec.IntValue lightLingerTicks;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> lightBlocks;
    public static final ForgeConfigSpec.IntValue lightStareTicks;
    public static final ForgeConfigSpec.IntValue lightBoredomTicks;
    public static final ForgeConfigSpec.IntValue lightRevisitTicks;
    public static final ForgeConfigSpec.DoubleValue lightWalkSpeed;
    
    public static final ForgeConfigSpec.BooleanValue enableVariants;
    public static final ForgeConfigSpec.DoubleValue variantTankChance;
    public static final ForgeConfigSpec.DoubleValue variantRunnerChance;
    public static final ForgeConfigSpec.DoubleValue variantAngryChance;
    public static final ForgeConfigSpec.DoubleValue tankSpeedMultiplier;
    public static final ForgeConfigSpec.DoubleValue tankHealthBonus;
    public static final ForgeConfigSpec.DoubleValue tankDamageMultiplier;
    public static final ForgeConfigSpec.DoubleValue tankKnockbackResistance;
    public static final ForgeConfigSpec.DoubleValue runnerSpeedMultiplier;
    public static final ForgeConfigSpec.BooleanValue enableAngryZombies;
    public static final ForgeConfigSpec.DoubleValue angerNoiseThreshold;
    public static final ForgeConfigSpec.IntValue angerRadius;
    public static final ForgeConfigSpec.IntValue angerNoisesToEnrage;
    public static final ForgeConfigSpec.DoubleValue angerSpeedBoost;
    public static final ForgeConfigSpec.DoubleValue angerDamageBoost;
    
    public static final ForgeConfigSpec.BooleanValue enableWeatherEffects;
    public static final ForgeConfigSpec.DoubleValue rainNoiseMuffle;
    public static final ForgeConfigSpec.DoubleValue rainVisionMultiplier;
    public static final ForgeConfigSpec.IntValue nightLightThreshold;
    public static final ForgeConfigSpec.DoubleValue thunderNoiseWeight;
    
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> survivorSkins;
    public static final ForgeConfigSpec.BooleanValue enableZombieClothing;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorClothing;
    public static final ForgeConfigSpec.BooleanValue clothingOverwriteArchetypes;
    public static final ForgeConfigSpec.DoubleValue zombieClothingChance;
    public static final ForgeConfigSpec.DoubleValue zombieMaskChance;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorGroups;
    public static final ForgeConfigSpec.DoubleValue survivorGroupChance;
    public static final ForgeConfigSpec.IntValue survivorGroupRadius;
    public static final ForgeConfigSpec.IntValue survivorGroupMax;
    public static final ForgeConfigSpec.BooleanValue survivorGroupAggro;
    public static final ForgeConfigSpec.DoubleValue survivorBanditChance;
    public static final ForgeConfigSpec.BooleanValue enableBanditRaiding;
    public static final ForgeConfigSpec.IntValue banditRaidCooldown;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorConversion;
    public static final ForgeConfigSpec.IntValue survivorConvertDelay;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorRecruitment;
    public static final ForgeConfigSpec.DoubleValue survivorRecruitChance;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorTreeChopping;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorCaveHiding;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorMutualRecruitment;
    public static final ForgeConfigSpec.DoubleValue survivorSoloChance;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorSpawning;
    public static final ForgeConfigSpec.IntValue survivorSpawnInterval;
    public static final ForgeConfigSpec.DoubleValue survivorSpawnChance;
    public static final ForgeConfigSpec.IntValue survivorMaxPerPlayer;
    public static final ForgeConfigSpec.IntValue survivorPurgeDistance;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorGuns;
    public static final ForgeConfigSpec.DoubleValue survivorGunChance;
    public static final ForgeConfigSpec.IntValue survivorGunFireInterval;
    public static final ForgeConfigSpec.IntValue campGuardRadius;
    public static final ForgeConfigSpec.BooleanValue enableCampGuards;
    public static final ForgeConfigSpec.IntValue campGuardCount;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> campGuardStructures;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> survivorLootFoods;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> survivorLootMisc;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> survivorLootTools;
    
    public static final ForgeConfigSpec.BooleanValue enableSurvivorBreaking;
    public static final ForgeConfigSpec.IntValue survivorBreakStuckTicks;
    public static final ForgeConfigSpec.IntValue survivorBreakTicks;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorBarricade;
    public static final ForgeConfigSpec.IntValue survivorBarricadeCooldown;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorSenses;
    public static final ForgeConfigSpec.DoubleValue survivorSightRange;
    public static final ForgeConfigSpec.IntValue survivorFovDegrees;
    public static final ForgeConfigSpec.IntValue survivorSenseInterval;
    public static final ForgeConfigSpec.IntValue survivorMemoryTicks;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorHearing;
    public static final ForgeConfigSpec.IntValue survivorHearRadius;
    public static final ForgeConfigSpec.IntValue survivorInvestigateLinger;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorSleep;
    public static final ForgeConfigSpec.IntValue survivorBedSearchRadius;
    public static final ForgeConfigSpec.DoubleValue survivorWakeRadius;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorHunting;
    public static final ForgeConfigSpec.IntValue survivorHuntRadius;
    public static final ForgeConfigSpec.IntValue survivorHuntCooldown;
    public static final ForgeConfigSpec.BooleanValue enableSurvivorFishing;
    public static final ForgeConfigSpec.IntValue survivorFishRadius;
    public static final ForgeConfigSpec.IntValue survivorFishCatchTicks;
    public static final ForgeConfigSpec.BooleanValue enableBanditPickpocket;
    public static final ForgeConfigSpec.DoubleValue banditPickpocketChance;
    public static final ForgeConfigSpec.IntValue survivorTargetLockTicks;
    
    public static final ForgeConfigSpec.BooleanValue smartAiMode;
    public static final ForgeConfigSpec.BooleanValue enableLadderClimbing;
    public static final ForgeConfigSpec.DoubleValue ladderSlipChance;
    public static final ForgeConfigSpec.BooleanValue enablePiling;
    public static final ForgeConfigSpec.DoubleValue pileBoost;
    public static final ForgeConfigSpec.IntValue smartWeakPointRadius;

    static {
        BUILDER.push("Spawning");
        enableDaySpawning = BUILDER.define("enableDaySpawning", true);
        requireOpenSkyForOverworldSpawns = BUILDER.define("requireOpenSkyForOverworldSpawns", true);
        daySpawnInterval = BUILDER.defineInRange("daySpawnInterval", 120, 20, 72000);
        daySpawnChance = BUILDER.defineInRange("daySpawnChance", 0.5, 0.0, 1.0);
        baseZombiesPerSpawn = BUILDER.comment("Base amount of zombies to spawn on Day 1.").defineInRange("baseZombiesPerSpawn", 3, 1, 50);
        spawnRange = BUILDER.defineInRange("spawnRange", 30, 16, 128);
        minSpawnDistance = BUILDER.defineInRange("minSpawnDistance", 12, 8, 64);
        maxBlockLightForSpawning = BUILDER.defineInRange("maxBlockLightForSpawning", 0, -1, 15);
        maxZombiesPerPlayer = BUILDER.comment("Base population cap: maximum zombies allowed in a 64-block radius around a player before custom spawning stops. Grows per day via populationGrowthPerDay.").defineInRange("maxZombiesPerPlayer", 50, 0, 500);
        BUILDER.pop();

        BUILDER.push("Evolving Zombies");
        phase2StartDay = BUILDER.comment("Day number when Phase 2 evolution starts.").defineInRange("phase2StartDay", 7, 1, 10000);
        zombiesAddedPerDay = BUILDER.defineInRange("zombiesAddedPerDay", 1, 0, 20);
        maxAdditionalZombies = BUILDER.defineInRange("maxAdditionalZombies", 50, 0, 200);
        zombieGrowthStartDay = BUILDER.comment("Day number from which the per-day extra zombie growth begins. Day 1 = first day.").defineInRange("zombieGrowthStartDay", 2, 1, 10000);
        populationGrowthPerDay = BUILDER.comment("Extra population cap gained per growth day, on top of maxZombiesPerPlayer. Shares zombieGrowthStartDay. This is what makes the horde ceiling grow over time.").defineInRange("populationGrowthPerDay", 2, 0, 50);
        maxPopulationGrowth = BUILDER.comment("Hard ceiling on the extra population cap, so the horde does not grow without bound and lag the game.").defineInRange("maxPopulationGrowth", 150, 0, 500);
        speedBoostPerDay = BUILDER.defineInRange("speedBoostPerDay", 0.02, 0.0, 1.0);
        damageBoostPerDay = BUILDER.defineInRange("damageBoostPerDay", 0.1, 0.0, 5.0);
        healthBoostPerDay = BUILDER.defineInRange("healthBoostPerDay", 2.0, 0.0, 50.0);
        evolvedZombieWeapons = BUILDER.comment("Item IDs that evolved zombies can hold, for example \"sa_combat:fire_axe\".", "IDs from mods that are not installed are skipped safely. Empty list means bare hands.").defineList("evolvedZombieWeapons", List.of(), entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.push("Blood Moon");
        bloodMoonIntervalDays = BUILDER.defineInRange("bloodMoonIntervalDays", 7, 1, 100);
        bloodMoonSpeedMultiplier = BUILDER.defineInRange("bloodMoonSpeedMultiplier", 0.5, 0.0, 5.0);
        bloodMoonDamageMultiplier = BUILDER.defineInRange("bloodMoonDamageMultiplier", 0.5, 0.0, 5.0);
        bloodMoonHealthMultiplier = BUILDER.defineInRange("bloodMoonHealthMultiplier", 0.5, 0.0, 5.0);
        announceBloodMoons = BUILDER.comment("Master switch for blood moon announcements.").define("announceBloodMoons", true);
        bloodMoonAnnounceAsTitle = BUILDER.comment("If true, blood moon announcements use the big screen title. If false (default), they use red chat messages.").define("bloodMoonAnnounceAsTitle", false);
        bloodMoonVisualIntensity = BUILDER.comment("Client-side strength of the blood moon fog and screen tint.").defineInRange("bloodMoonVisualIntensity", 1.0, 0.0, 1.0);
        BUILDER.pop();

        BUILDER.push("Day Announcements");
        announceNewDay = BUILDER.comment("If true, shows a Day title with a random subtitle each morning.").define("announceNewDay", true);
        dayTitleColor = BUILDER.comment("Color of the Day title.", "Presets: black, dark_blue, dark_green, dark_aqua, dark_red, dark_purple, gold, gray, dark_gray, blue, green, aqua, red, light_purple, yellow, white.", "Not in the presets? Use a hex code like \"#FF8C00\".").define("dayTitleColor", "white");
        daySubtitleColor = BUILDER.comment("Color of the subtitle under the Day title. Same presets and hex support as dayTitleColor.").define("daySubtitleColor", "#FFA500");
        daySubtitleLines = BUILDER.comment("Subtitle lines picked at random under the Day title. Add or edit freely.").defineList("daySubtitleLines", List.of(
                "You survived another day.",
                "The horde grows stronger.",
                "Dawn breaks over the dead.",
                "Another sunrise. Another chance.",
                "They never stop walking."), entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.push("Variants");
        zombieDisplayName = BUILDER.comment("Display name given to infected zombies, shown in death messages. Empty = no custom name.").define("zombieDisplayName", "Walker");
        BUILDER.pop();

        BUILDER.push("Mod Zombie Suppression");
        suppressModZombieSpawns = BUILDER.comment("If true, natural spawns of entity types matching suppressedEntityIds are cancelled. Spawn eggs and commands still work.").define("suppressModZombieSpawns", true);
        suppressedEntityIds = BUILDER.comment("Entity type ids, or prefixes ending in *, that must not spawn naturally.", "Empty by default. Add ids here only if another mod spawns its own zombie mobs you want HZA to replace.").defineList("suppressedEntityIds", List.of(), entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.push("Clothing");

        BUILDER.push("Archetypes");
        enableArchetypeEquipment = BUILDER.comment("Master switch for the occupation archetype equipment system. Loadouts live in config/hza_archetypes.json.").define("enableArchetypeEquipment", true);
        archetypeDropChance = BUILDER.comment("Drop chance for equipment placed by the archetype system.").defineInRange("archetypeDropChance", 0.35, 0.0, 1.0);
        archetypeDebugLogging = BUILDER.comment("Logs every archetype roll and any item ids missing from the registry.").define("enableArchetypeDebugLogging", false);
        BUILDER.pop();

        BUILDER.push("Zombie Outfits");
        enableZombieClothing = BUILDER.comment("Dress some zombies in Faz Roleplay Clothes, mixed with Survivors Arsenal gear when installed.").define("enableZombieClothing", true);
        zombieClothingChance = BUILDER.comment("Chance a spawning zombie gets a civilian outfit.").defineInRange("zombieClothingChance", 0.35, 0.0, 1.0);
        zombieMaskChance = BUILDER.comment("Chance a zombie with no helmet gets a mask instead.").defineInRange("zombieMaskChance", 0.15, 0.0, 1.0);
        clothingOverwriteArchetypes = BUILDER.comment("If false, civilian clothing only fills slots the archetype kit left empty, so occupation gear is preserved. True = civilian outfits replace archetype gear.").define("clothingOverwriteArchetypes", false);
        BUILDER.pop();

        BUILDER.push("Survivor Appearance");
        enableSurvivorClothing = BUILDER.comment("Dress survivors in Faz Roleplay Clothes. Off = plain leather fallback and everyone counts as a civilian role.").define("enableSurvivorClothing", true);
        survivorSkins = BUILDER.comment("Optional skin override list, paths under assets/hza/textures/entity/survivor/ without .png.", "Leave EMPTY to automatically use every skin found in that folder, including resource packs.").defineList("survivorSkins", List.of(), entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.pop();
        
        BUILDER.push("Survivors");
        enableSurvivorGroups = BUILDER.comment("Survivors near each other form persistent groups. Attack one and the whole group retaliates.").define("enableSurvivorGroups", true);
        survivorGroupChance = BUILDER.comment("Chance per second that an ungrouped survivor recruits nearby survivors.").defineInRange("survivorGroupChance", 0.15, 0.0, 1.0);
        survivorGroupRadius = BUILDER.comment("How far a survivor looks for others to group with.").defineInRange("survivorGroupRadius", 12, 4, 32);
        survivorGroupMax = BUILDER.comment("Maximum members in one group.").defineInRange("survivorGroupMax", 5, 2, 16);
        survivorGroupAggro = BUILDER.comment("Attacking one group member makes every member target you.").define("survivorGroupAggro", true);
        survivorBanditChance = BUILDER.comment("Chance a survivor becomes a bandit regardless of outfit. Bandit outfits always count.").defineInRange("survivorBanditChance", 0.12, 0.0, 1.0);
        enableBanditRaiding = BUILDER.comment("Bandits raid nearby containers and pick up loose items, storing them in their stash. Kill them to get it back.").define("enableBanditRaiding", true);
        banditRaidCooldown = BUILDER.comment("Ticks between a bandit's raid/pickup scans. 80 = 4 seconds.").defineInRange("banditRaidCooldown", 80, 20, 400);
        enableSurvivorConversion = BUILDER.comment("Downed survivors rise as zombies after a delay, keeping their worn clothes and weapon.").define("enableSurvivorConversion", true);
        survivorConvertDelay = BUILDER.comment("Ticks a downed survivor stays before rising. 200 = 10 seconds.").defineInRange("survivorConvertDelay", 200, 20, 6000);
        enableSurvivorRecruitment = BUILDER.comment("Right-click a living non-bandit survivor to attempt recruitment. They follow and fight for you on success.").define("enableSurvivorRecruitment", true);
        survivorRecruitChance = BUILDER.comment("Chance a survivor agrees to join you. 0.5 = 50/50.").defineInRange("survivorRecruitChance", 0.5, 0.0, 1.0);
        enableSurvivorTreeChopping = BUILDER.comment("Idle survivors chop nearby trees and stash the wood.").define("enableSurvivorTreeChopping", true);
        enableSurvivorCaveHiding = BUILDER.comment("Survivors seek dark enclosed spots (caves, overhangs) and hide there.").define("enableSurvivorCaveHiding", true);
        enableSurvivorMutualRecruitment = BUILDER.comment("Ungrouped survivors walk over to existing groups and join them.").define("enableSurvivorMutualRecruitment", true);
        survivorSoloChance = BUILDER.comment("Chance a survivor is a loner who never joins groups.").defineInRange("survivorSoloChance", 0.25, 0.0, 1.0);
        enableSurvivorSpawning = BUILDER.comment("Spawn survivors near players over time, up to a per-player cap.").define("enableSurvivorSpawning", true);
        survivorSpawnInterval = BUILDER.comment("Ticks between spawn attempts per player. 200 = 10 seconds.").defineInRange("survivorSpawnInterval", 200, 40, 6000);
        survivorSpawnChance = BUILDER.comment("Chance a spawn attempt succeeds.").defineInRange("survivorSpawnChance", 0.3, 0.0, 1.0);
        survivorMaxPerPlayer = BUILDER.comment("Maximum survivors within 48 blocks of a player.").defineInRange("survivorMaxPerPlayer", 6, 1, 32);
        survivorPurgeDistance = BUILDER.comment("Wild survivors farther than this from every player are removed. Recruited and downed survivors are exempt.").defineInRange("survivorPurgeDistance", 96, 32, 256);
        enableSurvivorGuns = BUILDER.comment("Survivors carry and fire TACZ guns when TACZ is installed. Falls back to melee when absent.").define("enableSurvivorGuns", true);
        survivorGunChance = BUILDER.comment("Chance a survivor carries a TACZ gun instead of a melee weapon.").defineInRange("survivorGunChance", 0.35, 0.0, 1.0);
        survivorGunFireInterval = BUILDER.comment("Ticks between shot requests. TACZ still applies its own fire rate and cooldowns.").defineInRange("survivorGunFireInterval", 12, 2, 200);
        campGuardRadius = BUILDER.comment("How far camp guard survivors may roam from their camp before heading back.").defineInRange("campGuardRadius", 16, 4, 64);
        enableCampGuards = BUILDER.comment("Spawn guard survivors at listed structures when their chunk first loads.").define("enableCampGuards", true);
        campGuardCount = BUILDER.comment("How many guards spawn per guarded structure.").defineInRange("campGuardCount", 2, 0, 8);
        campGuardStructures = BUILDER.comment("Structure ids that receive guard survivors. Must match the json name under worldgen/structure.").defineList("campGuardStructures", List.of("hza:camp_structure"), entry -> entry instanceof String);
        survivorLootFoods = BUILDER.comment("Food ids survivors carry in random amounts.").defineList("survivorLootFoods", List.of(
                "minecraft:bread", "minecraft:cooked_beef", "minecraft:apple", "minecraft:carrot",
                "minecraft:baked_potato", "minecraft:cookie", "minecraft:melon_slice"), entry -> entry instanceof String);
        survivorLootMisc = BUILDER.comment("Misc loot ids survivors carry.").defineList("survivorLootMisc", List.of(
                "minecraft:torch", "minecraft:coal", "minecraft:string", "minecraft:leather",
                "minecraft:iron_nugget", "minecraft:gold_nugget", "minecraft:flint", "minecraft:paper",
                "minecraft:glass_bottle", "minecraft:bowl"), entry -> entry instanceof String);
        survivorLootTools = BUILDER.comment("Backup melee tools survivors stash, used automatically when their gun runs dry.").defineList("survivorLootTools", List.of(
                "minecraft:stone_sword", "minecraft:iron_sword", "minecraft:stone_axe",
                "minecraft:iron_axe", "minecraft:wooden_sword"), entry -> entry instanceof String);
        BUILDER.pop();
        
        BUILDER.push("Survivor Intelligence");
        enableSurvivorBreaking = BUILDER.comment("Survivors break through blocks when walled in while chasing or fleeing.").define("enableSurvivorBreaking", true);
        survivorBreakStuckTicks = BUILDER.comment("Ticks without progress before a survivor starts breaking. 20 = 1 second.").defineInRange("survivorBreakStuckTicks", 20, 5, 200);
        survivorBreakTicks = BUILDER.comment("Ticks to break one block. Lower = faster survivors.").defineInRange("survivorBreakTicks", 40, 5, 400);
        enableSurvivorBarricade = BUILDER.comment("Survivors place blocks behind them to slow pursuers. Needs blocks in their stash.").define("enableSurvivorBarricade", true);
        survivorBarricadeCooldown = BUILDER.comment("Ticks between barricade placements.").defineInRange("survivorBarricadeCooldown", 60, 10, 600);
        enableSurvivorSenses = BUILDER.comment("Survivors use a forward view cone and line of sight to spot threats.").define("enableSurvivorSenses", true);
        survivorSightRange = BUILDER.comment("How far a survivor can spot a threat.").defineInRange("survivorSightRange", 24.0, 4.0, 64.0);
        survivorFovDegrees = BUILDER.comment("Total view cone width. 120 = 60 degrees either side of facing.").defineInRange("survivorFovDegrees", 120, 30, 360);
        survivorSenseInterval = BUILDER.comment("Ticks between vision scans. Higher = cheaper.").defineInRange("survivorSenseInterval", 10, 2, 100);
        survivorMemoryTicks = BUILDER.comment("How long a survivor remembers where it last saw a threat.").defineInRange("survivorMemoryTicks", 200, 20, 1200);
        enableSurvivorHearing = BUILDER.comment("Survivors investigate the same noise pings zombies hear.").define("enableSurvivorHearing", true);
        survivorHearRadius = BUILDER.comment("How far a survivor notices a noise ping.").defineInRange("survivorHearRadius", 24, 4, 64);
        survivorInvestigateLinger = BUILDER.comment("Ticks a survivor searches a spot before giving up.").defineInRange("survivorInvestigateLinger", 60, 10, 400);
        enableSurvivorSleep = BUILDER.comment("Survivors sleep in nearby beds at night and wake on daylight or danger.").define("enableSurvivorSleep", true);
        survivorBedSearchRadius = BUILDER.comment("How far a survivor looks for a bed.").defineInRange("survivorBedSearchRadius", 8, 2, 24);
        survivorWakeRadius = BUILDER.comment("A zombie this close wakes a sleeping survivor.").defineInRange("survivorWakeRadius", 8.0, 2.0, 32.0);
        survivorTargetLockTicks = BUILDER.comment("Ticks a survivor commits to its current target before it may switch. Stops gun carriers twitching between threats.").defineInRange("survivorTargetLockTicks", 60, 0, 400);
        
        BUILDER.push("Ambience");
        enableSurvivorHunting = BUILDER.comment("Idle non-bandit survivors hunt animals for food and collect the drops.").define("enableSurvivorHunting", true);
        survivorHuntRadius = BUILDER.comment("How far a survivor looks for animals to hunt.").defineInRange("survivorHuntRadius", 12, 4, 32);
        survivorHuntCooldown = BUILDER.comment("Ticks between hunts.").defineInRange("survivorHuntCooldown", 200, 40, 1200);
        enableSurvivorFishing = BUILDER.comment("Survivors fish at water edges, catch fish over time, and bolt when zombies approach.").define("enableSurvivorFishing", true);
        survivorFishRadius = BUILDER.comment("How far a survivor looks for water to fish at.").defineInRange("survivorFishRadius", 8, 2, 24);
        survivorFishCatchTicks = BUILDER.comment("Ticks between fish catches while fishing.").defineInRange("survivorFishCatchTicks", 200, 40, 1200);
        enableBanditPickpocket = BUILDER.comment("Bandits steal an item from the player when they land a melee hit.").define("enableBanditPickpocket", true);
        banditPickpocketChance = BUILDER.comment("Chance per bandit hit to steal an item.").defineInRange("banditPickpocketChance", 0.25, 0.0, 1.0);
        BUILDER.pop();
        
        BUILDER.pop();
        
        

        BUILDER.push("Zombie Intelligence");
        smartAiMode = BUILDER.comment("Master switch for advanced AI: ladder climbing, gap finding, weak point hunting, piling.", "Adds CPU load, mostly while zombies are stuck. Disable on low end devices if big hordes lag.").define("smartAiMode", true);

        BUILDER.push("Smell and Thieves");
        enableFoodScent = BUILDER.comment("Zombies smell food in containers and campfires and walk toward it while they have no target.").define("enableFoodScent", true);
        scentRadius = BUILDER.comment("How far a zombie can smell food. Keep at or below 64 (the purge radius).").defineInRange("scentRadius", 32, 8, 64);
        scentScanInterval = BUILDER.comment("Ticks between scent scans around players. 60 = every 3 seconds.").defineInRange("scentScanInterval", 60, 20, 200);
        scentLingerTicks = BUILDER.comment("How long a smell lingers after the food or nearby player is gone. 600 = 30 seconds.").defineInRange("scentLingerTicks", 600, 0, 12000);
        scentWalkSpeed = BUILDER.comment("Speed multiplier while following a smell. 1.0 = normal walking speed.").defineInRange("scentWalkSpeed", 1.0, 0.1, 1.5);
        enableThiefMode = BUILDER.comment("Zombies that reach food steal it into their hands and scatter the rest.").define("enableThiefMode", true);
        thiefRummageTicks = BUILDER.comment("Ticks a zombie must stand next to food before stealing. 60 = 3 seconds.").defineInRange("thiefRummageTicks", 60, 10, 400);
        thiefBreakFurnace = BUILDER.comment("Also break the container after robbing it. Only when mobGriefing is on.").define("thiefBreakFurnace", false);
        thiefRaidContainers = BUILDER.comment("Also steal from any container: chests, barrels, shulkers, hoppers, modded inventories.").define("thiefRaidContainers", true);
        thiefEatFood = BUILDER.comment("Thieves eat stolen food on the spot. Killing them mid-meal drops what is left.").define("thiefEatFood", true);
        thiefEatIntervalTicks = BUILDER.comment("Ticks between each bite. 20 = 1 second.").defineInRange("thiefEatIntervalTicks", 20, 5, 400);
        thiefEatHeal = BUILDER.comment("Health restored per bite. 0 = no healing.").defineInRange("thiefEatHeal", 2.0, 0.0, 20.0);
        thiefEatMaxBites = BUILDER.comment("Maximum items eaten per visit before wandering off.").defineInRange("thiefEatMaxBites", 6, 1, 64);
        thiefFoodEffects = BUILDER.comment("Apply the food's own mob effects when eaten. Rotten food can poison them.").define("thiefFoodEffects", true);
        thiefEatDroppedFood = BUILDER.comment("Zombies also smell and pick up edible items dropped on the ground.").define("thiefEatDroppedFood", true);
        BUILDER.pop();

        BUILDER.push("Hearing and Noise");
        enableHearing = BUILDER.comment("Zombies hear player footsteps and loud actions and investigate them. Sneaking is silent.").define("enableHearing", true);
        noiseHearRadius = BUILDER.comment("How far a zombie can hear a noise. Keep at or below 64.").defineInRange("noiseHearRadius", 24, 8, 64);
        noiseWalkSpeed = BUILDER.comment("Speed multiplier while investigating a noise. 1.0 = normal walking speed.").defineInRange("noiseWalkSpeed", 1.0, 0.1, 1.5);
        noiseLingerTicks = BUILDER.comment("How long a noise stays investigable. 100 = 5 seconds.").defineInRange("noiseLingerTicks", 100, 20, 1200);
        noiseDecayPerSecond = BUILDER.comment("How fast the player noise meter drains per second.").defineInRange("noiseDecayPerSecond", 2.0, 0.1, 20.0);
        loudItemIds = BUILDER.comment("Item ids that make a loud noise when used, e.g. guns from any mod.").defineList("loudItemIds", List.of(), entry -> entry instanceof String);
        loudItemWeight = BUILDER.comment("Noise added by using a loud item.").defineInRange("loudItemWeight", 15.0, 1.0, 100.0);
        enableNoiseWarnings = BUILDER.comment("Show the escalating action bar noise warnings.").define("enableNoiseWarnings", false);
        noiseWarnings = BUILDER.comment("Action bar ladder, format: threshold|text|color. Thresholds 0-100 ascending.").defineList("noiseWarnings", List.of(
                "15|Shit, I messed up...|gray",
                "35|They're coming for me...|yellow",
                "55|I need to stay quiet|gold",
                "75|They know where I am|red",
                "90|RUN.|dark_red"), entry -> entry instanceof String);
        enableNoiseMeter = BUILDER.comment("Show the live microphone-style noise meter overlay.").define("enableNoiseMeter", true);
        noiseMeterPosition = BUILDER.comment("Where to draw the meter: bottom_left, bottom_right, top_left, top_right, top_center, bottom_center.").define("noiseMeterPosition", "bottom_left");
        BUILDER.pop();

        BUILDER.push("Horde Attraction");
        enableHordeAttraction = BUILDER.comment("Loud noises are heard farther, and investigating zombies signal nearby zombies.").define("enableHordeAttraction", true);
        hordeNoiseThreshold = BUILDER.comment("Noise weight that counts as loud. Explosions 25, horns 20, gunshots 15, doors 6.").defineInRange("hordeNoiseThreshold", 12.0, 1.0, 100.0);
        hordeHearRadius = BUILDER.comment("How far the loud noise itself is heard. Keep at or below 64.").defineInRange("hordeHearRadius", 48, 8, 64);
        hordeRelayRadius = BUILDER.comment("How far an investigating zombie's follow-me signal reaches.").defineInRange("hordeRelayRadius", 14, 4, 32);
        hordeMaxHops = BUILDER.comment("How many times the signal passes zombie to zombie. 0 = no chain reaction.").defineInRange("hordeMaxHops", 3, 0, 8);
        hordeLingerTicks = BUILDER.comment("How long loud noise and relay signals stay active. 200 = 10 seconds.").defineInRange("hordeLingerTicks", 200, 20, 1200);
        BUILDER.pop();

        BUILDER.push("Vision");
        enableFovVision = BUILDER.comment("Zombies only spot players inside their forward field of view. Sneaking behind them works.").define("enableFovVision", true);
        zombieFovDegrees = BUILDER.comment("Total horizontal vision cone in degrees. 110 = 55 each side.").defineInRange("zombieFovDegrees", 110, 30, 360);
        fovSeeRange = BUILDER.comment("Base sight range in blocks.").defineInRange("fovSeeRange", 30, 4, 64);
        fovSneakRangeMultiplier = BUILDER.comment("Sight range multiplier while the player sneaks.").defineInRange("fovSneakRangeMultiplier", 0.5, 0.1, 1.0);
        fovMemoryTicks = BUILDER.comment("How long a zombie stays aggroed after losing sight of you. 20 = 1 second, so entering a house calms them fast.").defineInRange("fovMemoryTicks", 20, 0, 1200);
        fovCloseRange = BUILDER.comment("Within this range a zombie senses you even from behind.").defineInRange("fovCloseRange", 2.5, 0.0, 8.0);
        seeThroughBlocks = BUILDER.comment("Blocks zombies can see through. Leading or trailing * wildcard supported.").defineList("seeThroughBlocks", List.of(
                "minecraft:glass",
                "minecraft:glass_pane",
                "minecraft:tinted_glass",
                "minecraft:*_stained_glass",
                "minecraft:*_stained_glass_pane",
                "minecraft:iron_bars",
                "*_fence",
                "*_fence_gate"), entry -> entry instanceof String);
        enableAlertPropagation = BUILDER.comment("When one zombie spots you, it alerts nearby zombies even if they are facing away.").define("enableAlertPropagation", true);
        alertRadius = BUILDER.comment("How far the alert reaches other zombies.").defineInRange("alertRadius", 12.0, 4.0, 32.0);
        nightLoseSightTicks = BUILDER.comment("How long a zombie stays aggroed after losing sight of you in the dark. Much shorter than daytime. 10 = half a second.").defineInRange("nightLoseSightTicks", 10, 0, 200);        
        BUILDER.pop();

        BUILDER.push("Last Known Position");
        enableLastKnownPosition = BUILDER.comment("When a zombie loses sight of you it walks to where it last saw you and searches there.").define("enableLastKnownPosition", true);
        lkpMemoryTicks = BUILDER.comment("How long after the last sighting it still bothers checking. 200 = 10 seconds.").defineInRange("lkpMemoryTicks", 200, 20, 1200);
        lkpWalkSpeed = BUILDER.comment("Speed multiplier while heading to the last known position. 1.0 = normal walking speed.").defineInRange("lkpWalkSpeed", 1.0, 0.1, 1.5);
        lkpSearchTicks = BUILDER.comment("How long it looks around the spot before giving up. 60 = 3 seconds.").defineInRange("lkpSearchTicks", 60, 0, 400);
        lkpSearchRadius = BUILDER.comment("How far it will walk to a last known position. Keep at or below 64.").defineInRange("lkpSearchRadius", 48, 8, 64);
        BUILDER.pop();

        BUILDER.push("Light Investigation");
        enableLightInvestigation = BUILDER.comment("Zombies notice artificial light and investigate it. Sunlight never counts.").define("enableLightInvestigation", true);
        lightOnlyAtNight = BUILDER.comment("Only investigate lights at night.").define("lightOnlyAtNight", true);
        lightScanInterval = BUILDER.comment("Ticks between light scans around players. 60 = every 3 seconds.").defineInRange("lightScanInterval", 60, 20, 200);
        lightRadius = BUILDER.comment("Horizontal scan radius. Keep at or below 64.").defineInRange("lightRadius", 24, 8, 64);
        lightMinLevel = BUILDER.comment("Minimum block light level that counts as noticeable.").defineInRange("lightMinLevel", 12, 1, 15);
        lightLingerTicks = BUILDER.comment("How long a light stays investigable after it goes out. 200 = 10 seconds.").defineInRange("lightLingerTicks", 200, 20, 1200);
        lightBlocks = BUILDER.comment("Blocks that count as light sources. Leading or trailing * wildcard supported.").defineList("lightBlocks", List.of(
                "*_torch",
                "*_lantern",
                "*_campfire",
                "minecraft:jack_o_lantern",
                "minecraft:glowstone",
                "minecraft:sea_lantern",
                "minecraft:shroomlight",
                "minecraft:redstone_lamp",
                "*_light"), entry -> entry instanceof String);
        lightStareTicks = BUILDER.comment("Ticks a zombie stares at a light before losing interest. 40 = 2 seconds.").defineInRange("lightStareTicks", 40, 5, 200);
        lightBoredomTicks = BUILDER.comment("After investigating a light, ticks before it cares about any light again.").defineInRange("lightBoredomTicks", 200, 0, 1200);
        lightRevisitTicks = BUILDER.comment("Ticks before a specific investigated light becomes interesting again.").defineInRange("lightRevisitTicks", 600, 0, 3600);
        lightWalkSpeed = BUILDER.comment("Speed multiplier while investigating a light. 1.0 = normal walking speed.").defineInRange("lightWalkSpeed", 1.0, 0.1, 1.5);
        BUILDER.pop();

        BUILDER.push("Migration");
        enableMigration = BUILDER.comment("Groups of idle zombies occasionally migrate instead of clustering in one spot.").define("enableMigration", true);
        migrationCheckInterval = BUILDER.comment("Ticks between migration rolls per player. 600 = 30 seconds.").defineInRange("migrationCheckInterval", 600, 100, 6000);
        migrationPopulationThreshold = BUILDER.comment("Minimum zombies within 64 blocks before migration can trigger.").defineInRange("migrationPopulationThreshold", 20, 5, 200);
        migrationBaseChance = BUILDER.comment("Chance per roll at threshold population. Scales up to 3x as population grows.").defineInRange("migrationBaseChance", 0.15, 0.0, 1.0);
        migrationDistance = BUILDER.comment("How far the group travels, in blocks.").defineInRange("migrationDistance", 48, 16, 96);
        migrationGroupRadius = BUILDER.comment("Radius around the leader used to recruit the group.").defineInRange("migrationGroupRadius", 24, 8, 64);
        migrationMaxGroupSize = BUILDER.comment("Maximum zombies pulled into one migration.").defineInRange("migrationMaxGroupSize", 25, 1, 200);
        migrationDurationTicks = BUILDER.comment("How long the waypoint stays active. Migrants ignore the distance purge during this.").defineInRange("migrationDurationTicks", 600, 100, 2400);
        migrationWalkSpeed = BUILDER.comment("Speed multiplier while migrating.").defineInRange("migrationWalkSpeed", 0.6, 0.1, 1.5);
        BUILDER.pop();

        BUILDER.push("Obstacles and Breaking");
        enableObstacleHandling = BUILDER.comment("Zombies try alternate routes when blocked and break listed blocks as a last resort.").define("enableObstacleHandling", true);
        obstacleBreakBlocks = BUILDER.comment("Blocks zombies may break. Leading or trailing * wildcard supported. Requires mobGriefing.").defineList("obstacleBreakBlocks", List.of(
                "*_door",
                "*_fence",
                "*_fence_gate",
                "minecraft:glass",
                "minecraft:glass_pane",
                "minecraft:*_stained_glass",
                "minecraft:*_stained_glass_pane"), entry -> entry instanceof String);
        obstacleBreakTicks = BUILDER.comment("Ticks to break through a block. 60 = 3 seconds of visible cracking.").defineInRange("obstacleBreakTicks", 60, 10, 600);
        obstacleStuckTicks = BUILDER.comment("Ticks without progress before a zombie counts as stuck. 20 = 1 second.").defineInRange("obstacleStuckTicks", 20, 5, 200);
        obstacleSearchRadius = BUILDER.comment("Radius used when picking an alternate waypoint.").defineInRange("obstacleSearchRadius", 4, 1, 16);
        obstacleMaxAttempts = BUILDER.comment("Alternate waypoints to try before breaking through.").defineInRange("obstacleMaxAttempts", 3, 0, 32);
        smartWeakPointRadius = BUILDER.comment("How far around a stuck zombie to search for weak points like doors and glass.").defineInRange("smartWeakPointRadius", 6, 2, 16);
        enableLadderClimbing = BUILDER.comment("Zombies climb ladders and vines when their target is above them.").define("enableLadderClimbing", true);
        ladderSlipChance = BUILDER.comment("Chance per tick that a climbing zombie slips and slides.").defineInRange("ladderSlipChance", 0.03, 0.0, 0.5);
        BUILDER.pop();

        BUILDER.push("Piling");
        enablePiling = BUILDER.comment("Zombies pressed against each other get small upward kicks and crawl up one another. No leaping.").define("enablePiling", true);
        pileBoost = BUILDER.comment("Ceiling for the per-tick upward kick. 0.16 matches Enhanced Hordes. Babies get double.").defineInRange("pileBoost", 0.16, 0.02, 0.6);
        BUILDER.pop();

        BUILDER.push("Behavior Variants");
        enableVariants = BUILDER.comment("Random behavior variants: slow tanks, fast runners, angry sleepers.").define("enableVariants", true);
        variantTankChance = BUILDER.comment("Chance a zombie is a tank: very slow, huge health, weak hits, hard to push.").defineInRange("variantTankChance", 0.08, 0.0, 1.0);
        variantRunnerChance = BUILDER.comment("Chance a zombie is a runner: faster than walking, slower than your sprint.").defineInRange("variantRunnerChance", 0.12, 0.0, 1.0);
        variantAngryChance = BUILDER.comment("Chance a zombie is an angry sleeper: normal until loud noises enrage it.").defineInRange("variantAngryChance", 0.10, 0.0, 1.0);
        tankSpeedMultiplier = BUILDER.comment("Tank speed modifier. -0.55 means 45% of normal speed.").defineInRange("tankSpeedMultiplier", -0.55, -0.9, 0.0);
        tankHealthBonus = BUILDER.comment("Extra max health for tanks.").defineInRange("tankHealthBonus", 40.0, 0.0, 200.0);
        tankDamageMultiplier = BUILDER.comment("Tank damage modifier. -0.6 means 40% of normal damage.").defineInRange("tankDamageMultiplier", -0.6, -1.0, 0.0);
        tankKnockbackResistance = BUILDER.comment("Tank knockback resistance. 1.0 = immune.").defineInRange("tankKnockbackResistance", 0.7, 0.0, 1.0);
        runnerSpeedMultiplier = BUILDER.comment("Runner speed bonus. 0.15 = 15% faster than a normal zombie.").defineInRange("runnerSpeedMultiplier", 0.15, 0.0, 1.0);
        BUILDER.pop();

        BUILDER.push("Anger");
        enableAngryZombies = BUILDER.comment("Angry sleepers enrage after enough loud noises nearby, permanently gaining speed and damage.").define("enableAngryZombies", true);
        angerNoiseThreshold = BUILDER.comment("Noise weight that counts toward anger. 6 = doors, breaking, gunshots and up.").defineInRange("angerNoiseThreshold", 6.0, 1.0, 100.0);
        angerRadius = BUILDER.comment("How far around a noise angry sleepers can hear it.").defineInRange("angerRadius", 16, 4, 64);
        angerNoisesToEnrage = BUILDER.comment("How many loud noises it takes to enrage a sleeper.").defineInRange("angerNoisesToEnrage", 3, 1, 20);
        angerSpeedBoost = BUILDER.comment("Speed bonus when enraged. 0.25 puts them around your sprint speed.").defineInRange("angerSpeedBoost", 0.25, 0.0, 1.0);
        angerDamageBoost = BUILDER.comment("Damage bonus when enraged. 0.6 = 160% of normal damage.").defineInRange("angerDamageBoost", 0.6, 0.0, 3.0);
        BUILDER.pop();

        BUILDER.push("Weather and Darkness");
        enableWeatherEffects = BUILDER.comment("Rain muffles sound and shortens sight, lightning attracts hordes, darkness hides you at night.").define("enableWeatherEffects", true);
        rainNoiseMuffle = BUILDER.comment("Multiplier on your noise weight and zombie hearing radius while it rains.").defineInRange("rainNoiseMuffle", 0.4, 0.0, 1.0);
        rainVisionMultiplier = BUILDER.comment("Zombie sight range multiplier while it rains.").defineInRange("rainVisionMultiplier", 0.5, 0.1, 1.0);
        nightLightThreshold = BUILDER.comment("At night, zombies only see you if the BLOCK light at your position is above this. Moonlight does not count - only torches, lamps, fire. 0 = any artificial light reveals you.").defineInRange("nightLightThreshold", 5, 0, 15);
        thunderNoiseWeight = BUILDER.comment("Noise weight of a lightning strike. Loud enough to trigger horde attraction.").defineInRange("thunderNoiseWeight", 40.0, 10.0, 100.0);
        BUILDER.pop();

        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
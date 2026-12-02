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

    static {
        BUILDER.push("Phase 1 - Realistic Spawning");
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

        BUILDER.push("Phase 2 - Evolving Zombies");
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

        BUILDER.push("Phase 3 - Blood Moons");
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

        BUILDER.push("Phase 4 - Archetypes");
        enableArchetypeEquipment = BUILDER.comment("Master switch for the occupation archetype equipment system. Loadouts live in config/hza_archetypes.json.").define("enableArchetypeEquipment", true);
        archetypeDropChance = BUILDER.comment("Drop chance for equipment placed by the archetype system.").defineInRange("archetypeDropChance", 0.35, 0.0, 1.0);
        archetypeDebugLogging = BUILDER.comment("Logs every archetype roll and any item ids missing from the registry.").define("enableArchetypeDebugLogging", false);
        BUILDER.pop();

        BUILDER.push("Phase 5 - Food Scent and Thieves");
        enableFoodScent = BUILDER.comment("Zombies smell food in furnaces, smokers, blast furnaces and campfires, and slowly walk toward it while they have no target.").define("enableFoodScent", true);
        scentRadius = BUILDER.comment("How far a zombie can smell food. Keep at or below 64, since zombies farther than 64 blocks from players get purged.").defineInRange("scentRadius", 32, 8, 64);
        scentScanInterval = BUILDER.comment("Ticks between scent scans around players. 60 = every 3 seconds.").defineInRange("scentScanInterval", 60, 20, 200);
        scentLingerTicks = BUILDER.comment("How long a smell lingers after the food or the nearby player is gone. 600 = 30 seconds.").defineInRange("scentLingerTicks", 600, 0, 12000);
        scentWalkSpeed = BUILDER.comment("Movement speed multiplier while following a smell. Normal chase speed is unaffected.").defineInRange("scentWalkSpeed", 0.5, 0.1, 1.5);
        enableThiefMode = BUILDER.comment("Zombies that reach the food steal it into their hands (always dropped on death) and scatter the rest.").define("enableThiefMode", true);
        thiefRummageTicks = BUILDER.comment("Ticks a zombie must stand next to the food before stealing. 60 = 3 seconds.").defineInRange("thiefRummageTicks", 60, 10, 400);
        thiefBreakFurnace = BUILDER.comment("Also break the container after robbing it. Off by default now that thieves eat the food instead. Only happens when mobGriefing is on.").define("thiefBreakFurnace", false);
        thiefRaidContainers = BUILDER.comment("Also steal food from any container: chests, barrels, shulkers, hoppers, and modded inventories, not just cooking blocks.").define("thiefRaidContainers", true);
        thiefEatFood = BUILDER.comment("Thieves eat the stolen food on the spot instead of just carrying it. Killing them mid-meal drops whatever is left.").define("thiefEatFood", true);
        thiefEatIntervalTicks = BUILDER.comment("Ticks between each bite. 20 = 1 second.").defineInRange("thiefEatIntervalTicks", 20, 5, 400);
        thiefEatHeal = BUILDER.comment("Health restored per bite. 0 = no healing.").defineInRange("thiefEatHeal", 2.0, 0.0, 20.0);
        thiefEatMaxBites = BUILDER.comment("Maximum items a zombie eats per visit before wandering off. Stops them camping on a full stack forever.").defineInRange("thiefEatMaxBites", 6, 1, 64);
        thiefFoodEffects = BUILDER.comment("Apply the food's own mob effects when zombies eat it, using vanilla probabilities. Rotten food can poison them.").define("thiefFoodEffects", true);
        thiefEatDroppedFood = BUILDER.comment("Zombies also smell and pick up edible items dropped on the ground.").define("thiefEatDroppedFood", true);
        BUILDER.pop();
        
        BUILDER.push("Phase 6 - Field of View");
        enableFovVision = BUILDER.comment("Zombies only spot players inside their forward field of view. Sneaking up behind them works.").define("enableFovVision", true);
        zombieFovDegrees = BUILDER.comment("Total horizontal vision cone in degrees. 110 = 55 degrees each side.").defineInRange("zombieFovDegrees", 110, 30, 360);
        fovSeeRange = BUILDER.comment("Base sight range in blocks.").defineInRange("fovSeeRange", 30, 4, 64);
        fovSneakRangeMultiplier = BUILDER.comment("Sight range multiplier while the player sneaks.").defineInRange("fovSneakRangeMultiplier", 0.5, 0.1, 1.0);
        fovMemoryTicks = BUILDER.comment("How long a zombie remembers a spotted player after losing sight. 100 = 5 seconds.").defineInRange("fovMemoryTicks", 100, 0, 1200);
        fovCloseRange = BUILDER.comment("Within this range a zombie senses you even from behind.").defineInRange("fovCloseRange", 2.5, 0.0, 8.0);
        seeThroughBlocks = BUILDER.comment("Blocks zombies can see through. Supports a leading or trailing * wildcard.", "Vanilla mobs cannot see through glass; this makes windows actually work.").defineList("seeThroughBlocks", List.of(
                "minecraft:glass",
                "minecraft:glass_pane",
                "minecraft:tinted_glass",
                "minecraft:*_stained_glass",
                "minecraft:*_stained_glass_pane",
                "minecraft:iron_bars"), entry -> entry instanceof String);
        BUILDER.pop();
        
        BUILDER.push("Phase 7 - Hearing and Noise");
        enableNoiseMeter = BUILDER.comment("Show the live microphone-style noise meter overlay on the screen.").define("enableNoiseMeter", true);
        noiseMeterPosition = BUILDER.comment("Where to draw the noise meter. Options: bottom_left, bottom_right, top_left, top_right, top_center, bottom_center.").define("noiseMeterPosition", "bottom_left");
        enableNoiseWarnings = BUILDER.comment("Show the escalating action bar noise warnings. Disabled by default while the pacing is reworked.").define("enableNoiseWarnings", false);
        enableHearing = BUILDER.comment("Zombies hear player footsteps and loud actions, and slowly investigate the noise. Sneaking is silent.").define("enableHearing", true);
        noiseHearRadius = BUILDER.comment("How far a zombie can hear a noise. Keep at or below 64 (the purge radius).").defineInRange("noiseHearRadius", 24, 8, 64);
        noiseWalkSpeed = BUILDER.comment("Movement speed multiplier while investigating a noise.").defineInRange("noiseWalkSpeed", 0.5, 0.1, 1.5);
        noiseLingerTicks = BUILDER.comment("How long a noise stays investigable after it happens. 100 = 5 seconds.").defineInRange("noiseLingerTicks", 100, 20, 1200);
        noiseDecayPerSecond = BUILDER.comment("How fast the player noise meter drains per second.").defineInRange("noiseDecayPerSecond", 2.0, 0.1, 20.0);
        noiseWarnings = BUILDER.comment("Action bar warning ladder, format: threshold|text|color.", "Thresholds 0-100 on the noise meter, ascending. Color = preset name (gray, yellow, gold, red, dark_red) or hex.", "Below the first threshold nothing is shown.").defineList("noiseWarnings", List.of(
                "15|Shit, I messed up...|gray",
                "35|They're coming for me...|yellow",
                "55|I need to stay quiet|gold",
                "75|They know where I am|red",
                "90|RUN.|dark_red"), entry -> entry instanceof String);
        loudItemIds = BUILDER.comment("Item ids that make a loud noise when used (right-click), e.g. guns from any mod.", "Example: \"tacz:ak47\". Empty by default.").defineList("loudItemIds", List.of(), entry -> entry instanceof String);
        loudItemWeight = BUILDER.comment("Noise added by using a loud item.").defineInRange("loudItemWeight", 15.0, 1.0, 100.0);
        BUILDER.pop();
        
        BUILDER.push("Phase 8 - Last Known Position");
        enableLastKnownPosition = BUILDER.comment("When a zombie loses sight of a player, it walks to the spot where it last saw them and searches there before giving up.").define("enableLastKnownPosition", true);
        lkpMemoryTicks = BUILDER.comment("How long after the last sighting the zombie still bothers checking that spot. 200 = 10 seconds.").defineInRange("lkpMemoryTicks", 200, 20, 1200);
        lkpWalkSpeed = BUILDER.comment("Speed multiplier while heading to the last known position. Faster than investigating a noise, slower than a real chase.").defineInRange("lkpWalkSpeed", 0.8, 0.1, 1.5);
        lkpSearchTicks = BUILDER.comment("How long the zombie looks around the spot before giving up. 60 = 3 seconds.").defineInRange("lkpSearchTicks", 60, 0, 400);
        lkpSearchRadius = BUILDER.comment("How far the zombie will bother walking to a last known position. Keep at or below 64 (the purge radius).").defineInRange("lkpSearchRadius", 48, 8, 64);
        BUILDER.pop();
        
        BUILDER.push("Phase 9 - Horde Attraction");
        enableHordeAttraction = BUILDER.comment("Loud noises are heard farther, and zombies investigating them signal nearby zombies, converging as a group.").define("enableHordeAttraction", true);
        hordeNoiseThreshold = BUILDER.comment("Noise weight that counts as loud. Explosions 25, goat horns 20, gunshots 15, block breaking 8, doors 6.").defineInRange("hordeNoiseThreshold", 12.0, 1.0, 100.0);
        hordeHearRadius = BUILDER.comment("How far the loud noise itself is heard. Keep at or below 64 (the purge radius).").defineInRange("hordeHearRadius", 48, 8, 64);
        hordeRelayRadius = BUILDER.comment("How far an investigating zombie's follow-me signal reaches other zombies.").defineInRange("hordeRelayRadius", 14, 4, 32);
        hordeMaxHops = BUILDER.comment("How many times the signal can pass zombie to zombie. 0 = loud noise only, no chain reaction.").defineInRange("hordeMaxHops", 3, 0, 8);
        hordeLingerTicks = BUILDER.comment("How long loud noise and relay signals stay active. 200 = 10 seconds.").defineInRange("hordeLingerTicks", 200, 20, 1200);
        BUILDER.pop();
        
        BUILDER.push("Phase 10 - Migration");
        enableMigration = BUILDER.comment("Groups of idle zombies occasionally migrate to a new location instead of clustering in one spot.").define("enableMigration", true);
        migrationCheckInterval = BUILDER.comment("Ticks between migration rolls per player. 600 = 30 seconds.").defineInRange("migrationCheckInterval", 600, 100, 6000);
        migrationPopulationThreshold = BUILDER.comment("Minimum zombies within 64 blocks of a player before migration can trigger.").defineInRange("migrationPopulationThreshold", 20, 5, 200);
        migrationBaseChance = BUILDER.comment("Chance per roll at the threshold population. Scales up to 3x as the population grows past it.").defineInRange("migrationBaseChance", 0.15, 0.0, 1.0);
        migrationDistance = BUILDER.comment("How far the group travels, in blocks.").defineInRange("migrationDistance", 48, 16, 96);
        migrationGroupRadius = BUILDER.comment("Radius around the leader used to recruit the migrating group.").defineInRange("migrationGroupRadius", 24, 8, 64);
        migrationMaxGroupSize = BUILDER.comment("Maximum zombies pulled into a single migration.").defineInRange("migrationMaxGroupSize", 25, 1, 200);
        migrationDurationTicks = BUILDER.comment("How long the waypoint stays active. Migrants are exempt from the distance purge during this window. 600 = 30 seconds.").defineInRange("migrationDurationTicks", 600, 100, 2400);
        migrationWalkSpeed = BUILDER.comment("Speed multiplier while migrating.").defineInRange("migrationWalkSpeed", 0.6, 0.1, 1.5);
        BUILDER.pop();
        
        BUILDER.push("Phase 11 - Obstacle Handling");
        enableObstacleHandling = BUILDER.comment("Zombies try alternate routes when blocked, and slowly break through listed blocks as a last resort.").define("enableObstacleHandling", true);
        obstacleBreakBlocks = BUILDER.comment("Blocks zombies may break when stuck. Supports a leading or trailing * wildcard.", "Defaults cover all vanilla doors plus glass and glass panes. Trapdoors are excluded.", "Breaking only happens when the mobGriefing gamerule is on.").defineList("obstacleBreakBlocks", List.of(
                "*_door",
                "minecraft:glass",
                "minecraft:glass_pane",
                "minecraft:*_stained_glass",
                "minecraft:*_stained_glass_pane"), entry -> entry instanceof String);
        obstacleBreakTicks = BUILDER.comment("Ticks to break through a block. 60 = 3 seconds of visible cracking.").defineInRange("obstacleBreakTicks", 60, 10, 600);
        obstacleStuckTicks = BUILDER.comment("Ticks without moving before a zombie counts as stuck. 40 = 2 seconds.").defineInRange("obstacleStuckTicks", 40, 10, 200);
        obstacleSearchRadius = BUILDER.comment("Radius used when picking an alternate waypoint around an obstacle.").defineInRange("obstacleSearchRadius", 4, 1, 16);
        obstacleMaxAttempts = BUILDER.comment("Alternate waypoints to try before giving up and breaking through.").defineInRange("obstacleMaxAttempts", 6, 0, 32);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
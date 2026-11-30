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
    
    public static final ForgeConfigSpec.BooleanValue zombiesBurnInSunlight;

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
        evolvedZombieWeapons = BUILDER.comment("Item IDs that evolved zombies can hold, for example \"apocalypsenow:crowbar\".", "IDs from mods that are not installed are skipped safely. Empty list means bare hands.").defineList("evolvedZombieWeapons", List.of(), entry -> entry instanceof String);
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
        zombiesBurnInSunlight = BUILDER.comment("If false, zombies never catch fire from sunlight. They still burn from lava, fire, flint and steel, and other heat sources.").define("zombiesBurnInSunlight", false);
        suppressModZombieSpawns = BUILDER.comment("If true, natural spawns of entity types matching suppressedEntityIds are cancelled. Spawn eggs and commands still work.").define("suppressModZombieSpawns", true);
        suppressedEntityIds = BUILDER.comment("Entity type ids, or prefixes ending in *, that must not spawn naturally.").defineList("suppressedEntityIds", List.of(
                "apocalypsenow:walker_*",
                "apocalypsenow:runner_*",
                "apocalypsenow:horde_*",
                "apocalypsenow:looter_*",
                "apocalypsenow:crawler_*",
                "apocalypsenow:hunter*",
                "apocalypsenow:cannibal*",
                "apocalypsenow:soldier*",
                "apocalypsenow:military_*"), entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.push("Phase 4 - Archetypes");
        enableArchetypeEquipment = BUILDER.comment("Master switch for the occupation archetype equipment system. Loadouts live in config/hza_archetypes.json.").define("enableArchetypeEquipment", true);
        archetypeDropChance = BUILDER.comment("Drop chance for equipment placed by the archetype system.").defineInRange("archetypeDropChance", 0.35, 0.0, 1.0);
        archetypeDebugLogging = BUILDER.comment("Logs every archetype roll and any item ids missing from the registry.").define("enableArchetypeDebugLogging", false);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
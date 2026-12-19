<div align="center">

# 🧟 HZA — Hanzzz's Zombie Apocalypse

**Turn your Minecraft world into a living, breathing zombie apocalypse.**

[![Minecraft Version](https://img.shields.io/badge/Minecraft-1.20.1-brightgreen)](https://www.minecraft.net/)
[![Forge](https://img.shields.io/badge/Forge-47.4.16-orange)](https://files.minecraftforge.net/)
[![License](https://img.shields.io/badge/License-GPLv3-blue)](LICENSE)
[![Version](https://img.shields.io/badge/Version-0.0.8-purple)]()

</div>

---

## 🎮 Overview

HZA transforms the Overworld into a progressive zombie apocalypse. Zombies evolve daily, blood moons bring nightmare hordes, and survivors fight for their lives alongside — or against — you. Every system is deeply configurable so you can tune the experience from "vanilla+" to "brutal survival horror."

---

## ✨ Core Features

### 🌙 Blood Moon Events
- **Scheduled terror**: Every *N* days (default 7), the blood moon rises at night
- **Visual overhaul**: Red fog, screen tint, custom sky — fully client-side configurable
- **Triple spawns**: 3× zombie spawns with massive stat buffs
- **Announcements**: Big screen titles or chat messages (your choice)

### 📈 Evolving Horde
| Day Progression | Effect |
|-----------------|--------|
| **Phase 1** (Days 1–6) | Vanilla-like zombies, base population cap |
| **Phase 2** (Day 7+) | Daily stat gains: +speed, +damage, +health |
| **Population Growth** | Cap increases per day (configurable ceiling) |
| **Weapon Drops** | Evolved zombies spawn with modded weapons |

### 🧠 Zombie Intelligence (11 Modular AI Systems)
Each system is independently toggleable and finely tunable:

| AI Module | Description |
|-----------|-------------|
| **Scent & Thieves** | Smell food in containers/campfires, steal and eat it |
| **Hearing & Noise** | Investigate footsteps, breaking, gunshots; player noise meter |
| **Horde Attraction** | Loud noises relay through zombie chains (configurable hops) |
| **Field of View** | Forward vision cone; sneaking works; glass/fences see-through |
| **Last Known Position** | Walk to where they last saw you, search the area |
| **Light Investigation** | Notice artificial lights at night (torches, lanterns, campfires) |
| **Migration** | Idle groups migrate to prevent clustering |
| **Obstacle Handling** | Pathfind around blocks, break doors/glass/fences as last resort |
| **Ladder Climbing** | Climb ladders/vines when target is above |
| **Piling** | Zombies stack to reach elevated targets |
| **Behavior Variants** | Random tank/runner/angry variants with unique stats |

### 👥 Survivor NPCs
Survivors aren't decoration — they're full NPCs with faction AI, inventory, and progression.

| Feature | Details |
|---------|---------|
| **Factions** | Civilian • Bandit • Military (hostile relations) |
| **Recruitment** | Right-click non-bandits to recruit (configurable chance) |
| **Equipment** | TACZ guns, melee weapons, Faz Roleplay Clothes outfits |
| **Behaviors** | Follow, guard, hunt, fish, chop trees, barricade, break blocks, sleep, investigate, raid, pickpocket |
| **Downed State** | Incapacitated instead of dead — lootable, may convert to zombie |
| **Inventory** | 27-slot stash accessible when downed |
| **Groups** | Form persistent groups; shared aggro; mutual recruitment |

---

## 🔧 Installation

### Requirements
- **Minecraft 1.20.1**
- **Forge 47.4.16+**
- **Java 17**
- **Kotlin for Forge 4.11.0+** (required dependency)

### Required Mods
| Mod | Version | Purpose |
|-----|---------|---------|
| **Faz Roleplay Clothes+** | 2.4+ | Zombie & survivor outfits |
| **TACZ (Timeless & Classics Zero)** | Latest | Gun mechanics for survivors |
| **Hardcore Real Darkness** | Latest | Zombie vision at night |

### Optional Mods (Enhanced Content)

**Recommended for night gameplay:** [Hardcore True Darkness](https://www.curseforge.com/minecraft/mc-mods/hardcore-true-darkness) (Forge 1.20.1) makes nights truly dark. It pairs with HZA's night rule: in the dark, zombies only notice you close up unless you stand in a lit area or carry a light (`heldLightCounts`). Dynamic light mods such as Ryoamic Lights work with it, since HZA checks the item you hold on the server.
| Mod | Adds |
|-----|------|
| **Survivors Arsenal: Combat** | Weapons for evolved zombies |
| **Survivors Arsenal: Core** | Required for Combat |

### Install Steps
1. Install Forge 47.4.16+ for Minecraft 1.20.1
2. Place required mods in `mods/` folder
3. Place HZA jar in `mods/` folder
4. Launch — config generates at `config/hza-common.toml`

---

## ⚙️ Configuration

HZA exposes **150+ options** across 13 categories. Edit `config/hza-common.toml` or use Mod Menu.

### Key Categories

<details>
<summary><b>🌱 Spawning</b> — Day spawning, population caps, blood moon multipliers</summary>

```toml
[Spawning]
enableDaySpawning = true
daySpawnInterval = 120          # Ticks between spawn attempts
daySpawnChance = 0.5            # Per-attempt success chance
baseZombiesPerSpawn = 3         # Day 1 base count
maxZombiesPerPlayer = 50        # Base population cap (64-block radius)
spawnRange = 30                 # Max spawn distance from player
minSpawnDistance = 12           # Min spawn distance
maxBlockLightForSpawning = 0    # Light level limit (-1 = ignore)
requireOpenSkyForOverworldSpawns = true
```
</details>

<details>
<summary><b>📈 Evolving Zombies</b> — Daily stat growth, weapons, growth curves</summary>

```toml
[Evolving Zombies]
phase2StartDay = 7              # Day evolution begins
zombieGrowthStartDay = 2        # Day population growth begins
speedBoostPerDay = 0.02         # Multiplicative speed gain/day
damageBoostPerDay = 0.1         # Multiplicative damage gain/day
healthBoostPerDay = 2.0         # Additive health gain/day
zombiesAddedPerDay = 1          # Extra zombies per spawn per growth day
maxAdditionalZombies = 50       # Cap on extra zombies
populationGrowthPerDay = 2      # Extra population cap per growth day
maxPopulationGrowth = 150       # Hard ceiling on extra cap
evolvedZombieWeapons = [        # Items evolved zombies can hold
    "sa_combat:fire_axe",
    "sa_combat:baseball_bat"
]
```
</details>

<details>
<summary><b>🌙 Blood Moon</b> — Interval, multipliers, announcements, visuals</summary>

```toml
[Blood Moon]
bloodMoonIntervalDays = 7       # Every N days
bloodMoonSpeedMultiplier = 0.5  # Multiplicative speed during blood moon
bloodMoonDamageMultiplier = 0.5 # Multiplicative damage
bloodMoonHealthMultiplier = 0.5 # Multiplicative health
announceBloodMoons = true       # Master switch
bloodMoonAnnounceAsTitle = false # true = big title, false = chat
bloodMoonVisualIntensity = 1.0  # Client fog/tint strength (0–1)
```
</details>

<details>
<summary><b>🧠 Zombie Intelligence</b> — 11 toggleable AI modules</summary>

```toml
[Zombie Intelligence]
smartAiMode = true              # Master switch for advanced AI

# Scent & Thieves
enableFoodScent = true
scentRadius = 32
scentScanInterval = 60
scentLingerTicks = 600
scentWalkSpeed = 1.0
enableThiefMode = true
thiefRummageTicks = 60
thiefBreakFurnace = false
thiefRaidContainers = true
thiefEatFood = true
thiefEatIntervalTicks = 20
thiefEatHeal = 2.0
thiefEatMaxBites = 6
thiefFoodEffects = true
thiefEatDroppedFood = true

# Hearing & Noise
enableHearing = true
noiseHearRadius = 24
noiseWalkSpeed = 1.0
noiseLingerTicks = 100
noiseDecayPerSecond = 2.0
loudItemIds = []                # e.g. "tacz:ak47"
loudItemWeight = 15.0
enableNoiseWarnings = false
enableNoiseMeter = true
noiseMeterPosition = "bottom_left"

# Horde Attraction
enableHordeAttraction = true
hordeNoiseThreshold = 12.0
hordeHearRadius = 48
hordeRelayRadius = 14
hordeMaxHops = 3
hordeLingerTicks = 200

# Vision (FOV)
enableFovVision = true
zombieFovDegrees = 110
fovSeeRange = 30
fovSneakRangeMultiplier = 0.5
fovMemoryTicks = 20
fovCloseRange = 2.5
seeThroughBlocks = ["minecraft:glass", "*_fence", ...]
enableAlertPropagation = true
alertRadius = 12.0
nightLoseSightTicks = 10

# Last Known Position
enableLastKnownPosition = true
lkpMemoryTicks = 200
lkpWalkSpeed = 1.0
lkpSearchTicks = 60
lkpSearchRadius = 48

# Light Investigation
enableLightInvestigation = true
lightOnlyAtNight = true
lightScanInterval = 60
lightRadius = 24
lightMinLevel = 12
lightLingerTicks = 200
lightBlocks = ["*_torch", "*_lantern", "*_campfire", ...]
lightStareTicks = 40
lightBoredomTicks = 200
lightRevisitTicks = 600
lightWalkSpeed = 1.0

# Migration
enableMigration = true
migrationCheckInterval = 600
migrationPopulationThreshold = 20
migrationBaseChance = 0.15
migrationDistance = 48
migrationGroupRadius = 24
migrationMaxGroupSize = 25
migrationDurationTicks = 600
migrationWalkSpeed = 0.6

# Obstacles & Breaking
enableObstacleHandling = true
obstacleBreakBlocks = ["*_door", "*_fence", "minecraft:glass", ...]
obstacleBreakTicks = 60
obstacleStuckTicks = 20
obstacleSearchRadius = 4
obstacleMaxAttempts = 3
smartWeakPointRadius = 6
enableLadderClimbing = true
ladderSlipChance = 0.03

# Piling
enablePiling = true
pileBoost = 0.16

# Behavior Variants
enableVariants = true
variantTankChance = 0.08
variantRunnerChance = 0.12
variantAngryChance = 0.10
tankSpeedMultiplier = -0.55
tankHealthBonus = 40.0
tankDamageMultiplier = -0.6
tankKnockbackResistance = 0.7
runnerSpeedMultiplier = 0.15

# Anger (for angry variant)
enableAngryZombies = true
angerNoiseThreshold = 6.0
angerRadius = 16
angerNoisesToEnrage = 3
angerSpeedBoost = 0.25
angerDamageBoost = 0.6

# Weather & Darkness
enableWeatherEffects = true
rainNoiseMuffle = 0.4
rainVisionMultiplier = 0.5
nightLightThreshold = 5
thunderNoiseWeight = 40.0
```
</details>

<details>
<summary><b>👥 Survivors</b> — Spawning, groups, recruitment, behaviors, combat</summary>

```toml
[Survivors]
enableSurvivorSpawning = true
survivorSpawnInterval = 200
survivorSpawnChance = 0.3
survivorMaxPerPlayer = 6
survivorPurgeDistance = 96

# Groups & Factions
enableSurvivorGroups = true
survivorGroupChance = 0.15
survivorGroupRadius = 12
survivorGroupMax = 5
survivorGroupAggro = true
survivorBanditChance = 0.12
enableBanditRaiding = true
banditRaidCooldown = 80

# Conversion & Recruitment
enableSurvivorConversion = true
survivorConvertDelay = 200
enableSurvivorRecruitment = true
survivorRecruitChance = 0.5
enableSurvivorMutualRecruitment = true
survivorSoloChance = 0.25

# Intelligence
enableSurvivorBreaking = true
survivorBreakStuckTicks = 20
survivorBreakTicks = 40
enableSurvivorBarricade = true
survivorBarricadeCooldown = 60
enableSurvivorSenses = true
survivorSightRange = 24.0
survivorFovDegrees = 120
survivorSenseInterval = 10
survivorMemoryTicks = 200
enableSurvivorHearing = true
survivorHearRadius = 24
survivorInvestigateLinger = 60
enableSurvivorSleep = true
survivorBedSearchRadius = 8
survivorWakeRadius = 8.0
survivorTargetLockTicks = 60

# Ambience
enableSurvivorHunting = true
survivorHuntRadius = 12
survivorHuntCooldown = 200
enableSurvivorFishing = true
survivorFishRadius = 8
survivorFishCatchTicks = 200
enableBanditPickpocket = true
banditPickpocketChance = 0.25

# Combat
enableSurvivorGuns = true
survivorGunChance = 0.35
survivorGunFireInterval = 12

# Camp Guards
campGuardRadius = 16
enableCampGuards = true
campGuardCount = 2
campGuardStructures = ["hza:camp_structure"]

# Appearance
enableSurvivorClothing = true
survivorSkins = []              # Empty = auto-detect all skins
```
</details>

<details>
<summary><b>🎨 Archetypes & Clothing</b> — Occupation gear, civilian outfits, masks</summary>

```toml
[Clothing]
enableArchetypeEquipment = true
archetypeDropChance = 0.35
archetypeDebugLogging = false

[Zombie Outfits]
enableZombieClothing = true
zombieClothingChance = 0.35
zombieMaskChance = 0.15
clothingOverwriteArchetypes = false

[Survivor Appearance]
enableSurvivorClothing = true
survivorSkins = []
```
</details>

<details>
<summary><b>🛡️ Mod Zombie Suppression</b> — Replace other mods' zombies with HZA ones</summary>

```toml
[Mod Zombie Suppression]
suppressModZombieSpawns = true
suppressedEntityIds = []        # e.g. "othermod:custom_zombie", "modid:*"
```
</details>

---

## 🎯 Gameplay Tips

### Surviving the Early Days
- **Stay quiet**: Sneaking produces zero noise. Running, jumping, breaking blocks, and gunshots attract hordes.
- **Light discipline**: At night, zombies only see you if you're in artificial light (configurable threshold). Moonlight is safe.
- **Use rain**: Rain muffles your noise and reduces zombie vision range.
- **Barricade**: Place doors, fences, and glass — zombies break them slowly as a last resort.

### Blood Moon Preparation
- **Stock up** the day before: food, ammo, healing, blocks
- **Fortify**: Thick walls, iron doors, roof access
- **Avoid light**: Torches and lanterns attract investigators
- **Go underground**: Deep caves are safer than surface bases

### Working with Survivors
- **Recruit civilians** by right-clicking (50% base chance). Bandits and military cannot be recruited.
- **Give ammo** for TACZ guns — they'll pull from their stash
- **Trade gear**: Drop swords, tools, food — they'll pick up and use
- **Guard mode**: Recruited survivors follow and defend you
- **Camp guards** spawn at camp structures and defend the area

### Understanding Variants
| Variant | Traits | Counter |
|---------|--------|---------|
| **Normal** | Standard stats | Standard tactics |
| **Tank** | Slow, massive health, low damage, high knockback resistance | Kite, use high-DPS weapons, avoid melee |
| **Runner** | 15% faster than normal | Create distance, use ranged, funnel through doors |
| **Angry** | Normal until enraged by loud noises → permanent speed/damage boost | Stay quiet, avoid explosions/gunshots near them |

---

## 🛠️ Development

### Building from Source
```bash
# Requires Java 17, Gradle wrapper included
./gradlew build
# Output: build/libs/hza-0.0.8.jar
```

### Dev Environment
```bash
./gradlew genEclipseRuns   # Eclipse
./gradlew genIntellijRuns  # IntelliJ
./gradlew runClient        # Run client
./gradlew runServer        # Run server
./gradlew runData          # Generate data (structures, tags)
```

### Project Structure
```
src/main/kotlin/com/hanz/hza/
├── HZA.kt                      # Main mod entry
├── ai/                         # 13 zombie AI goal classes
├── archetype/                  # Occupation equipment system
├── client/                     # Blood moon visuals, noise meter, nametags
├── command/                    # /hza commands
├── compat/                     # TACZ integration
├── config/                     # Forge config spec (150+ options)
├── data/                       # Saved data (apocalypse state, structures)
├── entity/                     # SurvivorEntity + 18 goal classes
├── events/                     # ApocalypseEventManager, HordeManager, etc.
├── init/                       # Entity registration
└── network/                    # BloodMoonSyncMessage, NoiseSyncMessage
```

---

## 📜 License

**GPLv3** — See [LICENSE](LICENSE) for details.

You may:
- ✅ Use privately or on servers
- ✅ Modify and distribute modifications
- ✅ Include in modpacks (with attribution)

You must:
- 📄 Include license copy
- 🔗 Preserve source availability
- 📝 State significant changes

---

## 🙏 Credits & Acknowledgments

| Asset | Source |
|-------|--------|
| **Faz Roleplay Clothes+** | Clothing/outfit assets |
| **TACZ** | Gun mechanics & items |
| **Survivors Arsenal** | Optional weapon content |
| **Hardcore True Darkness** | Zombie visions |
| **ParchmentMC** | Parameter-name mappings |
| **Forge Community** | Modding platform & APIs |

---

## 🔗 Links

- **Issues & Suggestions**: [GitHub Issues](https://github.com/xzvince2/hza/issues)
- **Discord**: [Community Server](https://discord.gg/dBeHKZGAkf)
- **CurseForge**: [Project Page](https://www.curseforge.com/minecraft/mc-mods/hanzzzs-zombie-apocalypse)

---

<div align="center">

**Survive. Adapt. Overcome.**

*The horde is coming. Are you ready?*

</div>

package com.hanz.hza.events

import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.init.HzaSounds
import com.hanz.hza.data.ApocalypseSavedData
import com.hanz.hza.network.HzaNetwork
import com.hanz.hza.ai.ZombieScentGoal
import com.hanz.hza.ai.ZombieStairRouteGoal
import com.hanz.hza.ai.ZombieInvestigateGoal
import com.hanz.hza.ai.ZombieLastKnownPositionGoal
import com.hanz.hza.ai.ZombieMigrationGoal
import com.hanz.hza.ai.ZombieObstacleAssistGoal
import com.hanz.hza.ai.ZombieLightGoal
import com.hanz.hza.ai.VariantManager
import com.hanz.hza.entity.SurvivorEntity
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraftforge.common.util.FakePlayer
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.network.PacketDistributor
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.util.Locale
import java.util.UUID
import java.util.function.Predicate

class ApocalypseEventManager {

    private var spawnTickCounter = 0

    // Cached lookup for suppressedEntityIds (rebuilt only when the config list changes).
    private var suppressionSnapshot: List<String?>? = null
    private val suppressedExactIds: MutableSet<String> = HashSet()
    private val suppressedPrefixes: MutableList<String> = ArrayList()

    @SubscribeEvent
    fun onLevelTick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val level = event.level as? ServerLevel ?: return
        if (level.dimension() != Level.OVERWORLD) return

        val data = ApocalypseSavedData.get(level)

        val dayTime = level.dayTime
        val currentDay = (dayTime / 24000L).toInt()

        var dayChanged = false
        if (currentDay > data.lastDayTime) {
            data.daysElapsed += (currentDay - data.lastDayTime)
            data.lastDayTime = currentDay
            data.setDirty()
            dayChanged = true

            if (HZAModConfig.announceNewDay.get()) {
                broadcastDayTitle(level, data.daysElapsed + 1)
            }
        }

        updateBloodMoonState(level, data, currentDay)
        if (dayChanged) refreshEvolution(level, data)
        HordeManager.tick(level, data.bloodMoonActive, currentDay)

        spawnTickCounter++
        if (spawnTickCounter >= HZAModConfig.daySpawnInterval.get()) {
            spawnTickCounter = 0
            purgeDistantZombies(level)

            if (!HZAModConfig.enableDaySpawning.get()) return

            if (level.random.nextDouble() < HZAModConfig.daySpawnChance.get()) {
                val players = level.players()
                if (players.isNotEmpty()) {
                    val targetPlayer = players[level.random.nextInt(players.size)]
                    spawnCustomZombies(level, targetPlayer, data)
                }
            }
        }
    }

    private fun updateBloodMoonState(level: ServerLevel, data: ApocalypseSavedData, currentDay: Int) {
        val timeOfDay = level.dayTime % 24000L
        val night = timeOfDay >= 13000L && timeOfDay < 23000L
        val displayDay = data.daysElapsed + 1
        val scheduledDay = displayDay % HZAModConfig.bloodMoonIntervalDays.get() == 0
                && currentDay != data.suppressedDay
        val armed = data.forcedBloodMoon == 1 || scheduledDay
        val active = armed && night

        if (data.bloodMoonActive && !active) {
            data.forcedBloodMoon = -1
            data.suppressedDay = currentDay
        }

        if (active != data.bloodMoonActive) {
            data.bloodMoonActive = active
            data.setDirty()
            HzaNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), HzaNetwork.BloodMoonSyncMessage(active))

            if (active) {
                for (e in level.allEntities) {
                    if (e !is Zombie) continue
                    if (e.isDeadOrDying) continue
                    val healthBefore = e.health
                    val maxBefore = e.maxHealth
                    applyBloodMoonBuff(e)
                    reconcileHealth(e, healthBefore, maxBefore)
                }
            } else {
                stripBloodMoonBuffs(level)
            }
            if (HZAModConfig.announceBloodMoons.get()) {
                announceBloodMoon(level, active)
            }
        }
    }

    private fun announceBloodMoon(level: ServerLevel, active: Boolean) {
        val volume = HZAModConfig.eventSoundVolume.get().toFloat()
        if (active && volume > 0.0f) {
            for (player in level.players()) {
                level.playSound(null, player.x, player.y, player.z, HzaSounds.BLOOD_MOON_HOWL.get(), SoundSource.HOSTILE, volume, 1.0f)
            }
        }
        if (HZAModConfig.bloodMoonAnnounceAsTitle.get()) {
            if (active) {
                broadcastTitle(level, "BLOOD MOON", "Run.", ChatFormatting.RED, ChatFormatting.DARK_GRAY)
            }
            return
        }
        val message: Component = if (active)
            Component.literal("The bloodmoon is rising...").withStyle(ChatFormatting.DARK_RED)
        else
            Component.literal("The bloodmoon recedes.").withStyle(ChatFormatting.GRAY)
        for (player in level.players()) {
            player.sendSystemMessage(message)
        }
    }

    private fun broadcastDayTitle(level: ServerLevel, dayNumber: Int) {
        val lines: List<String> = HZAModConfig.daySubtitleLines.get()
        val subtitle: String = if (lines.isEmpty()) "You survived another day." else lines[level.random.nextInt(lines.size)]
        val titleColor = parseColor(HZAModConfig.dayTitleColor.get(), 0xFFFFFF)
        val subtitleColor = parseColor(HZAModConfig.daySubtitleColor.get(), 0xFFA500)
        for (player in level.players()) {
            player.connection.send(ClientboundSetTitlesAnimationPacket(10, 60, 20))
            player.connection.send(ClientboundSetTitleTextPacket(Component.literal("Day $dayNumber").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(titleColor)))))
            player.connection.send(ClientboundSetSubtitleTextPacket(Component.literal(subtitle).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(subtitleColor)))))
        }
    }

    private fun broadcastTitle(level: ServerLevel, title: String, subtitle: String, titleColor: ChatFormatting, subColor: ChatFormatting) {
        for (player in level.players()) {
            player.connection.send(ClientboundSetTitlesAnimationPacket(10, 60, 20))
            player.connection.send(ClientboundSetTitleTextPacket(Component.literal(title).withStyle(titleColor)))
            player.connection.send(ClientboundSetSubtitleTextPacket(Component.literal(subtitle).withStyle(subColor)))
        }
    }

    @SubscribeEvent
    fun onPlayerLogin(event: PlayerEvent.PlayerLoggedInEvent) {
        if (event.entity is FakePlayer) return
        val player = event.entity as? ServerPlayer ?: return
        val level = player.level() as? ServerLevel ?: return
        val data = ApocalypseSavedData.get(level)
        HzaNetwork.CHANNEL.send(PacketDistributor.PLAYER.with { player }, HzaNetwork.BloodMoonSyncMessage(data.bloodMoonActive))
    }

    private fun spawnCustomZombies(level: ServerLevel, player: ServerPlayer, data: ApocalypseSavedData) {
        val dayNumber = data.daysElapsed + 1
        val growthDays = Math.max(0, dayNumber - HZAModConfig.zombieGrowthStartDay.get() + 1)

        val populationCap = HZAModConfig.maxZombiesPerPlayer.get() +
                Math.min(growthDays * HZAModConfig.populationGrowthPerDay.get(), HZAModConfig.maxPopulationGrowth.get())

        val checkArea: AABB = player.boundingBox.inflate(POPULATION_RADIUS)
        val nearbyZombies: MutableList<Zombie> = level.getEntitiesOfClass(Zombie::class.java, checkArea)
        if (nearbyZombies.size >= populationCap) {
            return
        }

        val baseCount = HZAModConfig.baseZombiesPerSpawn.get()
        val extraZombies = Math.min(growthDays * HZAModConfig.zombiesAddedPerDay.get(), HZAModConfig.maxAdditionalZombies.get())
        var totalZombies = baseCount + extraZombies

        if (data.bloodMoonActive) totalZombies *= 3

        if (HZAModConfig.archetypeDebugLogging.get()) {
            LOGGER.info("[HZA] Spawn wave: day {} -> {} zombies (base {}, extra {}, cap {}, blood moon {})", dayNumber, totalZombies, baseCount, extraZombies, populationCap, data.bloodMoonActive)
        }

        val range = HZAModConfig.spawnRange.get()
        val hiddenOnly = HZAModConfig.requireHiddenSpawns.get()
        val hiddenMin = HZAModConfig.hiddenSpawnMinDistance.get()
        val minDist = if (hiddenOnly) Math.min(Math.max(HZAModConfig.minSpawnDistance.get(), hiddenMin), range - 1) else HZAModConfig.minSpawnDistance.get()
        val maxLight = HZAModConfig.maxBlockLightForSpawning.get()

        for (i in 0 until totalZombies) {
            if (nearbyZombies.size >= populationCap) break

            var attempts = 0
            var spawned = false
            while (attempts < (if (hiddenOnly) 16 else 10) && !spawned) {
                val angle = level.random.nextDouble() * 2 * Math.PI
                val distance = minDist + level.random.nextDouble() * (range - minDist)
                val x = (player.x + Math.cos(angle) * distance).toInt()
                val z = (player.z + Math.sin(angle) * distance).toInt()

                val spawnPos = findSurfaceBlock(level, x, z)
                if (spawnPos != null) {
                    if (HZAModConfig.requireOpenSkyForOverworldSpawns.get() && !level.canSeeSky(spawnPos)) {
                        attempts++
                        continue
                    }
                    if (hiddenOnly && (SpawnVisibility.isOnPlayerMadeSurface(level, spawnPos)
                                || !SpawnVisibility.isHidden(level, player, spawnPos, hiddenMin.toDouble()))) {
                        attempts++
                        continue
                    }
                    val blockLight = level.getBrightness(LightLayer.BLOCK, spawnPos)
                    if (maxLight == -1 || blockLight <= maxLight) {
                        val zombie = Zombie(EntityType.ZOMBIE, level)
                        zombie.moveTo(spawnPos.x + 0.5, spawnPos.y.toDouble(), spawnPos.z + 0.5, level.random.nextFloat() * 360f, 0f)
                        level.addFreshEntity(zombie)
                        nearbyZombies.add(zombie)
                        spawned = true
                    }
                }
                attempts++
            }
        }
    }

    private fun findSurfaceBlock(level: ServerLevel, x: Int, z: Int): BlockPos? {
        // Same scan as before, but the column's chunk is looked up once instead of once per block.
        // Falls back to the level-wide lookup (which may load the chunk) if the chunk isn't loaded.
        val chunk: LevelChunk? = level.chunkSource.getChunkNow(x shr 4, z shr 4)
        if (chunk == null) return findSurfaceBlockSlow(level, x, z)

        val mutable = BlockPos.MutableBlockPos(x, level.maxBuildHeight - 1, z)
        while (mutable.y > level.minBuildHeight) {
            val state: BlockState = chunk.getBlockState(mutable)
            if (state.isSolidRender(level, mutable)) {
                val above = mutable.above()
                if (level.getBlockState(above).isAir && level.getBlockState(above.above()).isAir) {
                    return above
                }
            }
            mutable.move(0, -1, 0)
        }
        return null
    }

    private fun findSurfaceBlockSlow(level: ServerLevel, x: Int, z: Int): BlockPos? {
        val mutable = BlockPos.MutableBlockPos(x, level.maxBuildHeight - 1, z)
        while (mutable.y > level.minBuildHeight) {
            val state: BlockState = level.getBlockState(mutable)
            if (state.isSolidRender(level, mutable)) {
                val above = mutable.above()
                if (level.getBlockState(above).isAir && level.getBlockState(above.above()).isAir) {
                    return above
                }
            }
            mutable.move(0, -1, 0)
        }
        return null
    }

    private fun purgeDistantZombies(level: ServerLevel) {
        val candidates: MutableList<Zombie> = ArrayList()
        for (e in level.allEntities) {
            if (e is Zombie) candidates.add(e)
        }
        for (zombie in candidates) {
            if (!zombie.persistentData.contains("hza_archetype")) continue
            if (zombie.isCustomNameVisible) zombie.isCustomNameVisible = false
            if (zombie.persistentData.getLong("hza_migrate_until") > level.gameTime) continue
            if (zombie.tickCount < 600) continue
            if (level.getNearestPlayer(zombie, POPULATION_RADIUS) == null) {
                zombie.discard()
            }
        }
    }

    @SubscribeEvent
    fun onZombieJoin(event: EntityJoinLevelEvent) {
        val zombie = event.entity as? Zombie ?: return
        val serverLevel = event.level as? ServerLevel ?: return

        if (zombie.persistentData.contains("hza_archetype") && zombie.isCustomNameVisible) {
            zombie.isCustomNameVisible = false
        }

        VariantManager.assign(zombie, serverLevel)
        if (HZAModConfig.enableFovVision.get()) {
            // Pathfinding range must cover how far they can see, or they spot you but cannot path to you.
            val follow = zombie.getAttribute(Attributes.FOLLOW_RANGE)
            if (follow != null && follow.baseValue < HZAModConfig.fovSeeRange.get()) {
                follow.baseValue = HZAModConfig.fovSeeRange.get().toDouble()
            }
        }
        zombie.goalSelector.addGoal(1, ZombieStairRouteGoal(zombie))
        zombie.goalSelector.addGoal(4, ZombieLastKnownPositionGoal(zombie))
        zombie.goalSelector.addGoal(5, ZombieScentGoal(zombie))
        zombie.goalSelector.addGoal(6, ZombieInvestigateGoal(zombie))
        zombie.goalSelector.addGoal(6, ZombieMigrationGoal(zombie))
        zombie.goalSelector.addGoal(6, ZombieLightGoal(zombie))
        zombie.targetSelector.addGoal(3, NearestAttackableTargetGoal(zombie, SurvivorEntity::class.java, true,
            Predicate<LivingEntity> { entity ->
                entity is SurvivorEntity
                        && (!entity.isDowned() || !entity.persistentData.getBoolean("hza_infected"))
            }))
        zombie.goalSelector.addGoal(7, ZombieObstacleAssistGoal(zombie))
        applyEvolution(zombie, serverLevel, ApocalypseSavedData.get(serverLevel))
    }

    private fun refreshEvolution(level: ServerLevel, data: ApocalypseSavedData) {
        for (e in level.allEntities) {
            if (e !is Zombie) continue
            applyEvolution(e, level, data)
        }
    }

    private fun applyEvolution(zombie: Zombie, level: ServerLevel, data: ApocalypseSavedData) {
        if (zombie.isDeadOrDying) return

        val daysPassed = evolutionDays(data)
        if (daysPassed <= 0 && !data.bloodMoonActive) {
            stripBloodMoonBuff(zombie)
            return
        }

        val healthBefore = zombie.health
        val maxBefore = zombie.maxHealth

        applyModifier(zombie, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_UUID, "HZA Speed Evolution", daysPassed * HZAModConfig.speedBoostPerDay.get(), AttributeModifier.Operation.MULTIPLY_BASE)
        applyModifier(zombie, Attributes.ATTACK_DAMAGE, DAMAGE_MODIFIER_UUID, "HZA Damage Evolution", daysPassed * HZAModConfig.damageBoostPerDay.get(), AttributeModifier.Operation.MULTIPLY_BASE)
        applyModifier(zombie, Attributes.MAX_HEALTH, HEALTH_MODIFIER_UUID, "HZA Health Evolution", daysPassed * HZAModConfig.healthBoostPerDay.get(), AttributeModifier.Operation.ADDITION)

        if (data.bloodMoonActive) {
            applyBloodMoonBuff(zombie)
        } else {
            stripBloodMoonBuff(zombie)
        }

        reconcileHealth(zombie, healthBefore, maxBefore)

        if (daysPassed >= 1 && zombie.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty) {
            val weapon = pickConfiguredWeapon(level)
            if (!weapon.isEmpty) {
                zombie.setItemSlot(EquipmentSlot.MAINHAND, weapon)
            }
        }
    }

    private fun reconcileHealth(zombie: Zombie, healthBefore: Float, maxBefore: Float) {
        val maxAfter = zombie.maxHealth
        val target = healthBefore + Math.max(0.0f, maxAfter - maxBefore)
        zombie.health = Math.min(target, maxAfter)
    }

    // Applies blood moon modifiers only; the caller reconciles health afterwards.
    private fun applyBloodMoonBuff(zombie: Zombie) {
        applyModifier(zombie, Attributes.MAX_HEALTH, BM_HEALTH_UUID, "hza_bloodmoon_health", 0.0, AttributeModifier.Operation.ADDITION)
        val bmHealth = zombie.maxHealth * HZAModConfig.bloodMoonHealthMultiplier.get()
        applyModifier(zombie, Attributes.MOVEMENT_SPEED, BM_SPEED_UUID, "hza_bloodmoon_speed", HZAModConfig.bloodMoonSpeedMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE)
        applyModifier(zombie, Attributes.ATTACK_DAMAGE, BM_DAMAGE_UUID, "hza_bloodmoon_damage", HZAModConfig.bloodMoonDamageMultiplier.get(), AttributeModifier.Operation.MULTIPLY_BASE)
        applyModifier(zombie, Attributes.MAX_HEALTH, BM_HEALTH_UUID, "hza_bloodmoon_health", bmHealth, AttributeModifier.Operation.ADDITION)
        zombie.persistentData.putBoolean("hza_bloodmoon_buff", true)
    }

    private fun stripBloodMoonBuffs(level: ServerLevel) {
        for (e in level.allEntities) {
            if (e !is Zombie) continue
            stripBloodMoonBuff(e)
        }
    }

    private fun stripBloodMoonBuff(zombie: Zombie) {
        val tag: CompoundTag = zombie.persistentData
        if (!tag.contains("hza_bloodmoon_buff")) return
        val attributes: Array<Attribute> = arrayOf(Attributes.MOVEMENT_SPEED, Attributes.ATTACK_DAMAGE, Attributes.MAX_HEALTH)
        for (attribute in attributes) {
            val instance = zombie.getAttribute(attribute) ?: continue
            for (modifier in ArrayList(instance.modifiers)) {
                if (modifier.name.startsWith("hza_bloodmoon")) {
                    instance.removeModifier(modifier.id)
                }
            }
        }
        tag.remove("hza_bloodmoon_buff")
        zombie.health = Math.min(zombie.health, zombie.maxHealth)
    }

    @SubscribeEvent
    fun onSuppressedEntityJoin(event: EntityJoinLevelEvent) {
        if (event.level.isClientSide) return
        val suppress = HZAModConfig.suppressModZombieSpawns.get()
        val debug = HZAModConfig.archetypeDebugLogging.get()
        // Fast exit: this handler fires for every entity join (items, XP, projectiles...).
        if (!suppress && !debug) return
        val id: ResourceLocation? = BuiltInRegistries.ENTITY_TYPE.getKey(event.entity.type)
        if (id == null) return
        val entityId = id.toString()
        if (debug && id.namespace != "minecraft") {
            LOGGER.info("[HZA] Mod entity joined: {}", entityId)
        }
        if (!suppress) return

        refreshSuppressionRules()
        var match = suppressedExactIds.contains(entityId)
        if (!match) {
            for (prefix in suppressedPrefixes) {
                if (entityId.startsWith(prefix)) {
                    match = true
                    break
                }
            }
        }
        if (match) {
            if (debug) LOGGER.info("[HZA] Suppressed spawn: {}", entityId)
            event.isCanceled = true
        }
    }

    /** Rebuilds the exact/prefix lookup sets only when the config list actually changed. */
    private fun refreshSuppressionRules() {
        val source: List<String?> = HZAModConfig.suppressedEntityIds.get()
        val snapshot = suppressionSnapshot
        if (snapshot != null && source == snapshot) return
        suppressionSnapshot = ArrayList(source)
        suppressedExactIds.clear()
        suppressedPrefixes.clear()
        for (rule in source) {
            if (rule == null || rule.isEmpty()) continue
            if (rule.endsWith("*")) {
                suppressedPrefixes.add(rule.substring(0, rule.length - 1))
            } else {
                suppressedExactIds.add(rule)
            }
        }
    }

    private fun pickConfiguredWeapon(level: ServerLevel): ItemStack {
        val ids: List<String> = HZAModConfig.evolvedZombieWeapons.get()
        if (ids.isEmpty()) return ItemStack.EMPTY
        val id = ResourceLocation.tryParse(ids[level.random.nextInt(ids.size)])
        if (id == null) return ItemStack.EMPTY
        return BuiltInRegistries.ITEM.getOptional(id).map { ItemStack(it) }.orElse(ItemStack.EMPTY)
    }

    private fun applyModifier(zombie: Zombie, attribute: Attribute, uuid: UUID, name: String, amount: Double, operation: AttributeModifier.Operation) {
        val instance = zombie.getAttribute(attribute)
        if (instance != null) {
            instance.removeModifier(uuid)
            if (amount != 0.0) {
                instance.addPermanentModifier(AttributeModifier(uuid, name, amount, operation))
            }
        }
    }

    companion object {
        private val LOGGER: Logger = LogManager.getLogger()
        private const val POPULATION_RADIUS = 64.0

        private val SPEED_MODIFIER_UUID: UUID = UUID.fromString("a1b2c3d4-1234-5678-9abc-def012345678")
        private val DAMAGE_MODIFIER_UUID: UUID = UUID.fromString("b2c3d4e5-2345-6789-abcd-ef0123456789")
        private val HEALTH_MODIFIER_UUID: UUID = UUID.fromString("c3d4e5f6-3456-789a-bcde-f01234567890")
        private val BM_SPEED_UUID: UUID = UUID.fromString("f6a7b8c9-6789-abcd-ef01-23456789abcd")
        private val BM_DAMAGE_UUID: UUID = UUID.fromString("a7b8c9d0-789a-bcde-f012-3456789abcde")
        private val BM_HEALTH_UUID: UUID = UUID.fromString("b8c9d0e1-89ab-cdef-0123-456789abcdef")

        private fun parseColor(value: String?, fallback: Int): Int {
            if (value == null) return fallback
            val raw = value.trim()
            if (raw.isEmpty()) return fallback
            val preset: ChatFormatting? = ChatFormatting.getByName(raw.lowercase(Locale.ROOT))
            val presetColor: Int? = preset?.color
            if (presetColor != null) return presetColor
            val hex = if (raw.startsWith("#")) raw.substring(1) else if (raw.lowercase(Locale.ROOT).startsWith("0x")) raw.substring(2) else raw
            return try {
                Integer.parseUnsignedInt(hex, 16) and 0xFFFFFF
            } catch (exception: NumberFormatException) {
                fallback
            }
        }

        private fun evolutionDays(data: ApocalypseSavedData): Int {
            val displayDay = data.daysElapsed + 1
            return Math.max(0, displayDay - HZAModConfig.phase2StartDay.get() + 1)
        }
    }
}

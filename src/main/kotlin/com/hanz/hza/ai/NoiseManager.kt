package com.hanz.hza.ai

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.network.HzaNetwork
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.AABB
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.VanillaGameEvent
import net.minecraftforge.event.entity.living.LivingEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.entity.player.PlayerInteractEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.network.PacketDistributor
import java.util.Locale
import java.util.UUID

@Mod.EventBusSubscriber(modid = HZA.MODID)
object NoiseManager {

    class HordeHit(val destination: BlockPos, val hops: Int)

    private class HordeSignal(
        val destination: BlockPos,
        val expiry: Long,
        val hops: Int
    )

    private val PINGS: HashMap<ResourceKey<Level>, MutableMap<BlockPos, Long>> = HashMap()
    private val HORDE: HashMap<ResourceKey<Level>, MutableMap<BlockPos, HordeSignal>> = HashMap()
    private val METERS: HashMap<UUID, Float> = HashMap()
    private val LAST_TIER: HashMap<UUID, Int> = HashMap()
    private val LAST_SEND: HashMap<UUID, Long> = HashMap()
    private val LAST_SYNCED_NOISE: HashMap<UUID, Float> = HashMap()

    @SubscribeEvent
    fun onGameEvent(event: VanillaGameEvent) {
        if (!HZAModConfig.enableHearing.get()) return
        val level = event.level as? ServerLevel ?: return

        val ge = event.vanillaEvent
        val pos = event.eventPosition

        if (ge == GameEvent.LIGHTNING_STRIKE) {
            addNoise(level, BlockPos.containing(pos.x, pos.y, pos.z), null, HZAModConfig.thunderNoiseWeight.get().toFloat())
            return
        }

        val player = event.cause as? ServerPlayer ?: return
        var weight = getStrictPlayerWeight(ge, player)
        if (weight <= 0) return

        if (HZAModConfig.enableWeatherEffects.get() && level.isRaining) {
            weight *= HZAModConfig.rainNoiseMuffle.get()
            if (player.isInWaterOrRain) weight *= 0.5
        }

        addNoise(level, BlockPos.containing(pos.x, pos.y, pos.z), player, weight.toFloat())
    }

    @SubscribeEvent
    fun onJump(event: LivingEvent.LivingJumpEvent) {
        if (!HZAModConfig.enableHearing.get()) return
        val player = event.entity as? ServerPlayer ?: return
        if (player.isShiftKeyDown) return
        val weight = HZAModConfig.jumpNoiseWeight.get().toFloat()
        if (weight <= 0.0f) return
        val level = player.level() as? ServerLevel ?: return
        addNoise(level, player.blockPosition(), player, weight)
    }

    @SubscribeEvent
    fun onItemUse(event: PlayerInteractEvent.RightClickItem) {
        if (!HZAModConfig.enableHearing.get()) return
        val player = event.entity as? ServerPlayer ?: return
        val level = player.level() as? ServerLevel ?: return
        val ids: List<String> = HZAModConfig.loudItemIds.get()
        if (ids.isEmpty()) return
        val key = BuiltInRegistries.ITEM.getKey(event.itemStack.item)
        if (!ids.contains(key.toString())) return
        addNoise(level, player.blockPosition(), player, HZAModConfig.loudItemWeight.get().toFloat())
    }

    private fun getStrictPlayerWeight(ge: GameEvent, player: ServerPlayer): Double {
        if (ge == GameEvent.STEP) {
            if (player.isShiftKeyDown) return 0.0
            return if (player.isSprinting) 5.0 else 1.5
        }
        if (ge == GameEvent.SWIM || ge == GameEvent.SPLASH) return 4.0
        if (ge == GameEvent.HIT_GROUND) return if (player.fallDistance > 3.0) 8.0 else 0.0
        if (ge == GameEvent.BLOCK_OPEN || ge == GameEvent.BLOCK_CLOSE) return 6.0
        if (ge == GameEvent.BLOCK_ACTIVATE || ge == GameEvent.BLOCK_DEACTIVATE) return 5.0
        if (ge == GameEvent.BLOCK_PLACE) return 4.0
        if (ge == GameEvent.BLOCK_DESTROY) return 8.0
        if (ge == GameEvent.PROJECTILE_SHOOT) return 15.0
        if (ge == GameEvent.EAT || ge == GameEvent.DRINK) return 2.0
        if (ge == GameEvent.INSTRUMENT_PLAY) return 20.0
        if (ge == GameEvent.NOTE_BLOCK_PLAY) return 10.0
        if (ge == GameEvent.EXPLODE) return 25.0
        return 0.0
    }

    private fun addNoise(level: ServerLevel, pos: BlockPos, player: ServerPlayer?, weight: Float) {
        val now = level.gameTime
        val loud = HZAModConfig.enableHordeAttraction.get()
                && weight >= HZAModConfig.hordeNoiseThreshold.get()
        val linger: Int = if (loud) HZAModConfig.hordeLingerTicks.get() else HZAModConfig.noiseLingerTicks.get()

        PINGS.computeIfAbsent(level.dimension()) { HashMap() }
            .put(pos.immutable(), now + linger)

        if (loud) {
            HORDE.computeIfAbsent(level.dimension()) { HashMap() }
                .put(pos.immutable(), HordeSignal(pos.immutable(),
                    now + HZAModConfig.hordeLingerTicks.get(),
                    HZAModConfig.hordeMaxHops.get()))
        }

        if (player != null) {
            val id = player.uuid
            val newMeter = Math.min(100.0f, METERS.getOrDefault(id, 0.0f) + weight)
            METERS.put(id, newMeter)
            syncToClient(player, id, newMeter)
        }

        angerNearby(level, pos, weight)
    }

    private fun angerNearby(level: ServerLevel, pos: BlockPos, weight: Float) {
        if (!HZAModConfig.enableAngryZombies.get()) return
        if (weight < HZAModConfig.angerNoiseThreshold.get()) return

        val radius: Int = HZAModConfig.angerRadius.get()
        for (zombie in level.getEntitiesOfClass(Zombie::class.java, AABB(pos).inflate(radius.toDouble()))) {
            if (!VariantManager.isAngryVariant(zombie)) continue
            val tag = zombie.persistentData
            if (tag.contains("hza_enraged")) continue
            val anger = tag.getInt("hza_anger") + 1
            tag.putInt("hza_anger", anger)
            if (anger >= HZAModConfig.angerNoisesToEnrage.get()) {
                VariantManager.enrage(zombie)
            }
        }
    }

    fun relayHorde(level: ServerLevel, origin: BlockPos, destination: BlockPos, hops: Int) {
        if (!HZAModConfig.enableHordeAttraction.get() || hops < 0) return
        HORDE.computeIfAbsent(level.dimension()) { HashMap() }
            .put(origin.immutable(), HordeSignal(destination.immutable(),
                level.gameTime + HZAModConfig.hordeLingerTicks.get(), hops))
    }

    fun nearestHorde(level: ServerLevel, from: BlockPos): HordeHit? {
        if (!HZAModConfig.enableHordeAttraction.get()) return null
        val signals = HORDE[level.dimension()]
        if (signals == null || signals.isEmpty()) return null

        val now = level.gameTime
        signals.values.removeIf { signal -> signal.expiry <= now }

        val maxHops: Int = HZAModConfig.hordeMaxHops.get()
        val sourceRadius: Double = HZAModConfig.hordeHearRadius.get().toDouble()
        val relayRadius: Double = HZAModConfig.hordeRelayRadius.get().toDouble()

        var best: HordeHit? = null
        var bestDist = Double.MAX_VALUE
        for (entry in signals.entries) {
            val signal = entry.value
            val radius = if (signal.hops >= maxHops) sourceRadius else relayRadius
            val dist = from.distSqr(entry.key)
            if (dist <= radius * radius && dist < bestDist) {
                bestDist = dist
                best = HordeHit(signal.destination, signal.hops)
            }
        }
        return best
    }

    private fun syncToClient(player: ServerPlayer, id: UUID, newMeter: Float) {
        val lastSynced = LAST_SYNCED_NOISE.getOrDefault(id, -1.0f)
        if (Math.abs(newMeter - lastSynced) >= 0.2f || (newMeter == 0.0f && lastSynced > 0.0f)) {
            HzaNetwork.CHANNEL.send(PacketDistributor.PLAYER.with { player }, HzaNetwork.NoiseSyncMessage(newMeter))
            LAST_SYNCED_NOISE.put(id, newMeter)
        }
    }

    @SubscribeEvent
    fun onPlayerTick(event: TickEvent.PlayerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val player = event.player as? ServerPlayer ?: return
        val level = player.level() as? ServerLevel ?: return

        val id = player.uuid
        val decay = (HZAModConfig.noiseDecayPerSecond.get() / 20.0).toFloat()
        val current = METERS.getOrDefault(id, 0.0f)
        val newMeter = Math.max(0.0f, current - decay)

        if (newMeter != current) {
            METERS.put(id, newMeter)
            syncToClient(player, id, newMeter)
        }

        if (!HZAModConfig.enableHearing.get() || !HZAModConfig.enableNoiseWarnings.get()) {
            if (LAST_TIER.getOrDefault(id, 0) != 0) {
                player.displayClientMessage(Component.empty(), true)
                LAST_TIER.put(id, 0)
            }
            return
        }
        updateActionBar(player, level, newMeter)
    }

    private fun updateActionBar(player: ServerPlayer, level: ServerLevel, meter: Float) {
        val id = player.uuid
        val now = level.gameTime
        val lastTier = LAST_TIER.getOrDefault(id, 0)
        val lastSend = LAST_SEND.getOrDefault(id, 0L)

        var tier = 0
        var text: String? = null
        var color = 0xFF5555
        for (line in HZAModConfig.noiseWarnings.get()) {
            val parts = line.split(Regex("\\|"), 3)
            if (parts.size < 2) continue
            val threshold: Int = try {
                Integer.parseInt(parts[0].trim())
            } catch (e: NumberFormatException) {
                continue
            }
            if (meter >= threshold) {
                tier++
                text = parts[1]
                color = if (parts.size >= 3) parseColor(parts[2].trim(), 0xFF5555) else 0xFF5555
            }
        }

        if (tier == 0) {
            if (lastTier != 0) {
                player.displayClientMessage(Component.empty(), true)
                LAST_TIER.put(id, 0)
                LAST_SEND.put(id, now)
            }
            return
        }

        if (now - lastSend < 60) return
        if (tier == lastTier && now - lastSend < 100) return

        player.displayClientMessage(Component.literal(text!!).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color))), true)
        LAST_TIER.put(id, tier)
        LAST_SEND.put(id, now)
    }

    private fun parseColor(value: String, fallback: Int): Int {
        val preset = ChatFormatting.getByName(value.lowercase(Locale.ROOT))
        val presetColor = preset?.color
        if (presetColor != null) return presetColor
        val hex = if (value.startsWith("#")) value.substring(1) else if (value.lowercase(Locale.ROOT).startsWith("0x")) value.substring(2) else value
        return try {
            Integer.parseUnsignedInt(hex, 16) and 0xFFFFFF
        } catch (e: NumberFormatException) {
            fallback
        }
    }

    fun nearest(level: ServerLevel, from: BlockPos, radius: Int): BlockPos? {
        val pings = PINGS[level.dimension()]
        if (pings == null || pings.isEmpty()) return null
        val now = level.gameTime
        pings.values.removeIf { expiry -> expiry <= now }
        var best: BlockPos? = null
        var bestDist = radius * radius.toDouble()
        for (pos in pings.keys) {
            val dist = from.distSqr(pos)
            if (dist <= bestDist) {
                bestDist = dist
                best = pos
            }
        }
        return best
    }

    fun isValid(level: ServerLevel, pos: BlockPos): Boolean {
        val pings = PINGS[level.dimension()] ?: return false
        val expiry = pings[pos]
        return expiry != null && expiry > level.gameTime
    }

    @SubscribeEvent
    fun onLogout(event: PlayerEvent.PlayerLoggedOutEvent) {
        val id = event.entity.uuid
        METERS.remove(id)
        LAST_TIER.remove(id)
        LAST_SEND.remove(id)
        LAST_SYNCED_NOISE.remove(id)
    }

    @SubscribeEvent
    fun onServerStopped(event: ServerStoppedEvent) {
        PINGS.clear()
        HORDE.clear()
        METERS.clear()
        LAST_TIER.clear()
        LAST_SEND.clear()
        LAST_SYNCED_NOISE.clear()
    }
}

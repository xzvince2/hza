package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.data.ApocalypseSavedData
import net.minecraft.world.item.BlockItem
import net.minecraft.world.level.LightLayer
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object FovHandler {

    private fun trackRadius(): Double = Math.max(48.0, HZAModConfig.fovSeeRange.get() + 8.0)

    @JvmStatic
    @SubscribeEvent
    fun onChangeTarget(event: LivingChangeTargetEvent) {
        if (!HZAModConfig.enableFovVision.get()) return
        val zombie = event.entity as? Zombie ?: return
        val newTarget: LivingEntity? = event.newTarget
        if (newTarget !is Player) return
        val player: Player = newTarget

        if (player.isCreative() || player.isSpectator()) {
            event.setNewTarget(null)
            return
        }

        val level = zombie.level() as? ServerLevel ?: return

        if (zombie.persistentData.contains("hza_horde")) return
        if (zombie.lastHurtByMob === player) return

        val now = level.gameTime
        if (now < zombie.persistentData.getLong("hza_seen_until")) {
            return
        }

        if (canSee(level, zombie, player)) {
            recordSighting(zombie, player)
            alertNearby(level, zombie, player)
            return
        }
        event.setNewTarget(null)
    }

    @JvmStatic
    @SubscribeEvent
    fun onPlayerTick(event: TickEvent.PlayerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val player = event.player as? ServerPlayer ?: return
        val level = player.level() as? ServerLevel ?: return
        if (player.tickCount % 5 != 0) return

        val ignored = player.isCreative() || player.isSpectator()
        val now = level.gameTime

        for (zombie in level.getEntitiesOfClass(Zombie::class.java, player.boundingBox.inflate(trackRadius()))) {
            if (ignored) {
                if (zombie.target === player) {
                    zombie.setTarget(null)
                }
                continue
            }

            if (zombie.target === player) {
                if (canSee(level, zombie, player)) {
                    recordSighting(zombie, player)
                } else if (!zombie.persistentData.contains("hza_horde")
                    && zombie.lastHurtByMob !== player
                    && now > zombie.persistentData.getLong("hza_seen_until")) {
                    zombie.setTarget(null)
                }
                continue
            }

            if (!HZAModConfig.enableFovVision.get()) continue
            if (zombie.target != null) continue
            if (zombie.persistentData.contains("hza_horde")) continue
            if (!canSee(level, zombie, player)) continue

            zombie.setTarget(player)
            recordSighting(zombie, player)
            alertNearby(level, zombie, player)
        }
    }

    private fun alertNearby(level: ServerLevel, spotter: Zombie, player: Player) {
        if (!HZAModConfig.enableAlertPropagation.get()) return
        val radius: Double = HZAModConfig.alertRadius.get()
        for (other in level.getEntitiesOfClass(Zombie::class.java, spotter.boundingBox.inflate(radius))) {
            if (other === spotter) continue
            if (other.target != null) continue
            recordSighting(other, player)
            other.setTarget(player)
        }
    }

    private fun isDarkNight(level: ServerLevel): Boolean {
        if (!HZAModConfig.enableNightBlindness.get()) return false
        val dim = level.dimensionType()
        if (dim.hasFixedTime() || !dim.hasSkyLight()) return false
        // Use the clock, not sky brightness, so daytime storms do not count as night.
        val t = level.dayTime % 24000L
        if (t < 12800L || t > 23200L) return false
        return !ApocalypseSavedData.get(level).bloodMoonActive
    }

    private fun recordSighting(zombie: Zombie, player: Player) {
        val tag: CompoundTag = zombie.persistentData
        val zLevel = zombie.level()
        val now = zLevel.gameTime

        var memory: Int = HZAModConfig.fovMemoryTicks.get()
        if (zLevel is ServerLevel && isDarkNight(zLevel)) {
            memory = HZAModConfig.nightLoseSightTicks.get()
        }

        tag.putString("hza_seen_uuid", player.uuid.toString())
        tag.putLong("hza_seen_until", now + memory)
        tag.putDouble("hza_lkp_x", player.x)
        tag.putDouble("hza_lkp_y", player.y)
        tag.putDouble("hza_lkp_z", player.z)
        tag.putLong("hza_lkp_time", now)
    }

    private fun canSee(level: ServerLevel, zombie: Zombie, player: Player): Boolean {
        val close: Double = HZAModConfig.fovCloseRange.get()
        val distSqr = zombie.distanceToSqr(player)

        if (isDarkNight(level)) {
            val blockLight = level.getBrightness(LightLayer.BLOCK, player.blockPosition())
            if (blockLight <= HZAModConfig.nightLightThreshold.get() && !holdsLight(player)) {
                return distSqr <= close * close
            }
        }

        var range: Double = HZAModConfig.fovSeeRange.get().toDouble()
        if (player.isShiftKeyDown()) range *= HZAModConfig.fovSneakRangeMultiplier.get()
        if (HZAModConfig.enableWeatherEffects.get() && level.isRaining()) {
            range *= HZAModConfig.rainVisionMultiplier.get()
        }
        if (distSqr > range * range) return false
        if (distSqr <= close * close) return true
        if (!inCone(zombie, player, Math.sqrt(distSqr) / range)) return false
        return hasSight(level, zombie, player)
    }

    /** True if either hand holds a block item that emits more light than the night threshold. */
    private fun holdsLight(player: Player): Boolean {
        if (!HZAModConfig.heldLightCounts.get()) return false
        val threshold = HZAModConfig.nightLightThreshold.get()
        for (stack in arrayOf(player.mainHandItem, player.offhandItem)) {
            val item = stack.item
            if (item is BlockItem && item.block.defaultBlockState().lightEmission > threshold) return true
        }
        return false
    }

    private fun inCone(zombie: Zombie, player: Player, distFraction: Double): Boolean {
        val look: Vec3 = zombie.getViewVector(1.0f)
        val lx = look.x
        val lz = look.z
        val ll = Math.sqrt(lx * lx + lz * lz)
        if (ll < 1.0E-4) return true
        val tx = player.x - zombie.x
        val tz = player.z - zombie.z
        val tl = Math.sqrt(tx * tx + tz * tz)
        if (tl < 1.0E-4) return true
        val dot = (lx * tx + lz * tz) / (ll * tl)
        // Dynamic FOV: wide up close, narrow at long range.
        val near = HZAModConfig.zombieFovDegrees.get().toDouble()
        val far = HZAModConfig.farFovDegrees.get().toDouble()
        val fov = near + (far - near) * distFraction.coerceIn(0.0, 1.0)
        return dot >= Math.cos(Math.toRadians(fov * 0.5))
    }

    private fun hasSight(level: ServerLevel, from: LivingEntity, to: LivingEntity): Boolean {
        val start = Vec3(from.x, from.eyeY, from.z)
        val end = Vec3(to.x, to.eyeY, to.z)
        val delta = end.subtract(start)
        val length = delta.length()
        if (length < 0.5) return true

        val steps = Math.ceil(length / 0.5).toInt()
        val step = delta.scale(0.5 / length)
        var last: BlockPos? = null
        for (i in 1 until steps) {
            val p = start.add(step.scale(i.toDouble()))
            val pos = BlockPos.containing(p.x, p.y, p.z)
            if (pos == last) continue
            last = pos
            val state: BlockState = level.getBlockState(pos)
            if (state.isAir) continue
            if (isSeeThrough(state)) continue
            if (state.isSolidRender(level, pos)) return false
        }
        return true
    }

    private fun isSeeThrough(state: BlockState): Boolean {
        val key: ResourceLocation = BuiltInRegistries.BLOCK.getKey(state.block)
        val id = key.toString()
        for (rule in HZAModConfig.seeThroughBlocks.get()) {
            if (rule == null || rule.isEmpty()) continue
            if (rule.endsWith("*")) {
                if (id.startsWith(rule.substring(0, rule.length - 1))) return true
            } else if (rule.startsWith("*")) {
                if (id.endsWith(rule.substring(1))) return true
            } else if (rule == id) {
                return true
            }
        }
        return false
    }
}

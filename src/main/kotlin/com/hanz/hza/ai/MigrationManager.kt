package com.hanz.hza.ai

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Mod.EventBusSubscriber(modid = HZA.MODID)
object MigrationManager {

    private val LOGGER: Logger = LogManager.getLogger()

    @SubscribeEvent
    fun onLevelTick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val level = event.level as? ServerLevel ?: return
        if (!HZAModConfig.enableMigration.get()) return
        if (level.gameTime % HZAModConfig.migrationCheckInterval.get() != 0L) return

        val threshold: Int = HZAModConfig.migrationPopulationThreshold.get()
        for (player in level.players()) {
            val nearby: List<Zombie> = level.getEntitiesOfClass(Zombie::class.java, player.boundingBox.inflate(64.0))
            if (nearby.size < threshold) continue
            val scale = Math.min(3.0, nearby.size / threshold.toDouble())
            if (level.random.nextDouble() >= HZAModConfig.migrationBaseChance.get() * scale) continue
            startMigration(level, nearby)
        }
    }

    private fun startMigration(level: ServerLevel, nearby: List<Zombie>) {
        var leader: Zombie? = null
        for (zombie in nearby) {
            if (zombie.target != null) continue
            if (zombie.persistentData.contains("hza_migrate_until")) continue
            leader = zombie
            break
        }
        if (leader == null) return

        val distance: Int = HZAModConfig.migrationDistance.get()
        val angle = level.random.nextDouble() * Math.PI * 2.0
        val x = leader.blockX + Math.round(Math.cos(angle) * distance).toInt()
        val z = leader.blockZ + Math.round(Math.sin(angle) * distance).toInt()
        if (!level.hasChunk(x shr 4, z shr 4)) return
        val y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)
        val destination = BlockPos.containing(x.toDouble(), y.toDouble(), z.toDouble())

        val radius: Double = HZAModConfig.migrationGroupRadius.get().toDouble()
        val max: Int = HZAModConfig.migrationMaxGroupSize.get()
        val until = level.gameTime + HZAModConfig.migrationDurationTicks.get()
        var count = 0

        for (zombie in level.getEntitiesOfClass(Zombie::class.java, leader.boundingBox.inflate(radius))) {
            if (count >= max) break
            if (zombie.target != null) continue
            val tag = zombie.persistentData
            if (tag.contains("hza_migrate_until")) continue
            tag.putDouble("hza_migrate_x", destination.x + 0.5)
            tag.putDouble("hza_migrate_y", destination.y.toDouble())
            tag.putDouble("hza_migrate_z", destination.z + 0.5)
            tag.putLong("hza_migrate_until", until)
            count++
        }

        if (count > 0 && HZAModConfig.archetypeDebugLogging.get()) {
            LOGGER.info("[HZA] Migration: {} zombies heading to {}, {}, {}", count,
                destination.x, destination.y, destination.z)
        }
    }
}

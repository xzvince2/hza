package com.hanz.hza.events

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.entity.SurvivorEntity
import com.hanz.hza.init.HzaEntities
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraft.world.entity.Entity

@Mod.EventBusSubscriber(modid = HZA.MODID)
object SurvivorSpawnManager {

    @JvmStatic
    @SubscribeEvent
    fun onLevelTick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val level = event.level as? ServerLevel ?: return
        if (!HZAModConfig.enableSurvivorSpawning.get()) return

        if (level.gameTime % HZAModConfig.survivorSpawnInterval.get() == 0L) {
            for (player in level.players()) {
                if (player.isSpectator()) continue
                trySpawn(level, player)
            }
        }

        if (level.gameTime % 600L == 0L) {
            purge(level)
        }
    }

    private fun trySpawn(level: ServerLevel, player: ServerPlayer) {
        if (level.random.nextFloat() >= HZAModConfig.survivorSpawnChance.get()) return

        val count = level.getEntitiesOfClass(SurvivorEntity::class.java, player.boundingBox.inflate(48.0)).size
        if (count >= HZAModConfig.survivorMaxPerPlayer.get()) return

        val angle = level.random.nextDouble() * Math.PI * 2.0
        val dist = 16 + level.random.nextInt(16)
        val x = player.blockX + Math.round(Math.cos(angle) * dist).toInt()
        val z = player.blockZ + Math.round(Math.sin(angle) * dist).toInt()
        if (!level.hasChunk(x shr 4, z shr 4)) return

        val y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)
        val pos = BlockPos.containing(x.toDouble(), y.toDouble(), z.toDouble())

        val survivor: SurvivorEntity = HzaEntities.SURVIVOR.get().create(level) ?: return
        survivor.moveTo(x + 0.5, y.toDouble(), z + 0.5, level.random.nextFloat() * 360.0f, 0.0f)
        survivor.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null)
        level.addFreshEntity(survivor)
    }

    private fun purge(level: ServerLevel) {
        val dist: Double = HZAModConfig.survivorPurgeDistance.get().toDouble()
        val candidates: MutableList<SurvivorEntity> = ArrayList()
        for (e in level.allEntities) {
            if (e is SurvivorEntity) candidates.add(e)
        }
        for (survivor in candidates) {
            if (survivor.isRecruited() || survivor.isDowned() || survivor.isGuard()) continue
            if (level.getNearestPlayer(survivor, dist) == null) {
                survivor.discard()
            }
        }
    }
}

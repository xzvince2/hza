package com.hanz.hza.ai

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.Container
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.CampfireBlockEntity
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object ScentManager {

    private val SCENTS: HashMap<ResourceKey<Level>, MutableMap<BlockPos, Long>> = HashMap()

    @SubscribeEvent
    fun onLevelTick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val level = event.level as? ServerLevel ?: return
        if (!HZAModConfig.enableFoodScent.get()) return

        val now = level.gameTime
        val scents = SCENTS[level.dimension()]
        if (scents != null && scents.isNotEmpty()) {
            scents.values.removeIf { lastSeen -> now - lastSeen > HZAModConfig.scentLingerTicks.get() }
        }

        if (now % HZAModConfig.scentScanInterval.get() != 0L) return

        val radius: Int = HZAModConfig.scentRadius.get()
        val chunkRadius = (radius shr 4) + 1
        for (player in level.players()) {
            val pcx = player.blockX shr 4
            val pcz = player.blockZ shr 4
            for (cx in pcx - chunkRadius..pcx + chunkRadius) {
                for (cz in pcz - chunkRadius..pcz + chunkRadius) {
                    val chunk = level.chunkSource.getChunkNow(cx, cz) ?: continue
                    for (entry in chunk.blockEntities.entries) {
                        val pos = entry.key
                        if (Math.abs(pos.x - player.blockX) > radius) continue
                        if (Math.abs(pos.z - player.blockZ) > radius) continue
                        if (Math.abs(pos.y - player.blockY) > 16) continue
                        if (!hasFood(entry.value)) continue
                        SCENTS.computeIfAbsent(level.dimension()) { HashMap() }.put(pos.immutable(), now)
                    }
                }
            }

            if (HZAModConfig.thiefEatDroppedFood.get()) {
                for (item in level.getEntitiesOfClass(ItemEntity::class.java, player.boundingBox.inflate(radius.toDouble()))) {
                    if (!isFood(item.item)) continue
                    SCENTS.computeIfAbsent(level.dimension()) { HashMap() }
                        .put(item.blockPosition().immutable(), now)
                }
            }
        }
    }

    private fun hasFood(be: BlockEntity): Boolean {
        val allowAny = HZAModConfig.thiefRaidContainers.get() || be is AbstractFurnaceBlockEntity
        if (allowAny && be is Container) {
            for (i in 0 until be.containerSize) {
                if (isFood(be.getItem(i))) return true
            }
        }
        if (be is CampfireBlockEntity) {
            for (stack in be.items) {
                if (isFood(stack)) return true
            }
        }
        return false
    }

    private fun isFood(stack: ItemStack): Boolean {
        return !stack.isEmpty && stack.isEdible
    }

    fun nearest(level: ServerLevel, from: BlockPos, radius: Int): BlockPos? {
        val scents = SCENTS[level.dimension()]
        if (scents == null || scents.isEmpty()) return null
        val now = level.gameTime
        scents.values.removeIf { lastSeen -> now - lastSeen > HZAModConfig.scentLingerTicks.get() }
        var best: BlockPos? = null
        var bestDist = radius * radius.toDouble()
        for (pos in scents.keys) {
            val dist = from.distSqr(pos)
            if (dist <= bestDist) {
                bestDist = dist
                best = pos
            }
        }
        return best
    }

    fun isValid(level: ServerLevel, pos: BlockPos): Boolean {
        val scents = SCENTS[level.dimension()]
        return scents != null && scents.containsKey(pos)
    }

    fun remove(level: ServerLevel, pos: BlockPos) {
        val scents = SCENTS[level.dimension()]
        if (scents != null) scents.remove(pos)
    }

    @SubscribeEvent
    fun onServerStopped(event: ServerStoppedEvent) {
        SCENTS.clear()
    }
}

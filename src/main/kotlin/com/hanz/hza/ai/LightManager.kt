package com.hanz.hza.ai

import com.hanz.hza.HZA
import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.block.state.BlockState
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = HZA.MODID)
object LightManager {

    private const val STEP = 4
    private const val VERTICAL = 8
    private const val MAX_PER_PLAYER = 16

    private val NEIGHBOURS: Array<IntArray> = arrayOf(
        intArrayOf(0, 0, 0), intArrayOf(0, 1, 0), intArrayOf(0, -1, 0),
        intArrayOf(1, 0, 0), intArrayOf(-1, 0, 0), intArrayOf(0, 0, 1), intArrayOf(0, 0, -1)
    )

    private val LIGHTS: HashMap<ResourceKey<Level>, MutableMap<BlockPos, Long>> = HashMap()

    @SubscribeEvent
    fun onLevelTick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val level = event.level as? ServerLevel ?: return
        if (!HZAModConfig.enableLightInvestigation.get()) return
        if (level.gameTime % HZAModConfig.lightScanInterval.get() != 0L) return

        if (HZAModConfig.lightOnlyAtNight.get()) {
            val time = level.dayTime % 24000L
            if (time < 13000L || time >= 23000L) return
        }

        for (player in level.players()) {
            scanAround(level, player)
        }
    }

    private fun scanAround(level: ServerLevel, player: ServerPlayer) {
        val radius: Int = HZAModConfig.lightRadius.get()
        val minLight: Int = HZAModConfig.lightMinLevel.get()
        val linger: Int = HZAModConfig.lightLingerTicks.get()
        val px = player.blockX
        val py = player.blockY
        val pz = player.blockZ

        val found: MutableSet<BlockPos> = HashSet()

        for (x in px - radius..px + radius step STEP) {
            for (z in pz - radius..pz + radius step STEP) {
                if (!level.hasChunk(x shr 4, z shr 4)) continue
                for (y in py - VERTICAL..py + VERTICAL step STEP) {
                    val sample = BlockPos.containing(x.toDouble(), y.toDouble(), z.toDouble())
                    val light = level.getBrightness(LightLayer.BLOCK, sample)
                    if (light < minLight) continue

                    val peak = climb(level, sample, light)
                    val source = findLightBlock(level, peak)
                    if (source == null || !found.add(source)) continue

                    addLight(level, source, linger)
                    if (found.size >= MAX_PER_PLAYER) return
                }
            }
        }
    }

    private fun addLight(level: ServerLevel, pos: BlockPos, lingerTicks: Int) {
        LIGHTS.computeIfAbsent(level.dimension()) { HashMap() }
            .put(pos.immutable(), level.gameTime + lingerTicks)
    }

    private fun climb(level: ServerLevel, start: BlockPos, startLight: Int): BlockPos {
        var current = start
        var light = startLight
        for (i in 0 until 16) {
            var best: BlockPos? = null
            var bestLight = light
            for (j in 1 until NEIGHBOURS.size) {
                val d = NEIGHBOURS[j]
                val next = current.offset(d[0], d[1], d[2])
                val value = level.getBrightness(LightLayer.BLOCK, next)
                if (value > bestLight) {
                    bestLight = value
                    best = next
                }
            }
            if (best == null) break
            current = best
            light = bestLight
        }
        return current
    }

    private fun findLightBlock(level: ServerLevel, center: BlockPos): BlockPos? {
        for (d in NEIGHBOURS) {
            val pos = center.offset(d[0], d[1], d[2])
            val state = level.getBlockState(pos)
            if (state.isAir) continue
            if (isLightBlock(state)) return pos
        }
        return null
    }

    private fun isLightBlock(state: BlockState): Boolean {
        val key = BuiltInRegistries.BLOCK.getKey(state.block)
        val id = key.toString()
        for (rule in HZAModConfig.lightBlocks.get()) {
            if (rule.isNullOrEmpty()) continue
            if (rule.length > 2 && rule.startsWith("*") && rule.endsWith("*")) {
                if (id.contains(rule.substring(1, rule.length - 1))) return true
            } else if (rule.endsWith("*")) {
                if (id.startsWith(rule.substring(0, rule.length - 1))) return true
            } else if (rule.startsWith("*")) {
                if (id.endsWith(rule.substring(1))) return true
            } else if (rule == id) {
                return true
            }
        }
        return false
    }

    fun nearest(level: ServerLevel, from: BlockPos, radius: Int, exclude: Set<BlockPos>?): BlockPos? {
        val lights = LIGHTS[level.dimension()]
        if (lights == null || lights.isEmpty()) return null
        val now = level.gameTime
        lights.values.removeIf { expiry -> expiry <= now }
        var best: BlockPos? = null
        var bestDist = radius * radius.toDouble()
        for (pos in lights.keys) {
            if (exclude != null && exclude.contains(pos)) continue
            val dist = from.distSqr(pos)
            if (dist <= bestDist) {
                bestDist = dist
                best = pos
            }
        }
        return best
    }

    fun isValid(level: ServerLevel, pos: BlockPos): Boolean {
        val lights = LIGHTS[level.dimension()] ?: return false
        val expiry = lights[pos]
        return expiry != null && expiry > level.gameTime
    }

    fun remove(level: ServerLevel, pos: BlockPos) {
        val lights = LIGHTS[level.dimension()]
        if (lights != null) lights.remove(pos)
    }

    @SubscribeEvent
    fun onServerStopped(event: ServerStoppedEvent) {
        LIGHTS.clear()
    }
}

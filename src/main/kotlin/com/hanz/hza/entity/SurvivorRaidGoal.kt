package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.Container
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.phys.AABB

import java.util.EnumSet

class SurvivorRaidGoal(private val survivor: SurvivorEntity) : Goal() {

    private var target: BlockPos? = null
    private var pickup = false
    private var nextCheck = 0
    private var repathTimer = 0
    private var actionTicks = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableBanditRaiding.get()) return false
        if ("bandit" != survivor.getFaction()) return false
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        if (survivor.tickCount < nextCheck) return false
        nextCheck = survivor.tickCount + HZAModConfig.banditRaidCooldown.get()
        val level = survivor.level()
        if (level !is ServerLevel) return false

        val item: BlockPos? = findItem(level)
        if (item != null) {
            target = item
            pickup = true
            return true
        }
        val chest: BlockPos? = findContainer(level)
        if (chest != null) {
            target = chest
            pickup = false
            return true
        }
        return false
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        val t = target
        val level = survivor.level()
        if (t == null || level !is ServerLevel) return false
        if (actionTicks > 200) return false
        if (pickup) return true
        val be: BlockEntity? = level.getBlockEntity(t)
        return be is Container && !be.isEmpty()
    }

    override fun start() {
        actionTicks = 0
        repathTimer = 0
        move()
    }

    override fun stop() {
        target = null
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val t = target
        val level = survivor.level()
        if (t == null || level !is ServerLevel) return
        actionTicks++
        survivor.getLookControl().setLookAt(t.getX() + 0.5, t.getY() + 0.5, t.getZ() + 0.5)

        if (survivor.blockPosition().distSqr(t) <= 4.0) {
            survivor.getNavigation().stop()
            if (pickup) doPickup(level, t)
            else doRaid(level, t)
            target = null
        } else if (--repathTimer <= 0 || survivor.getNavigation().isDone()) {
            repathTimer = 20 + survivor.getRandom().nextInt(20)
            move()
        }
    }

    private fun move() {
        val t = target ?: return
        survivor.getNavigation().moveTo(t.getX() + 0.5, t.getY().toDouble(), t.getZ() + 0.5, 1.0)
    }

    private fun doRaid(level: ServerLevel, t: BlockPos) {
        val c = level.getBlockEntity(t)
        if (c !is Container) return
        for (i in 0 until c.getContainerSize()) {
            val stack: ItemStack = c.getItem(i)
            if (stack.isEmpty()) continue
            val remainder: ItemStack = survivor.getStash().addItem(stack.copy())
            c.setItem(i, remainder)
        }
        c.setChanged()
    }

    private fun doPickup(level: ServerLevel, t: BlockPos) {
        for (item in level.getEntitiesOfClass(ItemEntity::class.java, AABB(t).inflate(1.5))) {
            survivor.getStash().addItem(item.getItem().copy())
            item.discard()
        }
    }

    private fun findContainer(level: ServerLevel): BlockPos? {
        val cx = survivor.getBlockX() shr 4
        val cz = survivor.getBlockZ() shr 4
        var best: BlockPos? = null
        var bestDist = 576.0
        for (x in cx - 1..cx + 1) {
            for (z in cz - 1..cz + 1) {
                val chunk: LevelChunk = level.getChunkSource().getChunkNow(x, z) ?: continue
                for (entry in chunk.getBlockEntities().entries) {
                    val be = entry.value
                    if (be !is Container || be.isEmpty()) continue
                    val dist = survivor.blockPosition().distSqr(entry.key)
                    if (dist < bestDist) {
                        bestDist = dist
                        best = entry.key
                    }
                }
            }
        }
        return best
    }

    private fun findItem(level: ServerLevel): BlockPos? {
        val items: List<ItemEntity> = level.getEntitiesOfClass(ItemEntity::class.java, survivor.getBoundingBox().inflate(16.0))
        var best: BlockPos? = null
        var bestDist = Double.MAX_VALUE
        for (item in items) {
            val dist = survivor.distanceToSqr(item)
            if (dist < bestDist) {
                bestDist = dist
                best = item.blockPosition()
            }
        }
        return best
    }
}

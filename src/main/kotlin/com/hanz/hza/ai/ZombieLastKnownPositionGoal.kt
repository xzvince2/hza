package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class ZombieLastKnownPositionGoal(private val mob: Mob) : Goal() {

    private var target: BlockPos? = null
    private var nextCheck: Int = 0
    private var repathTimer: Int = 0
    private var searchTicks: Int = 0
    private var activeTicks: Int = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableLastKnownPosition.get()) return false
        if (mob.target != null) return false
        if (mob.tickCount < nextCheck) return false
        nextCheck = mob.tickCount + 20 + mob.random.nextInt(20)
        val level = mob.level() as? ServerLevel ?: return false

        val tag = mob.persistentData
        if (!tag.contains("hza_lkp_time")) return false
        if (level.gameTime - tag.getLong("hza_lkp_time") > HZAModConfig.lkpMemoryTicks.get()) return false

        val pos = BlockPos.containing(tag.getDouble("hza_lkp_x"), tag.getDouble("hza_lkp_y"), tag.getDouble("hza_lkp_z"))
        val maxDist: Double = HZAModConfig.lkpSearchRadius.get().toDouble()
        if (mob.blockPosition().distSqr(pos) > maxDist * maxDist) return false

        target = pos
        return true
    }

    override fun canContinueToUse(): Boolean {
        if (!HZAModConfig.enableLastKnownPosition.get()) return false
        if (mob.target != null) return false
        val t = target ?: return false
        if (++activeTicks > 400) return false
        val maxDist = HZAModConfig.lkpSearchRadius.get() * 1.5
        return mob.blockPosition().distSqr(t) <= maxDist * maxDist
    }

    override fun start() {
        activeTicks = 0
        searchTicks = 0
        repathTimer = 0
        moveToTarget()
    }

    override fun stop() {
        target = null
        searchTicks = 0
        mob.navigation.stop()
        mob.persistentData.remove("hza_lkp_time")
    }

    override fun tick() {
        val t = target ?: return

        if (mob.blockPosition().distSqr(t) <= 4.0) {
            mob.navigation.stop()
            searchTicks++
            if (searchTicks % 20 == 0) {
                val lx = t.x + 0.5 + (mob.random.nextDouble() - 0.5) * 6.0
                val lz = t.z + 0.5 + (mob.random.nextDouble() - 0.5) * 6.0
                mob.lookControl.setLookAt(lx, t.y + 1.0, lz)
            }
            if (searchTicks >= HZAModConfig.lkpSearchTicks.get()) {
                target = null
            }
        } else {
            searchTicks = 0
            mob.lookControl.setLookAt(t.x + 0.5, t.y + 1.0, t.z + 0.5)
            if (--repathTimer <= 0 || mob.navigation.isDone) {
                repathTimer = 20 + mob.random.nextInt(20)
                moveToTarget()
            }
        }
    }

    private fun moveToTarget() {
        val t = target ?: return
        mob.navigation.moveTo(t.x + 0.5, t.y.toDouble(), t.z + 0.5, HZAModConfig.lkpWalkSpeed.get())
    }
}

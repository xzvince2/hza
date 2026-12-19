package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class ZombieLightGoal(private val mob: Mob) : Goal() {

    private val visited: MutableMap<BlockPos, Long> = HashMap()
    private var target: BlockPos? = null
    private var nextCheck: Int = 0
    private var repathTimer: Int = 0
    private var arriveTicks: Int = 0
    private var boredomUntil: Long = 0L

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableLightInvestigation.get()) return false
        if (mob.target != null) return false
        if (mob.tickCount < nextCheck) return false
        nextCheck = mob.tickCount + 40 + mob.random.nextInt(40)
        val level = mob.level() as? ServerLevel ?: return false
        if (level.gameTime < boredomUntil) return false

        pruneVisited(level)
        val found = LightManager.nearest(level, mob.blockPosition(), HZAModConfig.lightRadius.get(), visited.keys) ?: return false
        target = found
        return true
    }

    override fun canContinueToUse(): Boolean {
        if (!HZAModConfig.enableLightInvestigation.get()) return false
        if (mob.target != null) return false
        val t = target ?: return false
        val level = mob.level() as? ServerLevel ?: return false
        if (!LightManager.isValid(level, t)) return false
        if (NoiseManager.nearest(level, mob.blockPosition(), HZAModConfig.noiseHearRadius.get()) != null) return false
        if (NoiseManager.nearestHorde(level, mob.blockPosition()) != null) return false
        val maxDist = HZAModConfig.lightRadius.get() * 1.5
        return mob.blockPosition().distSqr(t) <= maxDist * maxDist
    }

    override fun start() {
        arriveTicks = 0
        repathTimer = 0
        moveToTarget()
    }

    override fun stop() {
        target = null
        arriveTicks = 0
        mob.navigation.stop()
    }

    override fun tick() {
        val t = target ?: return
        val level = mob.level() as? ServerLevel ?: return
        mob.lookControl.setLookAt(t.x + 0.5, t.y + 0.5, t.z + 0.5)

        if (mob.blockPosition().distSqr(t) <= 4.0) {
            mob.navigation.stop()
            arriveTicks++
            if (arriveTicks >= HZAModConfig.lightStareTicks.get()) {
                val now = level.gameTime
                visited.put(t, now + HZAModConfig.lightRevisitTicks.get())
                LightManager.remove(level, t)
                boredomUntil = now + HZAModConfig.lightBoredomTicks.get()
                target = null
            }
        } else {
            arriveTicks = 0
            if (--repathTimer <= 0 || mob.navigation.isDone) {
                repathTimer = 20 + mob.random.nextInt(20)
                moveToTarget()
            }
        }
    }

    private fun moveToTarget() {
        val t = target ?: return
        if (mob.level() !is ServerLevel) return
        mob.navigation.moveTo(t.x + 0.5, t.y.toDouble(), t.z + 0.5, HZAModConfig.lightWalkSpeed.get())
    }

    private fun pruneVisited(level: ServerLevel) {
        val now = level.gameTime
        val iter = visited.entries.iterator()
        while (iter.hasNext()) {
            if (iter.next().value <= now) iter.remove()
        }
    }
}

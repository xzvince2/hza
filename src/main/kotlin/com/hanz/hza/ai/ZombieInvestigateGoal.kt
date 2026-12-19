package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class ZombieInvestigateGoal(private val mob: Mob) : Goal() {

    private var target: BlockPos? = null
    private var nextCheck: Int = 0
    private var repathTimer: Int = 0
    private var activeTicks: Int = 0
    private var signalHops: Int = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableHearing.get()) return false
        if (mob.target != null) return false
        if (mob.tickCount < nextCheck) return false
        nextCheck = mob.tickCount + 40 + mob.random.nextInt(40)
        val level = mob.level() as? ServerLevel ?: return false

        val hit = NoiseManager.nearestHorde(level, mob.blockPosition())
        if (hit != null) {
            target = hit.destination
            signalHops = hit.hops
            return true
        }

        var radius: Int = HZAModConfig.noiseHearRadius.get()
        if (HZAModConfig.enableWeatherEffects.get() && level.isRaining) {
            radius = (radius * HZAModConfig.rainNoiseMuffle.get()).toInt()
        }
        val found = NoiseManager.nearest(level, mob.blockPosition(), radius) ?: return false
        target = found
        signalHops = 0
        return true
    }

    override fun canContinueToUse(): Boolean {
        if (!HZAModConfig.enableHearing.get()) return false
        if (mob.target != null) return false
        val t = target ?: return false
        val level = mob.level() as? ServerLevel ?: return false
        if (++activeTicks > 600) return false
        if (!NoiseManager.isValid(level, t)) return false
        val maxDist = HZAModConfig.noiseHearRadius.get() * 1.5
        return mob.blockPosition().distSqr(t) <= maxDist * maxDist
    }

    override fun start() {
        activeTicks = 0
        repathTimer = 0
        val t = target
        val level = mob.level()
        if (signalHops > 0 && t != null
            && level is ServerLevel
            && mob.blockPosition().distSqr(t) > 4.0) {
            NoiseManager.relayHorde(level, mob.blockPosition(), t, signalHops - 1)
        }
        moveToTarget()
    }

    override fun stop() {
        target = null
        signalHops = 0
        mob.navigation.stop()
    }

    override fun tick() {
        val t = target ?: return
        mob.lookControl.setLookAt(t.x + 0.5, t.y + 0.5, t.z + 0.5)
        if (mob.blockPosition().distSqr(t) <= 4.0) {
            mob.navigation.stop()
        } else if (--repathTimer <= 0 || mob.navigation.isDone) {
            repathTimer = 20 + mob.random.nextInt(20)
            moveToTarget()
        }
    }

    private fun moveToTarget() {
        val t = target ?: return
        mob.navigation.moveTo(t.x + 0.5, t.y.toDouble(), t.z + 0.5, HZAModConfig.noiseWalkSpeed.get())
    }
}

package com.hanz.hza.entity

import com.hanz.hza.ai.NoiseManager
import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.goal.Goal

import java.util.EnumSet

class SurvivorInvestigateGoal(private val survivor: SurvivorEntity) : Goal() {

    private var target: BlockPos? = null
    private var linger = 0
    private var nextCheck = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (survivor.isDowned() || survivor.isSleeping() || survivor.getTarget() != null) return false
        if (survivor.tickCount < nextCheck) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false

        val tag = survivor.getPersistentData()
        if (tag.contains("hza_sk_time")
            && level.getGameTime() - tag.getLong("hza_sk_time") <= HZAModConfig.survivorMemoryTicks.get()) {
            val seen = BlockPos.containing(tag.getDouble("hza_sk_x"), tag.getDouble("hza_sk_y"), tag.getDouble("hza_sk_z"))
            if (survivor.blockPosition().distSqr(seen) > 4.0) {
                target = seen
                return true
            }
        }

        if (HZAModConfig.enableSurvivorHearing.get()) {
            val heard: BlockPos? = NoiseManager.nearest(level, survivor.blockPosition(), HZAModConfig.survivorHearRadius.get())
            if (heard != null && survivor.blockPosition().distSqr(heard) > 4.0) {
                target = heard
                return true
            }
        }
        return false
    }

    override fun canContinueToUse(): Boolean {
        return !survivor.isDowned() && !survivor.isSleeping() && survivor.getTarget() == null
                && target != null && linger < HZAModConfig.survivorInvestigateLinger.get()
    }

    override fun start() {
        linger = 0
        move()
    }

    override fun stop() {
        target = null
        survivor.getPersistentData().remove("hza_sk_time")
        survivor.getNavigation().stop()
        nextCheck = survivor.tickCount + 100
    }

    override fun tick() {
        val t = target ?: return
        if (survivor.blockPosition().distSqr(t) <= 4.0) {
            survivor.getNavigation().stop()
            survivor.getLookControl().setLookAt(t.getX() + 0.5, t.getY() + 0.5, t.getZ() + 0.5)
            linger++
        } else if (survivor.getNavigation().isDone()) {
            move()
        }
    }

    private fun move() {
        val t = target
        if (t != null) {
            survivor.getNavigation().moveTo(t.getX() + 0.5, t.getY().toDouble(), t.getZ() + 0.5, 1.0)
        }
    }
}

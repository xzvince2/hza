package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.phys.Vec3

import java.util.EnumSet

class SurvivorGuardGoal(private val survivor: SurvivorEntity) : Goal() {

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE))
    }

    override fun canUse(): Boolean {
        if (!survivor.isGuard()) return false
        if (survivor.isDowned() || survivor.isSleeping()) return false
        if (survivor.getTarget() != null) return false
        val home: BlockPos = survivor.getGuardHome() ?: return false
        return survivor.distanceToSqr(Vec3.atCenterOf(home)) > radiusSq()
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.getTarget() != null) return false
        val home: BlockPos = survivor.getGuardHome() ?: return false
        return survivor.distanceToSqr(Vec3.atCenterOf(home)) > radiusSq() * 0.25
    }

    override fun start() {
        val home: BlockPos = survivor.getGuardHome()!!
        survivor.getNavigation().moveTo(home.getX() + 0.5, home.getY().toDouble(), home.getZ() + 0.5, 1.1)
    }

    override fun stop() {
        survivor.getNavigation().stop()
    }

    private fun radiusSq(): Double {
        val r = HZAModConfig.campGuardRadius.get().toDouble()
        return r * r
    }
}

package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.goal.Goal

import java.util.EnumSet

class SurvivorJoinGoal(private val survivor: SurvivorEntity) : Goal() {

    private var leader: SurvivorEntity? = null
    private var nextCheck = 0
    private var repathTimer = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorMutualRecruitment.get()) return false
        if (survivor.isDowned() || survivor.isRecruited() || survivor.isLoner()) return false
        if (survivor.getGroupId() != 0 || survivor.getTarget() != null) return false
        if ("bandit" == survivor.getFaction()) return false
        if (survivor.tickCount < nextCheck) return false
        nextCheck = survivor.tickCount + 100 + survivor.getRandom().nextInt(100)
        val level = survivor.level()
        if (level !is ServerLevel) return false

        val radius: Double = HZAModConfig.survivorGroupRadius.get().toDouble()
        var best: SurvivorEntity? = null
        var bestDist = Double.MAX_VALUE
        for (other in level.getEntitiesOfClass(SurvivorEntity::class.java, survivor.getBoundingBox().inflate(radius))) {
            if (other === survivor || other.getGroupId() == 0) continue
            if (other.getFaction() != survivor.getFaction()) continue
            val dist = survivor.distanceToSqr(other)
            if (dist < bestDist) {
                bestDist = dist
                best = other
            }
        }
        if (best == null) return false
        leader = best
        return true
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        val l = leader
        return l != null && l.isAlive() && l.getGroupId() != 0 && survivor.getGroupId() == 0
    }

    override fun start() {
        repathTimer = 0
    }

    override fun stop() {
        leader = null
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val l = leader ?: return
        survivor.getLookControl().setLookAt(l, 10.0f, survivor.getMaxHeadXRot().toFloat())
        if (survivor.distanceToSqr(l) <= 4.0) {
            survivor.setGroupId(l.getGroupId())
            leader = null
        } else if (--repathTimer <= 0) {
            repathTimer = 10
            survivor.getNavigation().moveTo(l, 1.0)
        }
    }
}

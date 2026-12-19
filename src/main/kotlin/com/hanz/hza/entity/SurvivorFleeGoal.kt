package com.hanz.hza.entity

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.monster.Zombie

import java.util.EnumSet

class SurvivorFleeGoal(private val survivor: SurvivorEntity) : Goal() {

    private var threat: LivingEntity? = null
    private var repath = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!survivor.isDry() || survivor.isDowned()) return false
        var t: LivingEntity? = survivor.getTarget()
        val level = survivor.level()
        if (t == null && level is ServerLevel) {
            val zs: List<Zombie> = level.getEntitiesOfClass(Zombie::class.java, survivor.getBoundingBox().inflate(16.0))
            t = if (zs.isEmpty()) null else zs[0]
        }
        if (t == null) return false
        threat = t
        return true
    }

    override fun canContinueToUse(): Boolean {
        val th = threat
        return survivor.isDry() && !survivor.isDowned() && th != null && th.isAlive()
                && survivor.distanceToSqr(th) < 576.0
    }

    override fun start() {
        repath = 0
    }

    override fun stop() {
        threat = null
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val th = threat ?: return
        if (--repath <= 0) {
            repath = 10
            var dx = survivor.getX() - th.getX()
            var dz = survivor.getZ() - th.getZ()
            var len = Math.sqrt(dx * dx + dz * dz)
            if (len < 1.0E-4) {
                dx = 1.0
                dz = 0.0
                len = 1.0
            }
            survivor.getNavigation().moveTo(
                survivor.getX() + dx / len * 8.0,
                survivor.getY(),
                survivor.getZ() + dz / len * 8.0,
                1.35)
        }
        survivor.getLookControl().setLookAt(th, 30.0f, 30.0f)
    }
}

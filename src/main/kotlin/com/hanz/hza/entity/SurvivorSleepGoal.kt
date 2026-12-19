package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.monster.Zombie

import java.util.EnumSet

class SurvivorSleepGoal(private val survivor: SurvivorEntity) : Goal() {

    private var bed: BlockPos? = null
    private var nextCheck = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorSleep.get()) return false
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        val level = survivor.level()
        if (level !is ServerLevel || level.isDay()) return false
        if (survivor.tickCount < nextCheck) return false
        nextCheck = survivor.tickCount + 100
        bed = findBed(level)
        return bed != null
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false
        return !level.isDay() && !threatNear(level)
    }

    override fun start() {
        val b = bed
        if (b != null) {
            survivor.getNavigation().moveTo(b.getX() + 0.5, b.getY().toDouble(), b.getZ() + 0.5, 1.0)
        }
    }

    override fun stop() {
        survivor.setSleeping(false)
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val b = bed
        val level = survivor.level()
        if (b == null || level !is ServerLevel) return
        if (threatNear(level)) {
            survivor.setSleeping(false)
            bed = null
            return
        }
        if (survivor.blockPosition().distSqr(b) <= 4.0) {
            survivor.getNavigation().stop()
            survivor.setSleeping(true)
        } else if (survivor.getNavigation().isDone()) {
            survivor.getNavigation().moveTo(b.getX() + 0.5, b.getY().toDouble(), b.getZ() + 0.5, 1.0)
        }
    }

    private fun threatNear(level: ServerLevel): Boolean {
        return !level.getEntitiesOfClass(Zombie::class.java,
            survivor.getBoundingBox().inflate(HZAModConfig.survivorWakeRadius.get().toDouble())).isEmpty()
    }

    private fun findBed(level: ServerLevel): BlockPos? {
        val r = HZAModConfig.survivorBedSearchRadius.get()
        val base = survivor.blockPosition()
        for (x in -r..r) {
            for (z in -r..r) {
                for (y in -2..2) {
                    val p = base.offset(x, y, z)
                    if (level.getBlockState(p).`is`(BlockTags.BEDS)) return p
                }
            }
        }
        return null
    }
}

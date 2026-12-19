package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.level.LightLayer

import java.util.EnumSet

class SurvivorCaveGoal(private val survivor: SurvivorEntity) : Goal() {

    private var target: BlockPos? = null
    private var nextCheck = 0
    private var hideTicks = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorCaveHiding.get()) return false
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        if (survivor.tickCount < nextCheck) return false
        nextCheck = survivor.tickCount + 300 + survivor.getRandom().nextInt(300)
        val level = survivor.level()
        if (level !is ServerLevel) return false
        target = findDarkSpot(level)
        return target != null
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        return target != null && hideTicks < 400
    }

    override fun start() {
        hideTicks = 0
        move()
    }

    override fun stop() {
        target = null
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val t = target ?: return
        hideTicks++
        if (survivor.blockPosition().distSqr(t) <= 4.0) {
            survivor.getNavigation().stop()
        } else if (hideTicks % 20 == 0) {
            move()
        }
    }

    private fun move() {
        val t = target
        if (t != null) {
            survivor.getNavigation().moveTo(t.getX() + 0.5, t.getY().toDouble(), t.getZ() + 0.5, 1.0)
        }
    }

    private fun findDarkSpot(level: ServerLevel): BlockPos? {
        val origin = survivor.blockPosition()
        var best: BlockPos? = null
        var bestDist = Double.MAX_VALUE
        for (x in -8..8 step 2) {
            for (z in -8..8 step 2) {
                for (y in 2 downTo -12 step 2) {
                    val pos = origin.offset(x, y, z)
                    if (!level.getBlockState(pos).isAir()) continue
                    if (!level.getBlockState(pos.above()).isAir()) continue
                    if (level.getBrightness(LightLayer.BLOCK, pos) > 3) continue
                    if (level.canSeeSky(pos)) continue
                    if (!level.getBlockState(pos.below()).isSolidRender(level, pos.below())) continue
                    val dist = origin.distSqr(pos)
                    if (dist < bestDist) {
                        bestDist = dist
                        best = pos
                    }
                }
            }
        }
        return best
    }
}

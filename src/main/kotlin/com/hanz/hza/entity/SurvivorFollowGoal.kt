package com.hanz.hza.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.player.Player

import java.util.EnumSet

class SurvivorFollowGoal(private val survivor: SurvivorEntity) : Goal() {

    private var owner: Player? = null
    private var repathTimer = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    private fun idle(): Boolean {
        return survivor.isRecruited() && !survivor.isDowned() && !survivor.isSleeping()
                && !survivor.isStaying() && !survivor.isGuard() && !survivor.isBusyFighting()
    }

    override fun canUse(): Boolean {
        if (!idle()) return false
        val player: Player? = survivor.getOwner()
        if (player == null || player.isSpectator()) return false
        this.owner = player
        return true
    }

    override fun canContinueToUse(): Boolean {
        val o = owner
        return idle() && o != null && !o.isSpectator()
    }

    override fun start() {
        repathTimer = 0
    }

    override fun stop() {
        owner = null
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val o = owner ?: return
        survivor.getLookControl().setLookAt(o, 10.0f, survivor.getMaxHeadXRot().toFloat())
        val distSq = survivor.distanceToSqr(o)
        if (distSq > 400.0) {
            teleportNearOwner()
            repathTimer = 0
            return
        }
        if (distSq > 16.0) {
            if (--repathTimer <= 0) {
                repathTimer = 10
                survivor.getNavigation().moveTo(o, if (distSq > 100.0) 1.4 else 1.1)
            }
        } else {
            survivor.getNavigation().stop()
        }
    }

    private fun teleportNearOwner() {
        val o = owner!!
        val base: BlockPos = o.blockPosition()
        for (dx in -2..2) {
            for (dz in -2..2) {
                if (dx == 0 && dz == 0) continue
                val pos = base.offset(dx, 0, dz)
                if (survivor.level().isEmptyBlock(pos) && survivor.level().isEmptyBlock(pos.above())
                    && !survivor.level().isEmptyBlock(pos.below())) {
                    survivor.moveTo(pos.getX() + 0.5, pos.getY().toDouble(), pos.getZ() + 0.5,
                        survivor.getYRot(), survivor.getXRot())
                    survivor.getNavigation().stop()
                    return
                }
            }
        }
    }
}

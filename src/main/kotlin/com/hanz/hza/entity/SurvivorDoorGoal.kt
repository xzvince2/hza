package com.hanz.hza.entity

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.state.BlockState

class SurvivorDoorGoal(private val survivor: SurvivorEntity) : Goal() {

    private var doorPos: BlockPos? = null
    private var openTicks = 0

    override fun canUse(): Boolean {
        if (survivor.isDowned() || survivor.isSleeping()) return false
        if (survivor.getNavigation().isDone()) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false

        val base = survivor.blockPosition()
        val around = arrayOf(base, base.north(), base.south(), base.east(), base.west())
        for (p in around) {
            for (y in 0..1) {
                val check = p.above(y)
                val state: BlockState = level.getBlockState(check)
                if (state.getBlock() is DoorBlock && !state.getValue(DoorBlock.OPEN)) {
                    doorPos = check
                    return true
                }
            }
        }
        return false
    }

    override fun canContinueToUse(): Boolean {
        val d = doorPos
        return d != null && openTicks < 100
                && survivor.blockPosition().distSqr(d) <= 9.0
    }

    override fun start() {
        openTicks = 0
        setOpen(true)
    }

    override fun stop() {
        setOpen(false)
        doorPos = null
    }

    override fun tick() {
        openTicks++
    }

    private fun setOpen(open: Boolean) {
        val d = doorPos
        val level = survivor.level()
        if (d == null || level !is ServerLevel) return
        val state: BlockState = level.getBlockState(d)
        if (state.getBlock() is DoorBlock && state.getValue(DoorBlock.OPEN) != open) {
            level.setBlock(d, state.setValue(DoorBlock.OPEN, open), 10)
        }
    }
}

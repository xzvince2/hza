package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.InteractionHand

import java.util.EnumSet

class SurvivorBreakGoal(private val survivor: SurvivorEntity) : Goal() {

    private var target: BlockPos? = null
    private var lastPos: BlockPos? = null
    private var stuckTicks = 0
    private var breakTicks = 0
    private var lastStage = -1

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorBreaking.get()) return false
        if (survivor.isDowned() || survivor.getTarget() == null) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false

        val now = survivor.blockPosition()
        val trying = !survivor.getNavigation().isDone()
        val lp = lastPos
        if (trying && lp != null && now.distSqr(lp) <= 2.0) {
            stuckTicks++
        } else {
            stuckTicks = 0
            lastPos = now
        }
        if (stuckTicks < HZAModConfig.survivorBreakStuckTicks.get()) return false

        target = findBreakable(level)
        return target != null
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.isDowned() || survivor.getTarget() == null) return false
        val t = target
        val level = survivor.level()
        if (t == null || level !is ServerLevel) return false
        return isBreakable(level, t)
    }

    override fun start() {
        breakTicks = 0
        lastStage = -1
        swapTool()
        survivor.getNavigation().stop()
    }

    override fun stop() {
        val level = survivor.level()
        val t = target
        if (level is ServerLevel && t != null) {
            level.destroyBlockProgress(survivor.getId(), t, -1)
        }
        target = null
        stuckTicks = 0
        lastPos = null
    }

    override fun tick() {
        val t = target
        val level = survivor.level()
        if (t == null || level !is ServerLevel) return
        survivor.getLookControl().setLookAt(t.getX() + 0.5, t.getY() + 0.5, t.getZ() + 0.5)

        if (survivor.blockPosition().distSqr(t) > 9.0) {
            survivor.getNavigation().moveTo(t.getX() + 0.5, t.getY().toDouble(), t.getZ() + 0.5, 1.1)
            return
        }

        survivor.getNavigation().stop()
        breakTicks++
        if (breakTicks % 6 == 0) survivor.swing(InteractionHand.MAIN_HAND)
        val stage = Math.min(9, breakTicks * 10 / Math.max(1, HZAModConfig.survivorBreakTicks.get()))
        if (stage != lastStage) {
            level.destroyBlockProgress(survivor.getId(), t, stage)
            lastStage = stage
        }
        if (breakTicks >= HZAModConfig.survivorBreakTicks.get()) {
            level.destroyBlockProgress(survivor.getId(), t, -1)
            level.destroyBlock(t, true)
            target = null
        }
    }

    private fun swapTool() {
        val level = survivor.level()
        val t = target
        if (level !is ServerLevel || t == null) return
        val state: BlockState = level.getBlockState(t)

        var bestSpeed: Float = survivor.getMainHandItem().getDestroySpeed(state)
        var bestSlot = -1

        for (i in 0 until survivor.getStash().getContainerSize()) {
            val stack: ItemStack = survivor.getStash().getItem(i)
            if (stack.isEmpty()) continue
            val speed: Float = stack.getDestroySpeed(state)
            if (speed > bestSpeed) {
                bestSpeed = speed
                bestSlot = i
            }
        }

        if (bestSlot < 0) return

        val old: ItemStack = survivor.getMainHandItem()
        val tool: ItemStack = survivor.getStash().getItem(bestSlot)
        survivor.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, tool.copy())
        survivor.getStash().setItem(bestSlot, if (old.isEmpty()) ItemStack.EMPTY else old.copy())
    }

    private fun findBreakable(level: ServerLevel): BlockPos? {
        val t: LivingEntity = survivor.getTarget()!!
        val dx = t.getX() - survivor.getX()
        val dz = t.getZ() - survivor.getZ()
        val len = Math.sqrt(dx * dx + dz * dz)
        if (len < 1.0E-4) return null
        val sx = Math.signum(dx).toInt()
        val sz = Math.signum(dz).toInt()
        val base = survivor.blockPosition()
        for (y in 0..1) {
            val ahead = base.offset(sx, y, sz)
            if (isBreakable(level, ahead)) return ahead
            if (sx != 0 && isBreakable(level, base.offset(sx, y, 0))) return base.offset(sx, y, 0)
            if (sz != 0 && isBreakable(level, base.offset(0, y, sz))) return base.offset(0, y, sz)
        }
        return null
    }

    private fun isBreakable(level: ServerLevel, pos: BlockPos): Boolean {
        val state: BlockState = level.getBlockState(pos)
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0f) return false
        if (!state.getFluidState().isEmpty()) return false
        return state.`is`(BlockTags.MINEABLE_WITH_PICKAXE)
                || state.`is`(BlockTags.MINEABLE_WITH_AXE)
                || state.`is`(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.`is`(BlockTags.DOORS)
                || state.`is`(BlockTags.FENCE_GATES)
                || state.getBlock().getName().getString().lowercase().contains("glass")
    }
}

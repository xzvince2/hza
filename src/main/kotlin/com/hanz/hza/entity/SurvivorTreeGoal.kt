package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.ItemStack

import java.util.EnumSet

class SurvivorTreeGoal(private val survivor: SurvivorEntity) : Goal() {

    private var target: BlockPos? = null
    private var nextCheck = 0
    private var breakTicks = 0
    private var lastStage = -1
    private var heldBefore: ItemStack? = null

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorTreeChopping.get()) return false
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        if (survivor.tickCount < nextCheck) return false
        nextCheck = survivor.tickCount + 200 + survivor.getRandom().nextInt(200)
        val level = survivor.level()
        if (level !is ServerLevel) return false
        target = findLog(level)
        return target != null
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        val t = target
        val level = survivor.level()
        if (t == null || level !is ServerLevel) return false
        return level.getBlockState(t).`is`(BlockTags.LOGS)
    }

    override fun start() {
        breakTicks = 0
        lastStage = -1
        swapToAxe()
        move()
    }

    override fun stop() {
        val level = survivor.level()
        val t = target
        if (level is ServerLevel && t != null) {
            level.destroyBlockProgress(survivor.getId(), t, -1)
        }
        restoreHand()
        target = null
        survivor.getNavigation().stop()
    }

    override fun tick() {
        val t = target
        val level = survivor.level()
        if (t == null || level !is ServerLevel) return
        survivor.getLookControl().setLookAt(t.getX() + 0.5, t.getY() + 0.5, t.getZ() + 0.5)

        if (survivor.blockPosition().distSqr(t) <= 6.25) {
            survivor.getNavigation().stop()
            breakTicks++
            if (breakTicks % 6 == 0) survivor.swing(InteractionHand.MAIN_HAND)
            val stage = Math.min(9, breakTicks * 10 / 60)
            if (stage != lastStage) {
                level.destroyBlockProgress(survivor.getId(), t, stage)
                lastStage = stage
            }
            if (breakTicks >= 60) {
                level.destroyBlockProgress(survivor.getId(), t, -1)
                level.destroyBlock(t, true)
                target = null
            }
        } else {
            move()
        }
    }

    private fun swapToAxe() {
        if (survivor.getMainHandItem().getItem() is AxeItem) return
        for (i in 0 until survivor.getStash().getContainerSize()) {
            val stack: ItemStack = survivor.getStash().getItem(i)
            if (stack.getItem() is AxeItem) {
                heldBefore = survivor.getMainHandItem().copy()
                survivor.setItemSlot(EquipmentSlot.MAINHAND, stack.copy())
                survivor.getStash().setItem(i, ItemStack.EMPTY)
                survivor.setDropChance(EquipmentSlot.MAINHAND, 1.0f)
                return
            }
        }
    }

    private fun restoreHand() {
        val before = heldBefore ?: return
        val axe: ItemStack = survivor.getMainHandItem()
        survivor.setItemSlot(EquipmentSlot.MAINHAND, before)
        heldBefore = null
        if (!axe.isEmpty()) survivor.stashOrDrop(axe)
    }

    private fun move() {
        val t = target
        if (t != null) {
            survivor.getNavigation().moveTo(t.getX() + 0.5, t.getY().toDouble(), t.getZ() + 0.5, 1.0)
        }
    }

    private fun findLog(level: ServerLevel): BlockPos? {
        val origin = survivor.blockPosition()
        var best: BlockPos? = null
        var bestDist = Double.MAX_VALUE
        for (x in -6..6) {
            for (z in -6..6) {
                for (y in -1..4) {
                    val pos = origin.offset(x, y, z)
                    if (!level.getBlockState(pos).`is`(BlockTags.LOGS)) continue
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

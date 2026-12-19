package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState

import java.util.EnumSet

class SurvivorBarricadeGoal(private val survivor: SurvivorEntity) : Goal() {

    private var cooldown = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorBarricade.get()) return false
        if (survivor.isDowned() || survivor.getTarget() == null) return false
        if (survivor.tickCount < cooldown) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false
        if (findBlockSlot() < 0) return false

        val t: LivingEntity = survivor.getTarget()!!
        val dx = survivor.getX() - t.getX()
        val dz = survivor.getZ() - t.getZ()
        val len = Math.sqrt(dx * dx + dz * dz)
        if (len < 1.0E-4) return false

        val behind: BlockPos = survivor.blockPosition().offset(
            Math.round(dx / len).toInt(), 0, Math.round(dz / len).toInt())
        return level.getBlockState(behind).isAir()
                && level.getBlockState(behind.below()).isSolidRender(level, behind.below())
    }

    override fun tick() {
        val level = survivor.level()
        if (level !is ServerLevel) return
        val t: LivingEntity = survivor.getTarget() ?: return

        val dx = survivor.getX() - t.getX()
        val dz = survivor.getZ() - t.getZ()
        val len = Math.sqrt(dx * dx + dz * dz)
        if (len < 1.0E-4) return

        val behind: BlockPos = survivor.blockPosition().offset(
            Math.round(dx / len).toInt(), 0, Math.round(dz / len).toInt())
        val slot = findBlockSlot()
        if (slot < 0 || !level.getBlockState(behind).isAir()) return

        val stack: ItemStack = survivor.getStash().getItem(slot)
        val place: BlockState = (stack.getItem() as BlockItem).getBlock().defaultBlockState()
        level.setBlock(behind, place, 3)
        stack.shrink(1)
        cooldown = survivor.tickCount + HZAModConfig.survivorBarricadeCooldown.get()
    }

    private fun findBlockSlot(): Int {
        for (i in 0 until survivor.getStash().getContainerSize()) {
            val stack: ItemStack = survivor.getStash().getItem(i)
            val item = stack.getItem()
            if (item is BlockItem
                && item.getBlock().defaultBlockState().isSolidRender(survivor.level(), survivor.blockPosition())) {
                return i
            }
        }
        return -1
    }
}

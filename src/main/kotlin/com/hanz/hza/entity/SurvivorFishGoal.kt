package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.FluidTags
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

import java.util.EnumSet

class SurvivorFishGoal(private val survivor: SurvivorEntity) : Goal() {

    private var spot: BlockPos? = null
    private var nextCheck = 0
    private var catchTimer = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorFishing.get()) return false
        if (survivor.isDowned() || survivor.isSleeping() || survivor.getTarget() != null) return false
        if (survivor.tickCount < nextCheck) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false
        spot = findWater(level)
        return spot != null
    }

    override fun canContinueToUse(): Boolean {
        if (survivor.isDowned() || survivor.getTarget() != null) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false
        return !threatNear(level)
    }

    override fun start() {
        catchTimer = 0
        survivor.setItemSlot(EquipmentSlot.MAINHAND, ItemStack(Items.FISHING_ROD))
        val s = spot
        if (s != null) {
            survivor.getNavigation().moveTo(s.getX() + 0.5, s.getY().toDouble(), s.getZ() + 0.5, 1.0)
        }
    }

    override fun stop() {
        val held: ItemStack = survivor.getMainHandItem()
        if (held.`is`(Items.FISHING_ROD)) {
            survivor.getStash().addItem(held.copy())
            survivor.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
        }
        spot = null
        survivor.getNavigation().stop()
        nextCheck = survivor.tickCount + 300
    }

    override fun tick() {
        val s = spot
        val level = survivor.level()
        if (s == null || level !is ServerLevel) return
        if (threatNear(level)) {
            spot = null
            return
        }
        if (survivor.blockPosition().distSqr(s) <= 4.0) {
            survivor.getNavigation().stop()
            survivor.getLookControl().setLookAt(s.getX() + 0.5, s.getY().toDouble(), s.getZ() + 0.5)
            if (++catchTimer >= HZAModConfig.survivorFishCatchTicks.get()) {
                catchTimer = 0
                survivor.getStash().addItem(ItemStack(Items.COD))
            }
        } else if (survivor.getNavigation().isDone()) {
            survivor.getNavigation().moveTo(s.getX() + 0.5, s.getY().toDouble(), s.getZ() + 0.5, 1.0)
        }
    }

    private fun threatNear(level: ServerLevel): Boolean {
        return !level.getEntitiesOfClass(Zombie::class.java, survivor.getBoundingBox().inflate(8.0)).isEmpty()
    }

    private fun findWater(level: ServerLevel): BlockPos? {
        val r = HZAModConfig.survivorFishRadius.get()
        val base = survivor.blockPosition()
        for (x in -r..r) {
            for (z in -r..r) {
                for (y in -1..1) {
                    val p = base.offset(x, y, z)
                    if (level.getFluidState(p).`is`(FluidTags.WATER)
                        && level.getBlockState(p.above()).isAir()) {
                        return p
                    }
                }
            }
        }
        return null
    }
}

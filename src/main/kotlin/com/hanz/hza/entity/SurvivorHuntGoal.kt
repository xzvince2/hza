package com.hanz.hza.entity

import com.hanz.hza.config.HZAModConfig
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.phys.AABB

import java.util.EnumSet

class SurvivorHuntGoal(private val survivor: SurvivorEntity) : Goal() {

    private var prey: Animal? = null
    private var nextCheck = 0
    private var attackCooldown = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableSurvivorHunting.get()) return false
        if (survivor.isDowned() || survivor.isSleeping() || survivor.getTarget() != null) return false
        if ("bandit" == survivor.getFaction()) return false
        if (survivor.tickCount < nextCheck) return false
        val level = survivor.level()
        if (level !is ServerLevel) return false

        val animals: List<Animal> = level.getEntitiesOfClass(Animal::class.java,
            survivor.getBoundingBox().inflate(HZAModConfig.survivorHuntRadius.get().toDouble()))
        if (animals.isEmpty()) return false
        val p: Animal = animals[survivor.getRandom().nextInt(animals.size)]
        prey = p
        return p.isAlive()
    }

    override fun canContinueToUse(): Boolean {
        val p = prey
        return !survivor.isDowned() && survivor.getTarget() == null
                && p != null && p.isAlive()
    }

    override fun start() {
        attackCooldown = 0
    }

    override fun stop() {
        prey = null
        survivor.getNavigation().stop()
        nextCheck = survivor.tickCount + HZAModConfig.survivorHuntCooldown.get()
    }

    override fun tick() {
        val p = prey
        val level = survivor.level()
        if (p == null || level !is ServerLevel) return
        survivor.getLookControl().setLookAt(p, 30.0f, 30.0f)

        if (survivor.distanceToSqr(p) <= 4.0) {
            survivor.getNavigation().stop()
            if (--attackCooldown <= 0) {
                survivor.doHurtTarget(p)
                attackCooldown = 20
            }
        } else {
            survivor.getNavigation().moveTo(p, 1.1)
        }

        for (item in level.getEntitiesOfClass(ItemEntity::class.java, AABB(p.blockPosition()).inflate(2.0))) {
            survivor.getStash().addItem(item.getItem().copy())
            item.discard()
        }
    }
}

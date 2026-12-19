package com.hanz.hza.ai

import com.hanz.hza.config.HZAModConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.NonNullList
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.Container
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.CampfireBlockEntity
import net.minecraft.world.phys.AABB
import java.util.EnumSet

class ZombieScentGoal(private val mob: Mob) : Goal() {

    private val obstacle: ObstacleHandler = ObstacleHandler(mob)
    private var target: BlockPos? = null
    private var nextCheck: Int = 0
    private var repathTimer: Int = 0
    private var rummageTicks: Int = 0
    private var activeTicks: Int = 0
    private var bites: Int = 0
    private var eating: Boolean = false
    private var eatTimer: Int = 0

    init {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (!HZAModConfig.enableFoodScent.get()) return false
        if (mob.target != null) return false
        if (mob.tickCount < nextCheck) return false
        nextCheck = mob.tickCount + 40 + mob.random.nextInt(40)
        val level = mob.level() as? ServerLevel ?: return false
        val found = ScentManager.nearest(level, mob.blockPosition(), HZAModConfig.scentRadius.get()) ?: return false
        target = found
        return true
    }

    override fun canContinueToUse(): Boolean {
        if (!HZAModConfig.enableFoodScent.get()) return false
        if (mob.target != null) return false
        val t = target ?: return false
        val level = mob.level() as? ServerLevel ?: return false
        if (eating || obstacle.isBreaking()) return true
        if (++activeTicks > 1200) return false
        if (!ScentManager.isValid(level, t)) return false
        val maxDist = HZAModConfig.scentRadius.get() * 1.5
        return mob.blockPosition().distSqr(t) <= maxDist * maxDist
    }

    override fun start() {
        rummageTicks = 0
        activeTicks = 0
        repathTimer = 0
        bites = 0
        eating = false
        eatTimer = 0
        moveToTarget()
    }

    override fun stop() {
        target = null
        rummageTicks = 0
        eating = false
        val level = mob.level()
        if (level is ServerLevel) obstacle.reset(level)
        mob.navigation.stop()
    }

    override fun tick() {
        val t = target ?: return
        val level = mob.level() as? ServerLevel ?: return

        if (eating) {
            mob.navigation.stop()
            mob.lookControl.setLookAt(t.x + 0.5, t.y + 0.5, t.z + 0.5)
            if (--eatTimer <= 0) {
                eatTimer = HZAModConfig.thiefEatIntervalTicks.get()
                bites++
                if (!eatOne() || bites >= HZAModConfig.thiefEatMaxBites.get()) {
                    finishEating(level)
                }
            }
            return
        }

        mob.lookControl.setLookAt(t.x + 0.5, t.y + 0.5, t.z + 0.5)
        if (mob.blockPosition().distSqr(t) <= 2.0) {
            mob.navigation.stop()
            rummageTicks++
            // Food lying on the ground is just grabbed; only containers/campfires need rummaging.
            val needed = if (isLooseItemSpot(level, t)) 0 else HZAModConfig.thiefRummageTicks.get()
            if (rummageTicks >= needed) {
                if (HZAModConfig.enableThiefMode.get()) {
                    raid(level, t)
                }
                if (HZAModConfig.thiefEatFood.get() && hasFoodInHands()) {
                    eating = true
                    bites = 0
                    eatTimer = HZAModConfig.thiefEatIntervalTicks.get()
                } else {
                    finishEating(level)
                }
            }
        } else {
            rummageTicks = 0
            if (--repathTimer <= 0 || mob.navigation.isDone) {
                repathTimer = 20 + mob.random.nextInt(20)
                moveToTarget()
            }
        }
    }

    private fun isLooseItemSpot(level: ServerLevel, pos: BlockPos): Boolean {
        val be = level.getBlockEntity(pos)
        return be !is Container && be !is CampfireBlockEntity
    }

    private fun finishEating(level: ServerLevel) {
        ScentManager.remove(level, target!!)
        target = null
        eating = false
        nextCheck = mob.tickCount + 400
    }

    private fun moveToTarget() {
        val t = target ?: return
        val level = mob.level() as? ServerLevel ?: return
        obstacle.moveTo(level, t, HZAModConfig.scentWalkSpeed.get())
    }

    private fun hasFoodInHands(): Boolean {
        return isFood(mob.getItemBySlot(EquipmentSlot.MAINHAND))
                || isFood(mob.getItemBySlot(EquipmentSlot.OFFHAND))
    }

    private fun eatOne(): Boolean {
        var slot = EquipmentSlot.MAINHAND
        var stack = mob.getItemBySlot(slot)
        if (!isFood(stack)) {
            slot = EquipmentSlot.OFFHAND
            stack = mob.getItemBySlot(slot)
        }
        if (!isFood(stack)) return false

        val before = stack.count
        val remaining = stack.copy()
        remaining.shrink(1)
        mob.setItemSlot(slot, if (remaining.isEmpty) ItemStack.EMPTY else remaining)
        if (mob.getItemBySlot(slot).count >= before) return false

        mob.playSound(SoundEvents.GENERIC_EAT, 1.0f, 1.0f)
        applyFoodEffects(stack)

        val heal = HZAModConfig.thiefEatHeal.get().toFloat()
        if (heal > 0.0f) {
            mob.health = Math.min(mob.maxHealth, mob.health + heal)
        }
        return true
    }

    private fun applyFoodEffects(stack: ItemStack) {
        if (!HZAModConfig.thiefFoodEffects.get()) return
        val food = stack.item.getFoodProperties() ?: return
        for (pair in food.effects) {
            val effect = pair.first
            if (effect == null) continue
            if (mob.random.nextFloat() < pair.second) {
                mob.addEffect(MobEffectInstance(effect))
            }
        }
    }

    private fun raid(level: ServerLevel, pos: BlockPos) {
        val be = level.getBlockEntity(pos)
        val food: MutableList<ItemStack> = ArrayList()

        if (be is Container) {
            for (i in 0 until be.containerSize) {
                val stack = be.getItem(i)
                if (!isFood(stack)) continue
                food.add(stack.copy())
                be.setItem(i, ItemStack.EMPTY)
            }
            be.setChanged()
        } else if (be is CampfireBlockEntity) {
            val items: NonNullList<ItemStack> = be.items
            for (i in 0 until items.size) {
                val stack = items[i]
                if (!isFood(stack)) continue
                food.add(stack.copy())
                items.set(i, ItemStack.EMPTY)
            }
            be.setChanged()
        } else if (HZAModConfig.thiefEatDroppedFood.get()) {
            for (item in level.getEntitiesOfClass(ItemEntity::class.java, AABB(pos).inflate(1.5))) {
                val stack = item.item
                if (!isFood(stack)) continue
                food.add(stack.copy())
                item.discard()
                break
            }
        } else {
            return
        }

        if (food.isEmpty()) return

        val main = mob.getItemBySlot(EquipmentSlot.MAINHAND)
        if (!main.isEmpty && !isFood(main)) {
            Block.popResource(level, mob.blockPosition(), main.copy())
            mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
        }

        var index = 0
        if (mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty && index < food.size) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, food[index])
            mob.setDropChance(EquipmentSlot.MAINHAND, 1.0f)
            index++
        }
        if (mob.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty && index < food.size) {
            mob.setItemSlot(EquipmentSlot.OFFHAND, food[index])
            mob.setDropChance(EquipmentSlot.OFFHAND, 1.0f)
            index++
        }
        while (index < food.size) {
            Block.popResource(level, pos, food[index])
            index++
        }

        if (HZAModConfig.thiefBreakFurnace.get()
            && be is Container
            && level.gameRules.getBoolean(GameRules.RULE_MOBGRIEFING)) {
            level.destroyBlock(pos, true)
        }
    }

    companion object {
        private fun isFood(stack: ItemStack): Boolean {
            return !stack.isEmpty && stack.isEdible
        }
    }
}

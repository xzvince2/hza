package com.hanz.hza.ai;

import com.hanz.hza.config.HZAModConfig;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class ZombieScentGoal extends Goal {

    private final Mob mob;
    private final ObstacleHandler obstacle;
    private BlockPos target;
    private int nextCheck;
    private int repathTimer;
    private int rummageTicks;
    private int activeTicks;
    private int bites;
    private boolean eating;
    private int eatTimer;

    public ZombieScentGoal(Mob mob) {
        this.mob = mob;
        this.obstacle = new ObstacleHandler(mob);
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableFoodScent.get()) return false;
        if (mob.getTarget() != null) return false;
        if (mob.tickCount < nextCheck) return false;
        nextCheck = mob.tickCount + 40 + mob.getRandom().nextInt(40);
        if (!(mob.level() instanceof ServerLevel level)) return false;
        BlockPos found = ScentManager.nearest(level, mob.blockPosition(), HZAModConfig.scentRadius.get());
        if (found == null) return false;
        target = found;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!HZAModConfig.enableFoodScent.get()) return false;
        if (mob.getTarget() != null) return false;
        if (target == null || !(mob.level() instanceof ServerLevel level)) return false;
        if (eating || obstacle.isBreaking()) return true;
        if (++activeTicks > 1200) return false;
        if (!ScentManager.isValid(level, target)) return false;
        double maxDist = HZAModConfig.scentRadius.get() * 1.5;
        return mob.blockPosition().distSqr(target) <= maxDist * maxDist;
    }

    @Override
    public void start() {
        rummageTicks = 0;
        activeTicks = 0;
        repathTimer = 0;
        bites = 0;
        eating = false;
        eatTimer = 0;
        moveToTarget();
    }

    @Override
    public void stop() {
        target = null;
        rummageTicks = 0;
        eating = false;
        if (mob.level() instanceof ServerLevel level) obstacle.reset(level);
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null || !(mob.level() instanceof ServerLevel level)) return;

        if (eating) {
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
            if (--eatTimer <= 0) {
                eatTimer = HZAModConfig.thiefEatIntervalTicks.get();
                bites++;
                if (!eatOne() || bites >= HZAModConfig.thiefEatMaxBites.get()) {
                    finishEating(level);
                }
            }
            return;
        }

        if (obstacle.tick(level, target)) return;

        mob.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        if (mob.blockPosition().distSqr(target) <= 2.0) {
            mob.getNavigation().stop();
            rummageTicks++;
            if (rummageTicks >= HZAModConfig.thiefRummageTicks.get()) {
                if (HZAModConfig.enableThiefMode.get()) {
                    raid(level, target);
                }
                if (HZAModConfig.thiefEatFood.get() && hasFoodInHands()) {
                    eating = true;
                    bites = 0;
                    eatTimer = HZAModConfig.thiefEatIntervalTicks.get();
                } else {
                    finishEating(level);
                }
            }
        } else {
            rummageTicks = 0;
            if (--repathTimer <= 0 || mob.getNavigation().isDone()) {
                repathTimer = 20 + mob.getRandom().nextInt(20);
                moveToTarget();
            }
        }
    }

    private void finishEating(ServerLevel level) {
        ScentManager.remove(level, target);
        target = null;
        eating = false;
        nextCheck = mob.tickCount + 400;
    }

    private void moveToTarget() {
        if (target == null || !(mob.level() instanceof ServerLevel level)) return;
        obstacle.moveTo(level, target, HZAModConfig.scentWalkSpeed.get());
    }

    private boolean hasFoodInHands() {
        return isFood(mob.getItemBySlot(EquipmentSlot.MAINHAND))
                || isFood(mob.getItemBySlot(EquipmentSlot.OFFHAND));
    }

    private boolean eatOne() {
        EquipmentSlot slot = EquipmentSlot.MAINHAND;
        ItemStack stack = mob.getItemBySlot(slot);
        if (!isFood(stack)) {
            slot = EquipmentSlot.OFFHAND;
            stack = mob.getItemBySlot(slot);
        }
        if (!isFood(stack)) return false;

        int before = stack.getCount();
        ItemStack remaining = stack.copy();
        remaining.shrink(1);
        mob.setItemSlot(slot, remaining.isEmpty() ? ItemStack.EMPTY : remaining);
        if (mob.getItemBySlot(slot).getCount() >= before) return false;

        mob.playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
        applyFoodEffects(stack);

        float heal = HZAModConfig.thiefEatHeal.get().floatValue();
        if (heal > 0.0F) {
            mob.setHealth(Math.min(mob.getMaxHealth(), mob.getHealth() + heal));
        }
        return true;
    }

    private void applyFoodEffects(ItemStack stack) {
        if (!HZAModConfig.thiefFoodEffects.get()) return;
        FoodProperties food = stack.getItem().getFoodProperties();
        if (food == null) return;
        for (Pair<MobEffectInstance, Float> pair : food.getEffects()) {
            MobEffectInstance effect = pair.getFirst();
            if (effect == null) continue;
            if (mob.getRandom().nextFloat() < pair.getSecond()) {
                mob.addEffect(new MobEffectInstance(effect));
            }
        }
    }

    private void raid(ServerLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        List<ItemStack> food = new ArrayList<>();

        if (be instanceof Container container) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (!isFood(stack)) continue;
                food.add(stack.copy());
                container.setItem(i, ItemStack.EMPTY);
            }
            container.setChanged();
        } else if (be instanceof CampfireBlockEntity campfire) {
            NonNullList<ItemStack> items = campfire.getItems();
            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = items.get(i);
                if (!isFood(stack)) continue;
                food.add(stack.copy());
                items.set(i, ItemStack.EMPTY);
            }
            campfire.setChanged();
        } else if (HZAModConfig.thiefEatDroppedFood.get()) {
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.5))) {
                ItemStack stack = item.getItem();
                if (!isFood(stack)) continue;
                food.add(stack.copy());
                item.discard();
                break;
            }
        } else {
            return;
        }

        if (food.isEmpty()) return;

        ItemStack main = mob.getItemBySlot(EquipmentSlot.MAINHAND);
        if (!main.isEmpty() && !isFood(main)) {
            Block.popResource(level, mob.blockPosition(), main.copy());
            mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }

        int index = 0;
        if (mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && index < food.size()) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, food.get(index));
            mob.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
            index++;
        }
        if (mob.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty() && index < food.size()) {
            mob.setItemSlot(EquipmentSlot.OFFHAND, food.get(index));
            mob.setDropChance(EquipmentSlot.OFFHAND, 1.0F);
            index++;
        }
        for (; index < food.size(); index++) {
            Block.popResource(level, pos, food.get(index));
        }

        if (HZAModConfig.thiefBreakFurnace.get()
                && be instanceof Container
                && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            level.destroyBlock(pos, true);
        }
    }

    private static boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && stack.isEdible();
    }
}
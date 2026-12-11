package com.hanz.hza.entity;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;

public class SurvivorHuntGoal extends Goal {

    private final SurvivorEntity survivor;
    private Animal prey;
    private int nextCheck;
    private int attackCooldown;

    public SurvivorHuntGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!HZAModConfig.enableSurvivorHunting.get()) return false;
        if (survivor.isDowned() || survivor.isSleeping() || survivor.getTarget() != null) return false;
        if ("bandit".equals(survivor.getFaction())) return false;
        if (survivor.tickCount < nextCheck) return false;
        if (!(survivor.level() instanceof ServerLevel level)) return false;

        List<Animal> animals = level.getEntitiesOfClass(Animal.class,
                survivor.getBoundingBox().inflate(HZAModConfig.survivorHuntRadius.get()));
        if (animals.isEmpty()) return false;
        prey = animals.get(survivor.getRandom().nextInt(animals.size()));
        return prey != null && prey.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return !survivor.isDowned() && survivor.getTarget() == null
                && prey != null && prey.isAlive();
    }

    @Override
    public void start() {
        attackCooldown = 0;
    }

    @Override
    public void stop() {
        prey = null;
        survivor.getNavigation().stop();
        nextCheck = survivor.tickCount + HZAModConfig.survivorHuntCooldown.get();
    }

    @Override
    public void tick() {
        if (prey == null || !(survivor.level() instanceof ServerLevel level)) return;
        survivor.getLookControl().setLookAt(prey, 30.0F, 30.0F);

        if (survivor.distanceToSqr(prey) <= 4.0D) {
            survivor.getNavigation().stop();
            if (--attackCooldown <= 0) {
                survivor.doHurtTarget(prey);
                attackCooldown = 20;
            }
        } else {
            survivor.getNavigation().moveTo(prey, 1.1D);
        }

        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(prey.blockPosition()).inflate(2.0))) {
            survivor.getStash().addItem(item.getItem().copy());
            item.discard();
        }
    }
}
package com.hanz.hza.entity;

import com.hanz.hza.ai.NoiseManager;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class SurvivorInvestigateGoal extends Goal {

    private final SurvivorEntity survivor;
    private BlockPos target;
    private int linger;
    private int nextCheck;

    public SurvivorInvestigateGoal(SurvivorEntity survivor) {
        this.survivor = survivor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (survivor.isDowned() || survivor.isSleeping() || survivor.getTarget() != null) return false;
        if (survivor.tickCount < nextCheck) return false;
        if (!(survivor.level() instanceof ServerLevel level)) return false;

        var tag = survivor.getPersistentData();
        if (tag.contains("hza_sk_time")
                && level.getGameTime() - tag.getLong("hza_sk_time") <= HZAModConfig.survivorMemoryTicks.get()) {
            BlockPos seen = BlockPos.containing(tag.getDouble("hza_sk_x"), tag.getDouble("hza_sk_y"), tag.getDouble("hza_sk_z"));
            if (survivor.blockPosition().distSqr(seen) > 4.0D) {
                target = seen;
                return true;
            }
        }

        if (HZAModConfig.enableSurvivorHearing.get()) {
            BlockPos heard = NoiseManager.nearest(level, survivor.blockPosition(), HZAModConfig.survivorHearRadius.get());
            if (heard != null && survivor.blockPosition().distSqr(heard) > 4.0D) {
                target = heard;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return !survivor.isDowned() && !survivor.isSleeping() && survivor.getTarget() == null
                && target != null && linger < HZAModConfig.survivorInvestigateLinger.get();
    }

    @Override
    public void start() {
        linger = 0;
        move();
    }

    @Override
    public void stop() {
        target = null;
        survivor.getPersistentData().remove("hza_sk_time");
        survivor.getNavigation().stop();
        nextCheck = survivor.tickCount + 100;
    }

    @Override
    public void tick() {
        if (target == null) return;
        if (survivor.blockPosition().distSqr(target) <= 4.0D) {
            survivor.getNavigation().stop();
            survivor.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
            linger++;
        } else if (survivor.getNavigation().isDone()) {
            move();
        }
    }

    private void move() {
        if (target != null) {
            survivor.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0D);
        }
    }
}